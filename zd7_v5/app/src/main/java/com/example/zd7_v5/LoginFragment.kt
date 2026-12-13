package com.example.zd7_v5

import android.content.Context
import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

class LoginFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = requireActivity().getSharedPreferences("autopark_prefs", Context.MODE_PRIVATE)
        if (prefs.getBoolean("logged_in", false)) {
            findNavController().navigate(R.id.action_login_to_home)
            return
        }

        val etEmail = view.findViewById<EditText>(R.id.etEmail)
        val etLogin = view.findViewById<EditText>(R.id.etLogin)
        val etPassword = view.findViewById<EditText>(R.id.etPassword)
        val rgRole = view.findViewById<RadioGroup>(R.id.rgRole)
        val btnLogin = view.findViewById<AppCompatButton>(R.id.btnLogin)

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val login = etLogin.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(requireContext(), "Введите корректную почту", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (login.length < 3) {
                Toast.makeText(requireContext(), "Логин должен быть от 3 символов", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (password.length < 6) {
                Toast.makeText(requireContext(), "Пароль должен быть от 6 символов", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val role = when (rgRole.checkedRadioButtonId) {
                R.id.rbDriver -> "Водитель"
                R.id.rbPassenger -> "Пассажир"
                else -> "Диспетчер"
            }

            // Сохранение в SharedPreferences
            prefs.edit()
                .putString("email", email)
                .putString("login", login)
                .putString("password", password)
                .putString("role", role)
                .putBoolean("logged_in", true)
                .apply()

            // Сохранение в базе данных Room
            AutoparkDatabase.getDatabase(requireContext()).dao().insertUser(
                User(email = email, login = login, password = password, role = role)
            )

            findNavController().navigate(R.id.action_login_to_home)
        }
    }
}
