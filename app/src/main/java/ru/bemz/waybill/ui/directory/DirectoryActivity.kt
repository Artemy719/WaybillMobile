package ru.bemz.waybill.ui.directory

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.viewModels
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButtonToggleGroup
import ru.bemz.waybill.R
import ru.bemz.waybill.data.Car
import ru.bemz.waybill.data.Driver
import ru.bemz.waybill.ui.BaseActivity
import ru.bemz.waybill.ui.VmFactory
import ru.bemz.waybill.util.Format

/** Строка справочника. */
data class DirItem(val key: String, val title: String, val subtitle: String)

object DirMapper {
    fun car(c: Car) = DirItem(
        "c${c.id}", c.label(),
        "${c.type} · пробег ${Format.num(c.odometer)} км · норма ${Format.num(c.norm)} л/100 км" +
            if (c.active) "" else " · не активен"
    )

    fun driver(d: Driver) = DirItem(
        "d${d.id}", d.fullName,
        "ВУ ${d.license} от ${Format.date(d.licenseDate)} · ${d.phone}" + if (d.active) "" else " · не активен"
    )
}

/** Просмотр справочников автомобилей и водителей (ведутся в десктопном приложении). */
class DirectoryActivity : BaseActivity() {

    private val viewModel: DirectoryViewModel by viewModels { VmFactory { DirectoryViewModel(repository) } }
    private val adapter = DirAdapter()
    private var showCars = true
    private var cars: List<DirItem> = emptyList()
    private var drivers: List<DirItem> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (redirected) return
        setContentView(R.layout.activity_directory)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        findViewById<RecyclerView>(R.id.rvItems).adapter = adapter

        findViewById<MaterialButtonToggleGroup>(R.id.toggle).addOnButtonCheckedListener { _, id, checked ->
            if (checked) {
                showCars = id == R.id.btnCars
                refresh()
            }
        }
        viewModel.cars.observe(this) { list -> cars = list.map(DirMapper::car); refresh() }
        viewModel.drivers.observe(this) { list -> drivers = list.map(DirMapper::driver); refresh() }
    }

    private fun refresh() = adapter.submitList(if (showCars) cars else drivers)

    private class DirAdapter : ListAdapter<DirItem, DirAdapter.Holder>(Diff) {
        class Holder(view: View) : RecyclerView.ViewHolder(view) {
            val title: TextView = view.findViewById(R.id.tvTitle)
            val subtitle: TextView = view.findViewById(R.id.tvSubtitle)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_directory, parent, false))

        override fun onBindViewHolder(holder: Holder, position: Int) {
            val item = getItem(position)
            holder.title.text = item.title
            holder.subtitle.text = item.subtitle
        }

        object Diff : DiffUtil.ItemCallback<DirItem>() {
            override fun areItemsTheSame(a: DirItem, b: DirItem) = a.key == b.key
            override fun areContentsTheSame(a: DirItem, b: DirItem) = a == b
        }
    }
}
