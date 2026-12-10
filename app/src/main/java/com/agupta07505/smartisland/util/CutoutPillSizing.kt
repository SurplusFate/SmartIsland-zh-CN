/*
 * 让药丸跟着摄像头挖孔走 —— 收起状态的药丸宽度按孔的大小算，而不是一个固定值。
 *
 * 之前药丸宽度是用户手调的固定值（默认 112 dp），跟本机的挖孔没有关系：
 * 挖孔小的机型上药丸显得过长、喧宾夺主；挖孔大的机型上药丸又盖不住孔，
 * 孔里的内容被挡住。孔的实际尺寸系统是知道的（DisplayCutout / WindowInsets），
 * 所以药丸直接按孔的尺寸算：刚好让开孔，两边留一点余量。
 *
 * 「孔的大小区间」给了一个容差：孔比下限窄就按下限（太窄的孔药丸不必跟着缩），
 * 比上限宽就按上限（刘海屏之类不该让药丸无限长）。
 */

package com.agupta07505.smartisland.util

import com.agupta07505.smartisland.data.SmartIslandSettings

/**
 * The width the collapsed pill should have for a hole of [cutoutWidthDp].
 *
 * @param cutoutWidthDp the hole's own width (dp); 0 when there is no hole to follow
 * @param sidePaddingDp room to leave beside the hole
 * @param minWidthDp the lower end of the allowed range (0 = no range)
 * @param maxWidthDp the upper end of the allowed range (0 = no range)
 * @param fallbackWidthDp the hand-set width to use when there is no hole
 */
fun cutoutSizedPillWidthDp(
    cutoutWidthDp: Float,
    sidePaddingDp: Float,
    minWidthDp: Float,
    maxWidthDp: Float,
    fallbackWidthDp: Float
): Float {
    if (cutoutWidthDp <= 0f) return fallbackWidthDp
    var width = cutoutWidthDp + 2f * sidePaddingDp
    if (minWidthDp > 0f) width = maxOf(width, minWidthDp)
    if (maxWidthDp > 0f) width = minOf(width, maxWidthDp)
    return width.coerceIn(SmartIslandSettings.MIN_WIDTH, SmartIslandSettings.MAX_WIDTH)
}

/**
 * The pill width for the current settings: sized to the hole when the switch is on, otherwise the
 * hand-set width.
 */
fun SmartIslandSettings.collapsedPillWidthDp(cutoutWidthDp: Float): Float =
    if (!cutoutSizedPill) width
    else cutoutSizedPillWidthDp(
        cutoutWidthDp = cutoutWidthDp,
        sidePaddingDp = cutoutSidePaddingDp,
        minWidthDp = cutoutWidthMinDp,
        maxWidthDp = cutoutWidthMaxDp,
        fallbackWidthDp = width
    )
