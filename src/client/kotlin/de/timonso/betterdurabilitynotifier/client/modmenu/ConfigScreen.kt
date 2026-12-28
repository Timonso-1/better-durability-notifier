package de.timonso.betterdurabilitynotifier.client.modmenu

import de.timonso.betterdurabilitynotifier.client.config.ConfigManager
import de.timonso.betterdurabilitynotifier.client.config.HudPosition
import net.minecraft.ChatFormatting
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.StringWidget
import net.minecraft.network.chat.Component
import java.util.Locale

class ConfigScreen(private val parent: Screen?) :
    Screen(Component.translatable("screen.betterdurabilitynotifier.config")) {
    override fun init() {
        val cfg = ConfigManager.current
        val centerX = width / 2
        val top = height / 6 - 8
        var count = 0

        val titleWidth = font.width(title)
        addRenderableWidget(StringWidget(centerX - titleWidth / 2, top - 20, titleWidth, 9, title, font))

        fun toggle(labelKey: String, get: () -> Boolean, set: (Boolean) -> Unit) {
            val build = { Component.translatable(labelKey, onOff(get())) as Component }
            val x = if (count % 2 == 0) centerX - 155 else centerX + 5
            val button = Button.builder(build()) { b ->
                set(!get())
                b.message = build()
            }.bounds(x, top + count / 2 * 24, 150, 20).build()
            addRenderableWidget(button)
            count++
        }

        toggle("option.betterdurabilitynotifier.enabled", { cfg.enabled }, { cfg.enabled = it })
        toggle("option.betterdurabilitynotifier.sound", { cfg.playSound }, { cfg.playSound = it })
        toggle("option.betterdurabilitynotifier.mainhand", { cfg.slots.mainhand }, { cfg.slots.mainhand = it })
        toggle("option.betterdurabilitynotifier.offhand", { cfg.slots.offhand }, { cfg.slots.offhand = it })
        toggle("option.betterdurabilitynotifier.armor", { cfg.slots.armor }, { cfg.slots.armor = it })
        toggle("option.betterdurabilitynotifier.progress_bar", { cfg.showPersistentActionBar }, { cfg.showPersistentActionBar = it })
        toggle("option.betterdurabilitynotifier.per_action_sound", { cfg.perActionSound.enabled }, { cfg.perActionSound.enabled = it })
        toggle("option.betterdurabilitynotifier.remaining_actions", { cfg.showRemainingActions }, { cfg.showRemainingActions = it })

        val barLabel = {
            Component.translatable("option.betterdurabilitynotifier.bar_from", cfg.persistentActionBarThreshold) as Component
        }
        addRenderableWidget(
            Button.builder(barLabel()) { b ->
                cfg.persistentActionBarThreshold =
                    BAR_STEPS.firstOrNull { it > cfg.persistentActionBarThreshold } ?: BAR_STEPS.first()
                b.message = barLabel()
            }.bounds(centerX - 155, top + count / 2 * 24, 150, 20).build()
        )
        val positionLabel = {
            Component.translatable(
                "option.betterdurabilitynotifier.position",
                Component.translatable("option.betterdurabilitynotifier.position.${cfg.hudPosition.name.lowercase(Locale.ROOT)}"),
            ) as Component
        }
        addRenderableWidget(
            Button.builder(positionLabel()) { b ->
                cfg.hudPosition = HudPosition.entries[(cfg.hudPosition.ordinal + 1) % HudPosition.entries.size]
                b.message = positionLabel()
            }.bounds(centerX + 5, top + count / 2 * 24, 150, 20).build()
        )
        var y = top + (count / 2 + 1) * 24

        val heading = Component.translatable("option.betterdurabilitynotifier.levels")
        val headingWidth = font.width(heading)
        addRenderableWidget(StringWidget(centerX - headingWidth / 2, y + 2, headingWidth, 9, heading, font))
        y += 14
        cfg.thresholds.sortedByDescending { it.percent }.chunked(LEVELS_PER_ROW).forEach { row ->
            row.forEachIndexed { index, level ->
                val label = {
                    Component.literal("${level.percent}%").withStyle(
                        if (level.enabled) ChatFormatting.GREEN else ChatFormatting.DARK_GRAY
                    ) as Component
                }
                addRenderableWidget(
                    Button.builder(label()) { b ->
                        level.enabled = !level.enabled
                        b.message = label()
                    }.bounds(centerX - 155 + index * 52, y, 50, 20).build()
                )
            }
            y += 24
        }

        addRenderableWidget(
            Button.builder(Component.translatable("button.betterdurabilitynotifier.done")) { onClose() }
                .bounds(centerX - 100, y + 4, 200, 20)
                .build()
        )
    }

    private companion object {
        val BAR_STEPS = listOf(10, 15, 20, 25, 35, 50)
        const val LEVELS_PER_ROW = 6
    }

    private fun onOff(b: Boolean): Component = Component.translatable(
        if (b) "option.betterdurabilitynotifier.on" else "option.betterdurabilitynotifier.off"
    )

    override fun onClose() {
        ConfigManager.save()
        val parent = this.parent
        if (parent != null) {
            minecraft.setScreenAndShow(parent)
        } else {
            super.onClose()
        }
    }
}
