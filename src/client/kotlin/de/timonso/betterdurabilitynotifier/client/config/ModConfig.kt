package de.timonso.betterdurabilitynotifier.client.config

import de.timonso.betterdurabilitynotifier.client.notification.NotificationStyle

class ThresholdConfig() {
    var percent: Int = 50
    var style: NotificationStyle = NotificationStyle.ACTION_BAR
    var soundId: String = "minecraft:entity.experience_orb.pickup"
    var pitch: Float = 1.0f
    var volume: Float = 1.0f
    var enabled: Boolean = true

    constructor(
        percent: Int,
        style: NotificationStyle,
        soundId: String,
        pitch: Float,
    ) : this() {
        this.percent = percent
        this.style = style
        this.soundId = soundId
        this.pitch = pitch
    }
}

class SlotsConfig {
    var mainhand: Boolean = true
    var offhand: Boolean = true
    var armor: Boolean = true
}

class PerActionSoundConfig {
    var enabled: Boolean = true
    var soundId: String = "minecraft:block.note_block.bit"
    var volume: Float = 0.5f
    var basePitch: Float = 1.0f
    var maxPitch: Float = 2.0f
}

class ModConfig {
    var enabled: Boolean = true
    var playSound: Boolean = true
    var titleFadeIn: Int = 5
    var titleStay: Int = 30
    var titleFadeOut: Int = 10
    var hysteresisPercent: Int = 2
    var showPersistentActionBar: Boolean = true
    var persistentActionBarThreshold: Int = 25
    var hudPosition: HudPosition = HudPosition.HOTBAR
    var showRemainingActions: Boolean = true
    var perActionSound: PerActionSoundConfig = PerActionSoundConfig()
    var slots: SlotsConfig = SlotsConfig()
    var thresholds: MutableList<ThresholdConfig> = defaultThresholds()

    @Suppress("SENSELESS_COMPARISON")
    fun repair() {
        if (hudPosition == null) hudPosition = HudPosition.HOTBAR
        if (perActionSound == null) perActionSound = PerActionSoundConfig()
        if (perActionSound.soundId == null) perActionSound.soundId = PerActionSoundConfig().soundId
        if (slots == null) slots = SlotsConfig()
        if (thresholds == null) thresholds = defaultThresholds()
        thresholds = (thresholds as List<ThresholdConfig?>).filterNotNull().toMutableList()
        for (threshold in thresholds) {
            if (threshold.style == null) threshold.style = NotificationStyle.ACTION_BAR
            if (threshold.soundId == null) threshold.soundId = ""
        }
    }

    companion object {
        fun defaultThresholds(): MutableList<ThresholdConfig> = mutableListOf(
            ThresholdConfig(50, NotificationStyle.ACTION_BAR, "minecraft:entity.experience_orb.pickup", 1.4f),
            ThresholdConfig(20, NotificationStyle.TITLE, "minecraft:block.note_block.bell", 1.6f),
            ThresholdConfig(15, NotificationStyle.TITLE, "minecraft:block.note_block.bell", 1.4f),
            ThresholdConfig(10, NotificationStyle.TITLE, "minecraft:block.note_block.bell", 1.2f),
            ThresholdConfig(5, NotificationStyle.TITLE, "minecraft:block.anvil.land", 1.5f),
            ThresholdConfig(1, NotificationStyle.TITLE, "minecraft:block.anvil.land", 0.8f),
        )
    }
}
