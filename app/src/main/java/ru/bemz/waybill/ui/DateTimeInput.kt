package ru.bemz.waybill.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.widget.EditText
import ru.bemz.waybill.util.Format
import java.util.Calendar

/** Выбор даты и времени через системные диалоги; значение хранится в миллисекундах. */
object DateTimeInput {

    fun pickDate(context: Context, field: EditText, current: Long?, onPicked: (Long) -> Unit) {
        val c = Calendar.getInstance().apply { if (current != null) timeInMillis = current }
        DatePickerDialog(context, { _, y, m, d ->
            val ms = Calendar.getInstance().apply { set(y, m, d, 0, 0, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis
            field.setText(Format.date(ms))
            onPicked(ms)
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
    }

    fun pickDateTime(context: Context, field: EditText, current: Long?, onPicked: (Long) -> Unit) {
        val c = Calendar.getInstance().apply { if (current != null) timeInMillis = current }
        DatePickerDialog(context, { _, y, m, d ->
            TimePickerDialog(context, { _, h, min ->
                val ms = Calendar.getInstance().apply { set(y, m, d, h, min, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis
                field.setText(Format.dateTime(ms))
                onPicked(ms)
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show()
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
    }
}
