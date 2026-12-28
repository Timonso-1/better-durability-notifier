package de.timonso.betterdurabilitynotifier.client.notification

import de.timonso.betterdurabilitynotifier.client.config.ConfigManager
import de.timonso.betterdurabilitynotifier.client.config.ThresholdConfig
import net.minecraft.client.Minecraft
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.ItemStack
import net.minecraft.core.registries.BuiltInRegistries

object DurabilityWatcher {
    private class ItemState {
        var lastDamage: Int = -1
        val notified: MutableSet<Int> = mutableSetOf()
    }

    class Low(val stack: ItemStack, val percent: Int)

    private class Alert(val stack: ItemStack, val percent: Int, val threshold: ThresholdConfig)

    private val states = mutableMapOf<String, ItemState>()

    var lowest: Low? = null
        private set

    fun tick(client: Minecraft) {
        lowest = null
        val player = client.player
        if (player == null) {
            states.clear()
            DurabilityHud.clear()
            return
        }
        val cfg = ConfigManager.current
        if (!cfg.enabled) return

        val slotsToCheck = buildList {
            if (cfg.slots.mainhand) add(EquipmentSlot.MAINHAND)
            if (cfg.slots.offhand) add(EquipmentSlot.OFFHAND)
            if (cfg.slots.armor) {
                add(EquipmentSlot.HEAD)
                add(EquipmentSlot.CHEST)
                add(EquipmentSlot.LEGS)
                add(EquipmentSlot.FEET)
            }
        }

        var alert: Alert? = null

        for (slot in slotsToCheck) {
            val stack = player.getItemBySlot(slot)
            if (stack.isEmpty || !stack.isDamageableItem) continue
            val max = stack.maxDamage
            if (max <= 0) continue
            val damage = stack.damageValue
            val percent = ((max - damage).toDouble() / max * 100.0).toInt()
            val item = BuiltInRegistries.ITEM.getKey(stack.item)
            val hotbar = if (slot == EquipmentSlot.MAINHAND) player.inventory.selectedSlot else 0
            val state = states.getOrPut("$slot/$hotbar/$item") { ItemState() }

            if (state.lastDamage in 0..<damage && percent <= cfg.persistentActionBarThreshold) {
                Notifier.playPerActionSound(client, percent, cfg)
            }
            state.lastDamage = damage

            state.notified.removeIf { percent > it + cfg.hysteresisPercent }
            val crossed = cfg.thresholds.filter {
                it.enabled && percent <= it.percent && it.percent !in state.notified
            }
            crossed.forEach { state.notified.add(it.percent) }
            val threshold = crossed.minByOrNull { it.percent }
            if (threshold != null && (alert == null || percent < alert.percent)) {
                alert = Alert(stack, percent, threshold)
            }

            if (cfg.showPersistentActionBar &&
                percent <= cfg.persistentActionBarThreshold &&
                percent < (lowest?.percent ?: Int.MAX_VALUE)
            ) {
                lowest = Low(stack, percent)
            }
        }

        alert?.let { Notifier.notifyThreshold(client, it.stack, it.percent, it.threshold, cfg) }
    }
}
