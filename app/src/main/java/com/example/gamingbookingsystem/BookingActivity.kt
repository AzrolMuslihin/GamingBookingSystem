package com.example.gamingbookingsystem

import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import java.util.*

class BookingActivity : AppCompatActivity() {

    private lateinit var database: DatabaseReference
    private lateinit var auth: FirebaseAuth

    // Variable untuk simpan pilihan user
    private var selectedDevice: String = ""
    private var selectedDuration: String = ""
    private var selectedPrice: String = "RM 0.00"
    private var selectedDate: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().reference

        val btnBack = findViewById<Button>(R.id.btnBack)
        val spinnerDevice = findViewById<Spinner>(R.id.spinnerDevice)
        val rgDuration = findViewById<RadioGroup>(R.id.rgDuration)
        val etDate = findViewById<EditText>(R.id.etDate)
        val tvTotal = findViewById<TextView>(R.id.tvTotal)
        val btnConfirm = findViewById<Button>(R.id.btnConfirm)

        // --- 1. SETUP SPINNER (CARA PAKSA TULISAN HITAM) ---
        val devices = arrayOf("High-End PC 01", "High-End PC 02", "PS5 Console", "Racing Simulator")

        // Kita guna custom adapter untuk paksa warna tulisan
        val adapter = object : ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, devices) {

            // Ini untuk tulisan yang nampak SEBELUM tekan (dalam kotak)
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent)
                val text = view.findViewById<TextView>(android.R.id.text1)
                text.setTextColor(Color.BLACK) // Paksa jadi Hitam
                text.textSize = 16f // Besar sikit
                text.setPadding(20, 20, 20, 20) // Bagi ruang sikit
                return view
            }

            // Ini untuk list yang KELUAR bila tekan (dropdown)
            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getDropDownView(position, convertView, parent)
                val text = view.findViewById<TextView>(android.R.id.text1)
                text.setTextColor(Color.BLACK) // Paksa jadi Hitam
                text.setBackgroundColor(Color.WHITE) // Background putih
                text.textSize = 16f
                text.setPadding(30, 30, 30, 30) // Ruang besar sikit untuk senang tekan
                return view
            }
        }
        // Set style dropdown supaya tak nampak pelik
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerDevice.adapter = adapter

        spinnerDevice.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                selectedDevice = devices[position]
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        // --- 2. SETUP DATE PICKER ---
        etDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePicker = DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                selectedDate = "$selectedDay/${selectedMonth + 1}/$selectedYear"
                etDate.setText(selectedDate)
            }, year, month, day)
            datePicker.show()
        }

        // --- 3. SETUP RADIO BUTTON (HARGA) ---
        rgDuration.setOnCheckedChangeListener { group, checkedId ->
            val radioButton = findViewById<RadioButton>(checkedId)
            val text = radioButton.text.toString()

            // Logic Harga
            if (text.contains("RM5")) {
                selectedPrice = "RM 5.00"
                selectedDuration = "1 Hour"
            } else if (text.contains("RM9")) {
                selectedPrice = "RM 9.00"
                selectedDuration = "2 Hours"
            } else if (text.contains("RM12")) {
                selectedPrice = "RM 12.00"
                selectedDuration = "3 Hours"
            } else if (text.contains("RM20")) {
                selectedPrice = "RM 20.00"
                selectedDuration = "5 Hours"
            } else if (text.contains("RM30")) {
                selectedPrice = "RM 30.00"
                selectedDuration = "8 Hours"
            }

            tvTotal.text = "Total: $selectedPrice"
            tvTotal.setTextColor(Color.GREEN)
        }

        // --- 4. BUTTON CONFIRM ---
        btnConfirm.setOnClickListener {
            if (selectedDate.isEmpty() || selectedDuration.isEmpty()) {
                Toast.makeText(this, "Please complete all details!", Toast.LENGTH_SHORT).show()
            } else {
                saveBookingToFirebase()
            }
        }

        // Button Back
        btnBack.setOnClickListener { finish() }
    }

    private fun saveBookingToFirebase() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            val bookingId = database.child("Bookings").push().key

            val bookingData = mapOf(
                "id" to bookingId,
                "email" to currentUser.email,
                "device" to selectedDevice,
                "duration" to selectedDuration,
                "date" to selectedDate,
                "price" to selectedPrice,
                "status" to "Unpaid"
            )

            if (bookingId != null) {
                database.child("Bookings").child(bookingId).setValue(bookingData)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Booking Successful! ✅", Toast.LENGTH_SHORT).show()
                        finish() // Tutup page lepas book
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Booking Failed ❌", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }
}