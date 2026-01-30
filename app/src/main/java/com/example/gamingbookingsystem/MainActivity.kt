package com.example.gamingbookingsystem

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase

class MainActivity : AppCompatActivity() { // Tukar jadi AppCompatActivity supaya boleh baca XML

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main) // Ini arahan untuk guna XML tadi

        // --- 1. SETUP FIREBASE ---
        val database = FirebaseDatabase.getInstance()
        val myRef = database.getReference("Bookings")

        // --- 2. KENALKAN ID DARI XML ---
        val etName = findViewById<EditText>(R.id.etName)
        val etPhone = findViewById<EditText>(R.id.etPhone)
        val etDate = findViewById<EditText>(R.id.etDate)
        val btnBook = findViewById<Button>(R.id.btnBook)
        val btnHistory = findViewById<Button>(R.id.btnHistory)
        val btnFood = findViewById<Button>(R.id.btnFood)

        // --- 3. CODING TOMBOL BOOKING ---
        btnBook.setOnClickListener {
            val name = etName.text.toString()
            val phone = etPhone.text.toString()
            val date = etDate.text.toString()

            if (name.isEmpty() || phone.isEmpty() || date.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            } else {
                // Simpan masuk Firebase
                val bookingId = myRef.push().key
                val bookingData = mapOf(
                    "name" to name,
                    "phone" to phone,
                    "date" to date
                )

                if (bookingId != null) {
                    myRef.child(bookingId).setValue(bookingData)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Booking Success!", Toast.LENGTH_SHORT).show()
                            // Kosongkan kotak lepas success
                            etName.text.clear()
                            etPhone.text.clear()
                            etDate.text.clear()
                        }
                        .addOnFailureListener {
                            Toast.makeText(this, "Booking Failed", Toast.LENGTH_SHORT).show()
                        }
                }
            }
        }

        // --- 4. CODING TOMBOL HISTORY ---
        btnHistory.setOnClickListener {
            val intent = Intent(this, HistoryActivity::class.java)
            startActivity(intent)
        }

        // --- 5. CODING TOMBOL FOOD ---
        btnFood.setOnClickListener {
            val intent = Intent(this, FoodActivity::class.java)
            startActivity(intent)
        }
    }
}