package de.timonso.betterdurabilitynotifier.client.notification

import net.minecraft.core.component.DataComponents
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.enchantment.ItemEnchantments
import net.minecraft.resources.Identifier
import net.minecraft.tags.ItemTags

object DurabilityMath {
    private val UNBREAKING_ID: Identifier = Identifier.fromNamespaceAndPath("minecraft", "unbreaking")

    fun remainingActions(stack: ItemStack): Int {
        if (!stack.isDamageableItem) return 0
        var hp = stack.maxDamage - stack.damageValue
        if (isElytra(stack)) hp -= 1
        if (hp <= 0) return 0
        val unbreaking = unbreakingLevel(stack)
        return if (stack.`is`(ItemTags.ARMOR_ENCHANTABLE)) armorActions(hp, unbreaking) else toolActions(hp, unbreaking)
    }

    fun isElytra(stack: ItemStack): Boolean = stack.has(DataComponents.GLIDER)

    fun remainingText(stack: ItemStack): String {
        val remaining = remainingActions(stack)
        return if (isElytra(stack)) "%d:%02d".format(remaining / 60, remaining % 60) else remaining.toString()
    }

    private fun toolActions(hp: Int, unbreaking: Int): Int {
        return hp * (unbreaking + 1)
    }

    private fun armorActions(hp: Int, unbreaking: Int): Int {
        val chanceToDamage = 0.6 + 0.4 / (unbreaking + 1)
        return (hp / chanceToDamage).toInt()
    }

    private fun unbreakingLevel(stack: ItemStack): Int {
        return try {
            val component = stack.getOrDefault(
                DataComponents.ENCHANTMENTS,
                ItemEnchantments.EMPTY,
            )
            var level = 0
            for (entry in component.keySet()) {
                if (entry.`is`(UNBREAKING_ID)) {
                    level = component.getLevel(entry)
                    break
                }
            }
            level
        } catch (_: Throwable) {
            0
        }
    }
}
