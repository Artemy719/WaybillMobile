package ru.bemz.waybill.util

import android.content.Context
import androidx.core.content.ContextCompat
import ru.bemz.waybill.R
import ru.bemz.waybill.data.TripStatus

object StatusColors {
    fun of(context: Context, status: String): Int = ContextCompat.getColor(
        context,
        when (status) {
            TripStatus.ISSUED -> R.color.status_issued
            TripStatus.CLOSED -> R.color.status_closed
            else -> R.color.status_draft
        }
    )
}
