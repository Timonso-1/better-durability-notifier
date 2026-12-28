package de.timonso.betterdurabilitynotifier.client.notification

import de.timonso.betterdurabilitynotifier.client.config.ConfigManager
import de.timonso.betterdurabilitynotifier.client.config.HudPosition
import de.timonso.betterdurabilitynotifier.client.config.ModConfig
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import kotlin.math.roundToInt
import kotlin.math.sin

object DurabilityHud {
    private const val CARD_WIDTH = 140
    private const val WARNING_WIDTH = 176
    private const val MAX_WIDTH = 210
    private const val HEADER_HEIGHT = 13
    private const val SLIDE_MILLIS = 200L
    private const val CRITICAL_PERCENT = 10

    private const val HOTBAR_OFFSET = 72
    private const val TOP_RIGHT_Y = 52

    private class Popup(val stack: ItemStack, val percent: Int, val big: Boolean, val start: Long, val duration: Long)

    private var popup: Popup? = null

    fun show(stack: ItemStack, percent: Int, big: Boolean, durationMillis: Long) {
        popup = Popup(stack.copy(), percent, big, System.currentTimeMillis(), durationMillis)
    }

    fun clear() {
        popup = null
    }

    fun render(graphics: GuiGraphicsExtractor) {
        val client = Minecraft.getInstance()
        val config = ConfigManager.current
        if (client.gui.hud.isHidden || !config.enabled) return

        val now = System.currentTimeMillis()
        val current = popup?.takeIf { now - it.start < it.duration }
        popup = current
        val low = DurabilityWatcher.lowest

        val small = current?.takeIf { !it.big }
        if (small != null) {
            val visible = if (low != null) 1f else slide(small, now)
            drawAtPosition(graphics, client.font, small.stack, small.percent, config, visible, now)
        } else if (low != null) {
            drawAtPosition(graphics, client.font, low.stack, low.percent, config, 1f, now)
        }

        if (current != null && current.big) {
            val height = HEADER_HEIGHT + bodyHeight(config)
            val targetY = graphics.guiHeight() / 6
            val y = targetY - ((1f - slide(current, now)) * (targetY + height)).roundToInt()
            val header = Component.translatable("title.betterdurabilitynotifier.warning")
            val width = cardWidth(client.font, current.stack, WARNING_WIDTH)
            val x = (graphics.guiWidth() - width) / 2
            drawCard(graphics, client.font, x, y, width, current.stack, current.percent, config, header, now)
        }
    }

    private fun slide(popup: Popup, now: Long): Float {
        val elapsed = now - popup.start
        val progress = (minOf(elapsed, popup.duration - elapsed).toFloat() / SLIDE_MILLIS).coerceIn(0f, 1f)
        return 1f - (1f - progress) * (1f - progress)
    }

    private fun drawAtPosition(
        graphics: GuiGraphicsExtractor,
        font: Font,
        stack: ItemStack,
        percent: Int,
        config: ModConfig,
        visible: Float,
        now: Long,
    ) {
        val height = bodyHeight(config)
        val width = cardWidth(font, stack, CARD_WIDTH)
        val hidden = 1f - visible
        val x: Int
        val y: Int
        when (config.hudPosition) {
            HudPosition.HOTBAR -> {
                x = (graphics.guiWidth() - width) / 2
                val target = graphics.guiHeight() - HOTBAR_OFFSET - height
                y = target + (hidden * (graphics.guiHeight() - target)).roundToInt()
            }
            HudPosition.TOP_LEFT -> {
                x = 4 - (hidden * (width + 4)).roundToInt()
                y = 4
            }
            HudPosition.TOP_RIGHT -> {
                x = graphics.guiWidth() - width - 4 + (hidden * (width + 4)).roundToInt()
                y = TOP_RIGHT_Y
            }
        }
        drawCard(graphics, font, x, y, width, stack, percent, config, null, now)
    }

    private fun cardWidth(font: Font, stack: ItemStack, minimum: Int): Int =
        (27 + font.width(stack.hoverName.getString()) + 8 + font.width("100%") + 6).coerceIn(minimum, MAX_WIDTH)

    private fun bodyHeight(config: ModConfig): Int = if (config.showRemainingActions) 36 else 27

