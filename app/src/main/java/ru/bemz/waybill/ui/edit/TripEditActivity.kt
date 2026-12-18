package ru.bemz.waybill.ui.edit

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputLayout
import ru.bemz.waybill.R
import ru.bemz.waybill.data.Dictionaries
import ru.bemz.waybill.data.DraftInput
import ru.bemz.waybill.ui.BaseActivity
import ru.bemz.waybill.ui.DateTimeInput
import ru.bemz.waybill.ui.VmFactory
import ru.bemz.waybill.util.Format
import ru.bemz.waybill.util.Validator

/** Создание и изменение черновика путевого листа. */
class TripEditActivity : BaseActivity() {

    companion object {
        const val EXTRA_ID = "trip_id"
    }

    private val tripId by lazy { intent.getLongExtra(EXTRA_ID, 0) }
    private val viewModel: TripEditViewModel by viewModels { VmFactory { TripEditViewModel(repository, tripId) } }

    private lateinit var spCar: Spinner
    private lateinit var spDriver: Spinner
    private lateinit var spCarriage: Spinner
    private lateinit var spMessage: Spinner
    private lateinit var etRoute: EditText
    private lateinit var etStart: EditText
    private lateinit var etEnd: EditText
    private lateinit var etDeparture: EditText
    private lateinit var etOdoOut: EditText
    private lateinit var etFuelOut: EditText
    private lateinit var etMedWorker: EditText
    private lateinit var swMed: SwitchMaterial
    private lateinit var tilRoute: TextInputLayout
    private lateinit var tilEnd: TextInputLayout
    private lateinit var tilOdoOut: TextInputLayout
    private lateinit var tilFuelOut: TextInputLayout
    private lateinit var tilMedWorker: TextInputLayout

    private var carIds: List<Long> = emptyList()
    private var carOdometers: List<Double> = emptyList()
    private var driverIds: List<Long> = emptyList()
    private var filled = false
    private var autoOdo: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (redirected) return
        setContentView(R.layout.activity_trip_edit)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        if (tripId != 0L) setTitle(R.string.btn_edit)
        bindViews()
        filled = savedInstanceState != null

        spCarriage.adapter = adapterOf(Dictionaries.carriage)
        spMessage.adapter = adapterOf(Dictionaries.message)

        etRoute.doAfterTextChanged { tilRoute.error = null }
        etOdoOut.doAfterTextChanged { tilOdoOut.error = null }
        etFuelOut.doAfterTextChanged { tilFuelOut.error = null }
        etMedWorker.doAfterTextChanged { tilMedWorker.error = null }
        swMed.setOnCheckedChangeListener { _, checked -> tilMedWorker.isEnabled = checked }

        etStart.setOnClickListener {
            DateTimeInput.pickDate(this, etStart, viewModel.startDate) { viewModel.startDate = it; tilEnd.error = null }
        }
        etEnd.setOnClickListener {
            DateTimeInput.pickDate(this, etEnd, viewModel.endDate) { viewModel.endDate = it; tilEnd.error = null }
        }
        etDeparture.setOnClickListener {
            DateTimeInput.pickDateTime(this, etDeparture, viewModel.departure ?: viewModel.startDate) { viewModel.departure = it }
        }

