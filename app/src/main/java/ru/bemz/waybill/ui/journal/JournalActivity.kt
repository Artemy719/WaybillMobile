package ru.bemz.waybill.ui.journal

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.activity.viewModels
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import ru.bemz.waybill.R
import ru.bemz.waybill.Session
import ru.bemz.waybill.data.TripStatus
import ru.bemz.waybill.ui.BaseActivity
import ru.bemz.waybill.ui.VmFactory
import ru.bemz.waybill.ui.directory.DirectoryActivity
import ru.bemz.waybill.ui.edit.TripEditActivity
import ru.bemz.waybill.ui.login.LoginActivity
import ru.bemz.waybill.ui.trip.TripActivity

class JournalActivity : BaseActivity() {

    private val viewModel: JournalViewModel by viewModels { VmFactory { JournalViewModel(repository) } }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (redirected) return
        setContentView(R.layout.activity_journal)

        findViewById<TextView>(R.id.tvUser).text = "${Session.role}: ${Session.shortName}"

        val adapter = TripAdapter { item ->
            startActivity(Intent(this, TripActivity::class.java).putExtra(TripActivity.EXTRA_ID, item.trip.id))
        }
        findViewById<RecyclerView>(R.id.rvTrips).adapter = adapter
        val empty = findViewById<TextView>(R.id.tvEmpty)

        findViewById<EditText>(R.id.etSearch).doAfterTextChanged { viewModel.setQuery(it?.toString().orEmpty()) }
        findViewById<ChipGroup>(R.id.chipStatus).setOnCheckedStateChangeListener { _, ids ->
            viewModel.setStatus(
                when (ids.firstOrNull()) {
                    R.id.chipDraft -> TripStatus.DRAFT
                    R.id.chipIssued -> TripStatus.ISSUED
                    R.id.chipClosed -> TripStatus.CLOSED
                    else -> JournalFilter.ALL
                }
            )
        }
        findViewById<ExtendedFloatingActionButton>(R.id.fabNew).setOnClickListener {
            startActivity(Intent(this, TripEditActivity::class.java))
        }

        viewModel.trips.observe(this) { list ->
            adapter.submitList(list)
            empty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_journal, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        R.id.action_directory -> {
            startActivity(Intent(this, DirectoryActivity::class.java)); true
        }
        R.id.action_logout -> {
            MaterialAlertDialogBuilder(this)
                .setMessage("Выйти из учётной записи?")
                .setPositiveButton("Выйти") { _, _ ->
                    Session.clear()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                }
                .setNegativeButton("Отмена", null)
                .show()
            true
        }
        else -> super.onOptionsItemSelected(item)
    }
}
