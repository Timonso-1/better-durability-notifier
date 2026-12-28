package de.timonso.betterdurabilitynotifier.client.notification

import de.timonso.betterdurabilitynotifier.client.config.ModConfig
import de.timonso.betterdurabilitynotifier.client.config.ThresholdConfig
import net.minecraft.client.Minecraft
import net.minecraft.world.item.ItemStack
import net.minecraft.sounds.SoundEvent
import net.minecraft.resources.Identifier

object Notifier {
    fun notifyThreshold(
        client: Minecraft,
        stack: ItemStack,
        percent: Int,
        threshold: ThresholdConfig,
        config: ModConfig,
    ) {
        val ticks = config.titleFadeIn + config.titleStay + config.titleFadeOut
        DurabilityHud.show(
            stack,
            percent,
            big = threshold.style == NotificationStyle.TITLE,
            durationMillis = (ticks * 50L).coerceAtLeast(1000L),
        )

        if (config.playSound && threshold.soundId.isNotBlank()) {
            playSound(client, threshold.soundId, threshold.pitch, threshold.volume)
        }
    }

    fun playPerActionSound(client: Minecraft, percent: Int, config: ModConfig) {
        val s = config.perActionSound
        if (!s.enabled || !config.playSound) return
        val pitch = pitchForPercent(percent, s.basePitch, s.maxPitch, config.persistentActionBarThreshold)
        playSound(client, s.soundId, pitch, s.volume)
    }

    private fun playSound(client: Minecraft, soundId: String, pitch: Float, volume: Float) {
        val id = Identifier.tryParse(soundId) ?: return
        val soundEvent: SoundEvent = SoundEvent.createVariableRangeEvent(id)
        client.player?.playSound(soundEvent, volume, pitch)
    }

    private fun pitchForPercent(percent: Int, basePitch: Float, maxPitch: Float, threshold: Int): Float {
        if (threshold <= 0) return basePitch
        val t = ((threshold - percent).toFloat() / threshold.toFloat()).coerceIn(0f, 1f)
        return basePitch + (maxPitch - basePitch) * t
    }
}
