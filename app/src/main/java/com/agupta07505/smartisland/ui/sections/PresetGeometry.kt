/*
 * 布局预设按屏幕宽度换算 —— 让预设窄屏/宽屏上都协调。
 *
 * 之前所有预设宽度都是写死的 dp（112 / 150 / 175 / 105），换个屏幕宽度观感就变。
 * 这里改成「以屏幕宽度为基准的比例」，再夹到设置项允许的范围内。
 */

package com.agupta07505.smartisland.ui.sections

import com.agupta07505.smartisland.data.SmartIslandSettings
import kotlin.math.absoluteValue

/**
 * 预设几何：按屏幕宽度算出的宽度/高度/偏移。
 *
 * 比例的来历（以 411 dp 宽的常见机型为基准，411 dp 上算出的值与上游写死的值一致，
 * 所以老设备上的观感不变）：
 *  - 居中挖孔  112/411 ≈ 27.3%   高度 34
 *  - 宽岛      150/411 ≈ 36.5%   高度 38
 *  - 角落      105/411 ≈ 25.5%   高度 34
 *  - iPhone 刘海 175/411 ≈ 42.6% 高度 35（刘海本身要够宽，这个比例偏大但仍夹在上限内）
 */
internal object PresetGeometry {

    /** 比例基准屏宽：411 dp 是最常见的竖屏逻辑宽度，比例以它为分母。 */
    private const val REFERENCE_SCREEN_DP = 411f

    private const val CENTER_RATIO = 112f / REFERENCE_SCREEN_DP
    private const val WIDE_RATIO = 150f / REFERENCE_SCREEN_DP
    private const val CORNER_RATIO = 105f / REFERENCE_SCREEN_DP
    private const val NOTCH_RATIO = 175f / REFERENCE_SCREEN_DP

    private const val CENTER_HEIGHT = 34f
    private const val WIDE_HEIGHT = 38f
    private const val CORNER_HEIGHT = 34f
    private const val NOTCH_HEIGHT = 35f

    /** 角落预设：药丸中心离屏幕中心的水平距离留出的边距（dp）。 */
    private const val CORNER_EDGE_MARGIN_DP = 40f

    /** 高度不随屏幕缩放——太矮会放不下字，太高会挡住挖孔。 */
    private fun heightFor(h: Float) = h.coerceIn(SmartIslandSettings.MIN_HEIGHT, SmartIslandSettings.MAX_HEIGHT)

    /** 宽度按比例算，再夹进设置项允许的范围。 */
    private fun widthFor(screenWidthDp: Float, ratio: Float): Float {
        if (screenWidthDp <= 0f) return (ratio * REFERENCE_SCREEN_DP).coerceIn(SmartIslandSettings.MIN_WIDTH, SmartIslandSettings.MAX_WIDTH)
        return (screenWidthDp * ratio)
            .coerceIn(SmartIslandSettings.MIN_WIDTH, SmartIslandSettings.MAX_WIDTH)
    }

    data class Preset(val width: Float, val height: Float, val xOffset: Float, val yOffset: Float)

    /** 居中挖孔：药丸正对屏幕中间。 */
    fun center(screenWidthDp: Float) = Preset(
        width = widthFor(screenWidthDp, CENTER_RATIO),
        height = heightFor(CENTER_HEIGHT),
        xOffset = 0f,
        yOffset = 10f
    )

    /** 宽岛：横向更舒展的展开区。 */
    fun wide(screenWidthDp: Float) = Preset(
        width = widthFor(screenWidthDp, WIDE_RATIO),
        height = heightFor(WIDE_HEIGHT),
        xOffset = 0f,
        yOffset = 12f
    )

    /**
     * 角落：药丸挪到屏幕左/右角。
     *
     * 药丸中心贴到屏幕边缘需要偏移 = 屏宽/2 - 药丸宽/2，这个值随屏宽增长，
     * 而设置项的 xOffset 上限（MAX_X_OFFSET）是固定的 140 dp —— 上游用「屏宽/2 - 40」
     * 的固定边距，360 dp 以上的机型一律顶到 140，等于没适配。
     *
     * 这里改成按屏宽比例算边距（窄屏能真正贴角），结果仍夹在设置项允许的范围内，
     * 所以不会写出越界值、也不会影响已有存档的合法区间。
     */
    fun corner(screenWidthDp: Float, side: Int): Preset {
        val width = widthFor(screenWidthDp, CORNER_RATIO)
        val half = if (screenWidthDp > 0f) screenWidthDp / 2f else REFERENCE_SCREEN_DP / 2f
        // 边距按屏宽缩放：411 dp 上仍是 40 dp，窄屏相应收窄。
        val margin = if (screenWidthDp > 0f) CORNER_EDGE_MARGIN_DP * screenWidthDp / REFERENCE_SCREEN_DP
                     else CORNER_EDGE_MARGIN_DP
        // 优先让药丸贴到屏幕边缘；超出上限时退回到「中心 - 边距」，保证不会顶死在上限。
        val edgeAligned = half - width / 2f
        val marginBased = half - margin
        val raw = if (edgeAligned.absoluteValue <= SmartIslandSettings.MAX_X_OFFSET) edgeAligned else marginBased
        val x = raw.coerceIn(SmartIslandSettings.MIN_X_OFFSET.toFloat(), SmartIslandSettings.MAX_X_OFFSET.toFloat())
        return Preset(
            width = width,
            height = heightFor(CORNER_HEIGHT),
            xOffset = if (side < 0) -x else x,
            yOffset = 10f
        )
    }

    /** iPhone 刘海模式：停靠在顶边，宽度要够像刘海。 */
    fun notch(screenWidthDp: Float) = Preset(
        width = widthFor(screenWidthDp, NOTCH_RATIO),
        height = heightFor(NOTCH_HEIGHT),
        xOffset = 0f,
        yOffset = 0f
    )

    /** 药丸宽度接近半屏时容易误触，这留一点余量。 */
    fun isNearScreenHalf(screenWidthDp: Float, width: Float): Boolean =
        screenWidthDp > 0f && width >= screenWidthDp * 0.42f
}