        spCar.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                // Для нового листа одометр подставляется из карточки автомобиля
                val text = etOdoOut.text?.toString().orEmpty()
                if (tripId == 0L && position < carOdometers.size && (text.isBlank() || text == autoOdo)) {
                    autoOdo = Format.num(carOdometers[position])
                    etOdoOut.setText(autoOdo)
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        findViewById<Button>(R.id.btnSave).setOnClickListener { save() }

        viewModel.form.observe(this) { form ->
            carIds = form.cars.map { it.id }
            carOdometers = form.cars.map { it.odometer }
            driverIds = form.drivers.map { it.id }
            spCar.adapter = adapterOf(form.cars.map { it.label() })
            spDriver.adapter = adapterOf(form.drivers.map { it.fullName })
            if (!filled) {
                filled = true
                form.trip?.let { t ->
                    spCar.setSelection(carIds.indexOf(t.carId).coerceAtLeast(0))
                    spDriver.setSelection(driverIds.indexOf(t.driverId).coerceAtLeast(0))
                    spCarriage.setSelection(Dictionaries.carriage.indexOf(t.carriage).coerceAtLeast(0))
                    spMessage.setSelection(Dictionaries.message.indexOf(t.message).coerceAtLeast(0))
                    etRoute.setText(t.route)
                    etOdoOut.setText(Format.num(t.odoOut))
                    etFuelOut.setText(Format.num(t.fuelOut))
                    swMed.isChecked = t.medAdmitted
                    etMedWorker.setText(t.medWorker)
                }
            }
            etStart.setText(Format.date(viewModel.startDate))
            etEnd.setText(Format.date(viewModel.endDate))
            viewModel.departure?.let { etDeparture.setText(Format.dateTime(it)) }
            tilMedWorker.isEnabled = swMed.isChecked
        }
        viewModel.result.observe(this) { event ->
            event.take()?.let { r ->
                if (r.ok) {
                    Toast.makeText(this, r.message, Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    showMessage(r.message)
                }
            }
        }
    }

    private fun bindViews() {
        spCar = findViewById(R.id.spCar)
        spDriver = findViewById(R.id.spDriver)
        spCarriage = findViewById(R.id.spCarriage)
        spMessage = findViewById(R.id.spMessage)
        etRoute = findViewById(R.id.etRoute)
        etStart = findViewById(R.id.etStart)
        etEnd = findViewById(R.id.etEnd)
        etDeparture = findViewById(R.id.etDeparture)
        etOdoOut = findViewById(R.id.etOdoOut)
        etFuelOut = findViewById(R.id.etFuelOut)
        etMedWorker = findViewById(R.id.etMedWorker)
        swMed = findViewById(R.id.swMed)
        tilRoute = findViewById(R.id.tilRoute)
        tilEnd = findViewById(R.id.tilEnd)
        tilOdoOut = findViewById(R.id.tilOdoOut)
        tilFuelOut = findViewById(R.id.tilFuelOut)
        tilMedWorker = findViewById(R.id.tilMedWorker)
    }

    private fun adapterOf(items: List<String>) =
        ArrayAdapter(this, android.R.layout.simple_spinner_item, items).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

    /** Проверка полей формы; при ошибке выделяется поле, черновик не сохраняется. */
    private fun save() {
        if (carIds.isEmpty() || driverIds.isEmpty()) {
            showMessage("Нет активных автомобилей или водителей.")
            return
        }
        var ok = true
        if (etRoute.text.isNullOrBlank()) { tilRoute.error = "Заполните поле"; ok = false }
        Validator.numberError(etOdoOut.text?.toString(), Validator.MAX_KM, required = false)?.let { tilOdoOut.error = it; ok = false }
        Validator.numberError(etFuelOut.text?.toString(), Validator.MAX_LITRES, required = false)?.let { tilFuelOut.error = it; ok = false }
        if (viewModel.endDate < viewModel.startDate) { tilEnd.error = "Раньше начала срока"; ok = false }
        if (swMed.isChecked && etMedWorker.text.isNullOrBlank()) {
            tilMedWorker.error = "Укажите медработника"; ok = false }
        if (!ok) return

        viewModel.save(
            DraftInput(
                carId = carIds[spCar.selectedItemPosition.coerceAtLeast(0)],
                driverId = driverIds[spDriver.selectedItemPosition.coerceAtLeast(0)],
                route = etRoute.text.toString(),
                carriage = Dictionaries.carriage[spCarriage.selectedItemPosition.coerceAtLeast(0)],
                message = Dictionaries.message[spMessage.selectedItemPosition.coerceAtLeast(0)],
                startDate = viewModel.startDate,
                endDate = viewModel.endDate,
                departure = viewModel.departure,
                odoOut = Validator.parse(etOdoOut.text?.toString()),
                fuelOut = Validator.parse(etFuelOut.text?.toString()),
                medAdmitted = swMed.isChecked,
                medWorker = if (swMed.isChecked) etMedWorker.text.toString() else ""
            )
        )
    }
}
