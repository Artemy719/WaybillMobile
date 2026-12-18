package ru.bemz.waybill.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import ru.bemz.waybill.R
import ru.bemz.waybill.Session
import ru.bemz.waybill.WaybillApp
import ru.bemz.waybill.data.WaybillRepository
import ru.bemz.waybill.ui.login.LoginActivity

/** Родитель экранов, которые открываются только после входа диспетчера. */
abstract class BaseActivity : AppCompatActivity() {

    protected val repository: WaybillRepository
        get() = (application as WaybillApp).repository

    /** true, если экран закрыт из-за отсутствия входа и дальнейшая настройка не нужна. */
    protected var redirected = false
        private set

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!Session.isLoggedIn) {
            redirected = true
            startActivity(
                Intent(this, LoginActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
            finish()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    protected fun showMessage(text: String) {
        Snackbar.make(findViewById<View>(R.id.root), text, Snackbar.LENGTH_LONG).show()
    }
}
