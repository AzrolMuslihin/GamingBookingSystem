package com.example.gamingbookingsystem // Pastikan nama package ni sama dengan projek awak

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class RegisterActivity : AppCompatActivity() {

    // Declare variable
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        // 1. Initialize Firebase Auth
        auth = FirebaseAuth.getInstance()

        // 2. Link dengan XML
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val tvLoginLink = findViewById<TextView>(R.id.tvLoginLink)

        // 3. Bila tekan butang REGISTER
        btnRegister.setOnClickListener {
            val email = etEmail.text.toString()
            val password = etPassword.text.toString()

            // Check kalau kosong
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Check password pendek sangat (Firebase nak min 6 huruf)
            if (password.length < 6) {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 4. Hantar ke Firebase
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        // Berjaya Register
                        Toast.makeText(this, "Registration Success!", Toast.LENGTH_SHORT).show()

                        // Pindah ke Dashboard (Kita akan buat activity ni nanti)
                        val intent = Intent(this, DashboardActivity::class.java)
                        startActivity(intent)
                        finish() // Tutup page register supaya user tak boleh back
                    } else {
                        // Gagal Register
                        Toast.makeText(this, "Registration Failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                    }
                }
        }

        // 5. Link ke Login Page
        tvLoginLink.setOnClickListener {
            // Kita akan buat LoginActivity sekejap lagi
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}