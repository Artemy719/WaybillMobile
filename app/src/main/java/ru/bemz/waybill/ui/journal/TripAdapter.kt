package ru.bemz.waybill.ui.journal

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ru.bemz.waybill.R
import ru.bemz.waybill.data.TripView
import ru.bemz.waybill.util.Format
import ru.bemz.waybill.util.StatusColors

class TripAdapter(private val onClick: (TripView) -> Unit) :
    ListAdapter<TripView, TripAdapter.Holder>(Diff) {

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val number: TextView = view.findViewById(R.id.tvNumber)
        val status: TextView = view.findViewById(R.id.tvStatus)
        val carDriver: TextView = view.findViewById(R.id.tvCarDriver)
        val details: TextView = view.findViewById(R.id.tvDetails)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_trip, parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = getItem(position)
        val t = item.trip
        holder.number.text = t.number
        holder.status.text = t.status
        holder.status.setTextColor(StatusColors.of(holder.itemView.context, t.status))
        holder.carDriver.text = "${item.plate} · ${Format.shortName(item.driverName)}"
        holder.details.text = "${Format.period(t.startDate, t.endDate)} · ${t.route}"
        holder.itemView.setOnClickListener { onClick(item) }
    }

    private object Diff : DiffUtil.ItemCallback<TripView>() {
        override fun areItemsTheSame(a: TripView, b: TripView) = a.trip.id == b.trip.id
        override fun areContentsTheSame(a: TripView, b: TripView) = a == b
    }
}
