/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.model

import com.agupta07505.smartisland.R

/** Where a transfer card is in its life; shown as the badge on the expanded card. [badgeRes] is a string resource id. */
enum class TransferState(val badgeRes: Int?) {
    ACTIVE(null),
    PAUSED(R.string.tr_paused),
    WAITING(R.string.tr_waiting),
    FAILED(R.string.tr_failed),
    COMPLETE(R.string.tr_done)
}
