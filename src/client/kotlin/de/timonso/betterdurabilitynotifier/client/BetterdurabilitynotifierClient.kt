package de.timonso.betterdurabilitynotifier.client

import de.timonso.betterdurabilitynotifier.client.config.ConfigManager
import de.timonso.betterdurabilitynotifier.client.notification.DurabilityHud
import de.timonso.betterdurabilitynotifier.client.notification.DurabilityMath
import de.timonso.betterdurabilitynotifier.client.notification.DurabilityWatcher
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
import net.minecraft.resources.Identifier
import net.minecraft.network.chat.Component
import net.minecraft.ChatFormatting

class BetterdurabilitynotifierClient : ClientModInitializer {

    override fun onInitializeClient() {
        ConfigManager.load()
        ClientTickEvents.END_CLIENT_TICK.register(ClientTickEvents.EndTick { client ->
            DurabilityWatcher.tick(client)
        })
        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("betterdurabilitynotifier", "durability_bar"),
            HudElement { graphics -> DurabilityHud.render(graphics) },
        )
        ItemTooltipCallback.EVENT.register(ItemTooltipCallback { stack, _, _, lines ->
            if (!ConfigManager.current.showRemainingActions) return@ItemTooltipCallback
            if (!stack.isDamageableItem) return@ItemTooltipCallback
            val key = if (DurabilityMath.isElytra(stack)) "flight_time" else "remaining_actions"
            lines.add(
                Component.translatable("tooltip.betterdurabilitynotifier.$key", DurabilityMath.remainingText(stack))
                    .withStyle(ChatFormatting.GRAY)
            )
        })
    }
}
