package ru.bemz.waybill.ui.trip

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.viewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import ru.bemz.waybill.R
import ru.bemz.waybill.data.TripStatus
import ru.bemz.waybill.data.TripView
import ru.bemz.waybill.ui.BaseActivity
import ru.bemz.waybill.ui.VmFactory
import ru.bemz.waybill.ui.close.CloseTripActivity
import ru.bemz.waybill.ui.edit.TripEditActivity
import ru.bemz.waybill.util.Format
import ru.bemz.waybill.util.StatusColors
import ru.bemz.waybill.util.TripCalc

/** Карточка путевого листа: действия зависят от его состояния. */
class TripActivity : BaseActivity() {

    companion object {
        const val EXTRA_ID = "trip_id"
    }

    private val tripId by lazy { intent.getLongExtra(EXTRA_ID, 0) }
    private val viewModel: TripViewModel by viewModels { VmFactory { TripViewModel(repository, tripId) } }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (redirected) return
        setContentView(R.layout.activity_trip)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val btnEdit = findViewById<Button>(R.id.btnEdit)
        val btnIssue = findViewById<Button>(R.id.btnIssue)
        val btnReturn = findViewById<Button>(R.id.btnReturn)

        btnEdit.setOnClickListener {
            startActivity(Intent(this, TripEditActivity::class.java).putExtra(TripEditActivity.EXTRA_ID, tripId))
        }
        btnIssue.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Выдать путевой лист?")
                .setMessage("После выдачи изменить основные сведения будет нельзя.")
                .setPositiveButton("Выдать") { _, _ -> viewModel.issue() }
                .setNegativeButton("Отмена", null)
                .show()
        }
        btnReturn.setOnClickListener {
            startActivity(Intent(this, CloseTripActivity::class.java).putExtra(CloseTripActivity.EXTRA_ID, tripId))
        }

        viewModel.trip.observe(this) { view ->
            if (view == null) { finish(); return@observe }
            show(view)
            val status = view.trip.status
            btnEdit.visibility = if (status == TripStatus.DRAFT) View.VISIBLE else View.GONE
            btnIssue.visibility = if (status == TripStatus.DRAFT) View.VISIBLE else View.GONE
            btnReturn.visibility = if (status == TripStatus.ISSUED) View.VISIBLE else View.GONE
        }
        viewModel.message.observe(this) { event -> event.take()?.let { showMessage(it) } }
    }

    private fun show(v: TripView) {
        val t = v.trip
        title = t.number
        findViewById<TextView>(R.id.tvStatus).apply {
            text = t.status
            setTextColor(StatusColors.of(this@TripActivity, t.status))
        }
        findViewById<TextView>(R.id.tvMain).text = buildString {
            appendLine("Автомобиль: ${v.carLabel()}")
            appendLine("Водитель: ${v.driverName}")
            appendLine("Срок действия: ${Format.period(t.startDate, t.endDate)}")
            appendLine("Маршрут: ${t.route}")
            appendLine("Вид перевозки: ${t.carriage}")
            appendLine("Вид сообщения: ${t.message}")
            appendLine("Выезд: ${Format.dateTime(t.departure)}")
            appendLine("Одометр при выезде: ${Format.num(t.odoOut)} км")
            appendLine("Топливо при выезде: ${Format.num(t.fuelOut)} л")
            append("Медосмотр: ")
            append(if (t.medAdmitted) "допущен (${t.medWorker.ifBlank { "медработник не указан" }})" else "не отмечен")
            if (t.issuedBy.isNotBlank()) append("\nВыдал: ${Format.shortName(t.issuedBy)}")
        }
        val result = findViewById<TextView>(R.id.tvResult)
        if (t.status == TripStatus.CLOSED) {
            val norm = t.normSnapshot ?: v.carNorm
            val total = TripCalc.totals(t.odoOut, t.odoIn, t.fuelOut, t.fuelAdded, t.fuelIn, norm)
            result.text = buildString {
                appendLine("Возвращение: ${Format.dateTime(t.returnTime)}")
                appendLine("Одометр при возвращении: ${Format.num(t.odoIn)} км")
                appendLine("Заправлено: ${Format.num(t.fuelAdded)} л, остаток: ${Format.num(t.fuelIn)} л")
                appendLine("Пробег: ${Format.num(total.distance)} км")
                appendLine("Расход фактический: ${Format.num(total.fuelUsed)} л")
                appendLine("Расход по норме (${Format.num(norm)} л/100 км): ${Format.num(total.fuelNorm)} л")
                append("Отклонение: ${Format.num(total.deviation)} л")
                if (t.closedBy.isNotBlank()) append("\nЗакрыл: ${Format.shortName(t.closedBy)}")
            }
            result.visibility = View.VISIBLE
        } else {
            result.visibility = View.GONE
        }
    }
}
