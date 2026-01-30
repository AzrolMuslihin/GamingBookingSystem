package com.example.gamingbookingsystem

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.firebase.auth.FirebaseAuth

class DashboardActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        auth = FirebaseAuth.getInstance()

        // 1. Dapatkan nama user
        val user = auth.currentUser
        val tvUserEmail = findViewById<TextView>(R.id.tvUserEmail)
        if (user != null) {
            tvUserEmail.text = user.email
        }

        // 2. Linkkan CardView (Butang Menu)
        val btnBookPC = findViewById<CardView>(R.id.cvBookPc)
        val btnFood = findViewById<CardView>(R.id.cvFood)
        val btnHistory = findViewById<CardView>(R.id.cvHistory)
        val btnLogout = findViewById<CardView>(R.id.cvLogout)

        // 3. Butang BOOK PC -> Pergi ke BookingActivity
        btnBookPC.setOnClickListener {
            val intent = Intent(this, BookingActivity::class.java)
            startActivity(intent)
        }

        // 4. Butang LOGOUT -> Keluar dari Firebase & Balik Login
        btnLogout.setOnClickListener {
            auth.signOut()
            Toast.makeText(this, "Logged Out Successfully", Toast.LENGTH_SHORT).show()

            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        // --- INI BAHAGIAN YANG SAYA TUKAR (Food & History) ---

        // 5. Butang FOOD (Dah tukar jadi link)
        btnFood.setOnClickListener {
            val intent = Intent(this, FoodActivity::class.java)
            startActivity(intent)
        }

        // 6. Butang HISTORY (Dah tukar jadi link)
        btnHistory.setOnClickListener {
            val intent = Intent(this, HistoryActivity::class.java)
            startActivity(intent)
        }
    }
}