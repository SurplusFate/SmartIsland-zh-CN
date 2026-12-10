/*
 * 布局预设的相对几何。
 *
 * 上游的问题：预设的宽度是写死的绝对值（居中 112 / 宽岛 150 / 刘海 175 / 角落 105 dp），
 * 用户在设置里把默认宽度调过之后，点预设又会被拉回那个固定值，预设与用户的选择互相打架。
 *
 * 这里改成「相对当前默认宽度」的调整：
 *   - 居中挖孔 = 默认宽度（保持用户设好的宽度不变，只把位置归中）
 *   - 宽岛     = 默认宽度 × 1.34（与上游 150/112 的比例一致）
 *   - 角落     = 默认宽度 × 0.94（与上游 105/112 的比例一致）
 *   - 刘海模式 = 按屏幕宽度给，但要够宽像刘海
 *
 * 药丸「有事件时撑开」的宽度由 contentPillWidthPercent 控制，与这里无关；
 * 撑开时不能超出屏幕的限制见 data/OrientationProfile.kt 的 contentRoomDp。
 */

package com.agupta07505.smartisland.ui.sections

import com.agupta07505.smartisland.data.SmartIslandSettings
import kotlin.math.absoluteValue

internal object PresetGeometry {

    /** 宽岛相对默认宽度的倍数（上游 150/112 ≈ 1.34）。 */
    private const val WIDE_FACTOR = 1.34f

    /** 角落相对默认宽度的倍数（上游 105/112 ≈ 0.94）。 */
    private const val CORNER_FACTOR = 0.94f

    /** 刘海模式药丸占屏幕宽度的比例（上游 175 dp ≈ 411 dp 屏的 42.6%）。 */
    private const val NOTCH_SCREEN_RATIO = 0.4258f

    data class Preset(val width: Float, val height: Float, val xOffset: Float, val yOffset: Float)

    /**
     * 居中挖孔：宽度就是用户设的默认宽度，只把位置归中。
     */
    fun center(defaultWidth: Float) = Preset(
        width = defaultWidth,
        height = 34f.coerceIn(SmartIslandSettings.MIN_HEIGHT, SmartIslandSettings.MAX_HEIGHT),
        xOffset = 0f,
        yOffset = 10f
    )

    /** 宽岛：比默认宽度宽一些，横向更舒展。 */
    fun wide(defaultWidth: Float) = Preset(
        width = (defaultWidth * WIDE_FACTOR)
            .coerceIn(SmartIslandSettings.MIN_WIDTH, SmartIslandSettings.MAX_WIDTH),
        height = 38f.coerceIn(SmartIslandSettings.MIN_HEIGHT, SmartIslandSettings.MAX_HEIGHT),
        xOffset = 0f,
        yOffset = 12f
    )

    /**
     * 角落：比默认宽度略窄，挪到屏幕左/右角。
     *
     * 偏移贴着屏幕边缘走：药丸中心 = 屏宽/2 − 药丸宽/2。
     * 上游用的是「屏宽/2 − 40 dp」的固定边距，而 xOffset 上限只有 140 dp，
     * 360 dp 以上的机型一律顶到上限，等于完全没有自适应。
     */
    fun corner(defaultWidth: Float, screenWidthDp: Float, side: Int): Preset {
        val width = (defaultWidth * CORNER_FACTOR)
            .coerceIn(SmartIslandSettings.MIN_WIDTH, SmartIslandSettings.MAX_WIDTH)
        val half = if (screenWidthDp > 0f) screenWidthDp / 2f else 0f
        val edgeAligned = half - width / 2f
        // 贴边偏移超出设置上限时，退回到一个保守的角落位置。
        val fallback = half - 40f
        val raw = if (edgeAligned.absoluteValue <= SmartIslandSettings.MAX_X_OFFSET) edgeAligned else fallback
        val x = raw.coerceIn(SmartIslandSettings.MIN_X_OFFSET.toFloat(), SmartIslandSettings.MAX_X_OFFSET.toFloat())
        return Preset(
            width = width,
            height = 34f.coerceIn(SmartIslandSettings.MIN_HEIGHT, SmartIslandSettings.MAX_HEIGHT),
            xOffset = if (side < 0) -x else x,
            yOffset = 10f
        )
    }

    /**
     * iPhone 刘海模式：药丸停靠在顶边，宽度要够像刘海。
     * 这个模式没有自己的挖孔可用，按屏幕宽度给（上游是固定 175 dp）。
     */
    fun notch(screenWidthDp: Float): Preset {
        val raw = if (screenWidthDp > 0f) screenWidthDp * NOTCH_SCREEN_RATIO else 0f
        val width = if (raw <= 0f) 175f
            else raw.coerceIn(SmartIslandSettings.MIN_WIDTH, SmartIslandSettings.MAX_WIDTH)
        return Preset(
            width = width,
            height = 35f.coerceIn(SmartIslandSettings.MIN_HEIGHT, SmartIslandSettings.MAX_HEIGHT),
            xOffset = 0f,
            yOffset = 0f
        )
    }

    /**
     * 宽度滑块的实际上限：不能超过屏幕宽度减去两侧留白。
     *
     * 上游用的是固定的 180 dp 上限，在窄屏（360 dp 宽）上药丸根本放不下，
     * 滑块却还能拖到超屏的值。这里的上限按本机屏宽算。
     */
    fun maxWidthForScreen(screenWidthDp: Float): Float {
        if (screenWidthDp <= 0f) return SmartIslandSettings.MAX_WIDTH
        val room = screenWidthDp - 2f * SCREEN_EDGE_MARGIN_DP
        return room.coerceIn(SmartIslandSettings.MIN_WIDTH, SmartIslandSettings.MAX_WIDTH.toFloat())
    }

    /**
     * 水平偏移滑块的实际上限：药丸贴到屏幕边缘时它的中心离屏幕中心多远。
     * 固定 140 dp 的上限在宽屏上会让药丸到不了边，在窄屏上又太远。
     */
    fun maxOffsetForScreen(screenWidthDp: Float, maxWidthDp: Float): Float {
        if (screenWidthDp <= 0f) return SmartIslandSettings.MAX_X_OFFSET
        val edgeAligned = screenWidthDp / 2f - maxWidthDp / 2f
        return edgeAligned.coerceIn(SmartIslandSettings.MIN_X_OFFSET.toFloat(), SmartIslandSettings.MAX_X_OFFSET.toFloat())
    }

    /** 药丸与屏幕边缘之间至少留这么多。 */
    private const val SCREEN_EDGE_MARGIN_DP = 8f
}
