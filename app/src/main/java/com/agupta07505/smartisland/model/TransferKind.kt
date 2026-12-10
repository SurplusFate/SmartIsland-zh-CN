/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.model

import com.agupta07505.smartisland.R

/**
 * What a progress card (IslandMode.DownloadUpload) is doing. Each kind has its own Home switch and wording on the
 * card; `pointsUp` picks the arrow direction of the transfer glyph.
 *
 * [badgeRes] / [fallbackTitleRes] are string resource ids so the card wording can be localised.
 */
enum class TransferKind(val pointsUp: Boolean, val badgeRes: Int, val fallbackTitleRes: Int) {
    DOWNLOAD(false, R.string.tr_downloading, R.string.tr_downloading_file),
    UPLOAD(true, R.string.tr_uploading, R.string.tr_uploading_file),
    BACKUP(true, R.string.tr_backing_up, R.string.tr_backing_up_file),
    COPY_MOVE(false, R.string.tr_copying, R.string.tr_copying_files),
    DELETE(false, R.string.tr_deleting, R.string.tr_deleting_files),
    INSTALL(false, R.string.tr_installing, R.string.tr_installing_app)
}
