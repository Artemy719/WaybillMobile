package ru.bemz.waybill.ui.close

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputLayout
import ru.bemz.waybill.R
import ru.bemz.waybill.data.TripView
import ru.bemz.waybill.ui.BaseActivity
import ru.bemz.waybill.ui.DateTimeInput
import ru.bemz.waybill.ui.VmFactory
import ru.bemz.waybill.util.Format
import ru.bemz.waybill.util.TripCalc
import ru.bemz.waybill.util.Validator

/** Ввод данных о возвращении автомобиля и закрытие рейса. */
class CloseTripActivity : BaseActivity() {

    companion object {
        const val EXTRA_ID = "trip_id"
    }

    private val tripId by lazy { intent.getLongExtra(EXTRA_ID, 0) }
    private val viewModel: CloseTripViewModel by viewModels { VmFactory { CloseTripViewModel(repository, tripId) } }

    private var current: TripView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (redirected) return
        setContentView(R.layout.activity_close_trip)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val etReturn = findViewById<EditText>(R.id.etReturn)
        val etOdoIn = findViewById<EditText>(R.id.etOdoIn)
        val etFuelAdded = findViewById<EditText>(R.id.etFuelAdded)
        val etFuelIn = findViewById<EditText>(R.id.etFuelIn)
        val tilReturn = findViewById<TextInputLayout>(R.id.tilReturn)
        val tilOdoIn = findViewById<TextInputLayout>(R.id.tilOdoIn)
        val tilFuelAdded = findViewById<TextInputLayout>(R.id.tilFuelAdded)
        val tilFuelIn = findViewById<TextInputLayout>(R.id.tilFuelIn)
        val tvPreview = findViewById<TextView>(R.id.tvPreview)

        /** Предварительный расчёт пробега и расхода по мере ввода. */
        fun preview() {
            val v = current ?: return
            val odoIn = Validator.parse(etOdoIn.text?.toString())
            val added = Validator.parse(etFuelAdded.text?.toString()) ?: 0.0
            val fuelIn = Validator.parse(etFuelIn.text?.toString())
            tvPreview.text = if (odoIn == null || fuelIn == null) "" else {
                val t = TripCalc.totals(v.trip.odoOut, odoIn, v.trip.fuelOut, added, fuelIn,
                    v.trip.normSnapshot ?: v.carNorm)
                "Пробег ${Format.num(t.distance)} км · расход ${Format.num(t.fuelUsed)} л · " +
                    "по норме ${Format.num(t.fuelNorm)} л"
            }
        }

        etOdoIn.doAfterTextChanged { tilOdoIn.error = null; preview() }
        etFuelAdded.doAfterTextChanged { tilFuelAdded.error = null; preview() }
        etFuelIn.doAfterTextChanged { tilFuelIn.error = null; preview() }
        etReturn.setOnClickListener {
            DateTimeInput.pickDateTime(this, etReturn, viewModel.returnTime ?: System.currentTimeMillis()) {
                viewModel.returnTime = it
                tilReturn.error = null
            }
        }
        viewModel.returnTime?.let { etReturn.setText(Format.dateTime(it)) }

        findViewById<Button>(R.id.btnClose).setOnClickListener {
            var ok = true
            if (viewModel.returnTime == null) { tilReturn.error = "Укажите время"; ok = false }
            Validator.numberError(etOdoIn.text?.toString(), Validator.MAX_KM)?.let { tilOdoIn.error = it; ok = false }
            Validator.numberError(etFuelAdded.text?.toString(), Validator.MAX_LITRES)?.let { tilFuelAdded.error = it; ok = false }
            Validator.numberError(etFuelIn.text?.toString(), Validator.MAX_LITRES)?.let { tilFuelIn.error = it; ok = false }
            if (!ok) return@setOnClickListener
            MaterialAlertDialogBuilder(this)
                .setTitle("Закрыть рейс?")
                .setMessage("После закрытия путевой лист изменить нельзя.")
                .setPositiveButton("Закрыть рейс") { _, _ ->
                    viewModel.close(
                        Validator.parse(etOdoIn.text?.toString()),
                        Validator.parse(etFuelAdded.text?.toString()),
                        Validator.parse(etFuelIn.text?.toString())
                    )
                }
                .setNegativeButton("Отмена", null)
                .show()
        }

        viewModel.trip.observe(this) { v ->
            if (v == null) { finish(); return@observe }
            current = v
            title = v.trip.number
            findViewById<TextView>(R.id.tvInfo).text =
                "${v.carLabel()}\n${v.driverName}\nВыезд: ${Format.dateTime(v.trip.departure)}\n" +
                    "Одометр при выезде: ${Format.num(v.trip.odoOut)} км, топливо: ${Format.num(v.trip.fuelOut)} л"
            preview()
        }
        viewModel.result.observe(this) { event ->
            event.take()?.let { r ->
                if (r.ok) {
                    Toast.makeText(this, r.message, Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    showMessage(r.message)
                }
            }
        }
    }
}