    private fun drawCard(
        graphics: GuiGraphicsExtractor,
        font: Font,
        x: Int,
        y: Int,
        width: Int,
        stack: ItemStack,
        percent: Int,
        config: ModConfig,
        header: Component?,
        now: Long,
    ) {
        val value = percent.coerceIn(0, 100)
        val color = colorFor(value)
        val critical = value <= CRITICAL_PERCENT
        val height = bodyHeight(config) + if (header != null) HEADER_HEIGHT else 0

        val background = 0xD8101015.toInt()
        graphics.fill(x + 1, y, x + width - 1, y + height, background)
        graphics.fill(x, y + 1, x + 1, y + height - 1, background)
        graphics.fill(x + width - 1, y + 1, x + width, y + height - 1, background)

        val alpha = if (critical) (165 + 90 * sin(now / 120.0)).toInt() else 150
        val border = withAlpha(color, alpha)
        graphics.fill(x + 1, y, x + width - 1, y + 1, border)
        graphics.fill(x + 1, y + height - 1, x + width - 1, y + height, border)
        graphics.fill(x, y + 1, x + 1, y + height - 1, border)
        graphics.fill(x + width - 1, y + 1, x + width, y + height - 1, border)

        var top = y
        if (header != null) {
            graphics.fill(x + 1, y + 1, x + width - 1, y + HEADER_HEIGHT, withAlpha(color, 80))
            graphics.centeredText(font, header, x + width / 2, y + 3, WHITE)
            top += HEADER_HEIGHT
        }

        val shake = if (critical) sin(now / 45.0).roundToInt() else 0
        graphics.item(stack, x + 6 + shake, top + (bodyHeight(config) - 16) / 2)

        val left = x + 27
        val right = x + width - 6
        val percentText = "$value%"
        val percentWidth = font.width(percentText)
        val nameSpace = right - left - percentWidth - 4
        var name = stack.hoverName.getString()
        if (font.width(name) > nameSpace) {
            name = font.plainSubstrByWidth(name, nameSpace - font.width("...")) + "..."
        }
        graphics.text(font, name, left, top + 5, WHITE, true)
        graphics.text(font, percentText, right - percentWidth, top + 5, color, true)

        val barY = top + 17
        val barWidth = right - left
        val filled = if (value == 0) 0 else (barWidth * value / 100).coerceAtLeast(1)
        graphics.fill(left - 1, barY - 1, right + 1, barY + 6, 0xFF000000.toInt())
        graphics.fill(left, barY, right, barY + 5, 0xFF2A2A31.toInt())
        graphics.fillGradient(left, barY, left + filled, barY + 5, shade(color, 1.25f), shade(color, 0.7f))
        graphics.fill(left, barY, left + filled, barY + 1, 0x50FFFFFF)
        for (step in 1..9) {
            val tick = left + barWidth * step / 10
            graphics.fill(tick, barY, tick + 1, barY + 5, 0x60000000)
        }

        if (config.showRemainingActions) {
            val key = if (DurabilityMath.isElytra(stack)) "flight_time" else "remaining_actions"
            val remaining = Component.translatable("tooltip.betterdurabilitynotifier.$key", DurabilityMath.remainingText(stack))
            graphics.text(font, remaining, left, top + 25, 0xFFA0A0AA.toInt(), false)
        }
    }

    private const val WHITE = -1

    private val COLOR_STOPS = listOf(
        0 to 0xEB3C32,
        20 to 0xFF961E,
        50 to 0xF5CD3C,
        100 to 0x50C86E,
    )

    private fun colorFor(percent: Int): Int {
        val (from, to) = COLOR_STOPS.zipWithNext().first { percent <= it.second.first }
        val t = (percent - from.first).toFloat() / (to.first - from.first)
        fun mix(shift: Int): Int {
            val a = (from.second shr shift) and 0xFF
            val b = (to.second shr shift) and 0xFF
            return (a + (b - a) * t).roundToInt()
        }
        return (0xFF shl 24) or (mix(16) shl 16) or (mix(8) shl 8) or mix(0)
    }

    private fun shade(color: Int, factor: Float): Int {
        fun channel(shift: Int) = (((color shr shift) and 0xFF) * factor).roundToInt().coerceAtMost(255)
        return (0xFF shl 24) or (channel(16) shl 16) or (channel(8) shl 8) or channel(0)
    }

    private fun withAlpha(color: Int, alpha: Int): Int = (alpha.coerceIn(0, 255) shl 24) or (color and 0xFFFFFF)
}
