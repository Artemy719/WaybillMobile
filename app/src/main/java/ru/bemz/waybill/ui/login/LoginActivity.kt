package ru.bemz.waybill.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout
import ru.bemz.waybill.R
import ru.bemz.waybill.WaybillApp
import ru.bemz.waybill.ui.VmFactory
import ru.bemz.waybill.ui.journal.JournalActivity

class LoginActivity : AppCompatActivity() {

    private val viewModel: LoginViewModel by viewModels {
        VmFactory { LoginViewModel((application as WaybillApp).repository) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val tilLogin = findViewById<TextInputLayout>(R.id.tilLogin)
        val tilPassword = findViewById<TextInputLayout>(R.id.tilPassword)
        val etLogin = findViewById<EditText>(R.id.etLogin)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val progress = findViewById<ProgressBar>(R.id.progress)

        etLogin.doAfterTextChanged { tilLogin.error = null }
        etPassword.doAfterTextChanged { tilPassword.error = null }

        val submit = { viewModel.login(etLogin.text.toString(), etPassword.text.toString()) }
        btnLogin.setOnClickListener { submit() }
        etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) { submit(); true } else false
        }

        viewModel.state.observe(this) { state ->
            val loading = state == LoginState.Loading
            progress.visibility = if (loading) View.VISIBLE else View.GONE
            btnLogin.isEnabled = !loading
            when (state) {
                is LoginState.FieldError -> {
                    tilLogin.error = state.loginError
                    tilPassword.error = state.passwordError
                }
                is LoginState.Failed -> {
                    etPassword.setText("")
                    Snackbar.make(findViewById<View>(R.id.root), state.message, Snackbar.LENGTH_LONG).show()
                }
                else -> Unit
            }
        }
        viewModel.success.observe(this) { event ->
            event.take()?.let {
                startActivity(Intent(this, JournalActivity::class.java))
                finish()
            }
        }
    }
}
