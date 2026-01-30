package com.example.gamingbookingsystem

import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class FoodActivity : AppCompatActivity() {

    // Variable Checkbox
    private lateinit var cbBurger: CheckBox
    private lateinit var cbFries: CheckBox
    private lateinit var cbNasiLemak: CheckBox
    private lateinit var cbNugget: CheckBox
    private lateinit var cbCoke: CheckBox
    private lateinit var cbTehO: CheckBox
    private lateinit var cbMineral: CheckBox

    // Variable UI Lain
    private lateinit var tvTotal: TextView
    private lateinit var btnOrder: Button
    private lateinit var btnBack: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_food)

        // 1. Linkkan UI dengan ID dari XML
        btnBack = findViewById(R.id.btnBack)
        cbBurger = findViewById(R.id.cbBurger)
        cbFries = findViewById(R.id.cbFries)
        cbNasiLemak = findViewById(R.id.cbNasiLemak)
        cbNugget = findViewById(R.id.cbNugget)
        cbCoke = findViewById(R.id.cbCoke)
        cbTehO = findViewById(R.id.cbTehO)
        cbMineral = findViewById(R.id.cbMineral)
        tvTotal = findViewById(R.id.tvFoodTotal)
        btnOrder = findViewById(R.id.btnOrderFood)

        // 2. Button Back Logic
        btnBack.setOnClickListener {
            finish()
        }

        // 3. Bila tick kotak, kita update harga live (Optional)
        // Kalau malas, biar user tekan Confirm baru kira pun boleh.
        // Tapi kat sini kita buat simple: Tekan Confirm baru dia kira & hantar.

        btnOrder.setOnClickListener {
            placeOrder()
        }
    }

    private fun placeOrder() {
        var totalAmount = 0.0
        val orderItems = ArrayList<String>()

        // Check Burger (RM 10)
        if (cbBurger.isChecked) {
            totalAmount += 10.0
            orderItems.add("Beef Burger")
        }
        // Check Fries (RM 6)
        if (cbFries.isChecked) {
            totalAmount += 6.0
            orderItems.add("Cheezy Fries")
        }
        // Check Nasi Lemak (RM 5)
        if (cbNasiLemak.isChecked) {
            totalAmount += 5.0
            orderItems.add("Nasi Lemak")
        }
        // Check Nugget (RM 8)
        if (cbNugget.isChecked) {
            totalAmount += 8.0
            orderItems.add("Nuggets")
        }
        // Check Coke (RM 3)
        if (cbCoke.isChecked) {
            totalAmount += 3.0
            orderItems.add("Coke")
        }
        // Check Teh O (RM 2.50)
        if (cbTehO.isChecked) {
            totalAmount += 2.5
            orderItems.add("Teh O Ais")
        }
        // Check Mineral (RM 1)
        if (cbMineral.isChecked) {
            totalAmount += 1.0
            orderItems.add("Mineral Water")
        }

        // --- VALIDATION: Kalau tak order apa-apa ---
        if (orderItems.isEmpty()) {
            Toast.makeText(this, "Please select at least one item!", Toast.LENGTH_SHORT).show()
            return
        }

        // --- UPDATE TEXT HARGA ---
        tvTotal.text = "Total: RM $totalAmount"

        // --- SAVE TO FIREBASE ---
        val auth = FirebaseAuth.getInstance()
        val database = FirebaseDatabase.getInstance().getReference("FoodOrders")

        val orderId = database.push().key
        val userEmail = auth.currentUser?.email ?: "Anonymous"
        val itemsString = orderItems.joinToString(", ") // Gabung jadi satu ayat: "Burger, Coke"

        // Kita guna Map je, tak payah buat Class baru
        val orderData = mapOf(
            "email" to userEmail,
            "items" to itemsString,
            "totalPrice" to "RM $totalAmount",
            "status" to "Preparing"
        )

        if (orderId != null) {
            database.child(orderId).setValue(orderData)
                .addOnSuccessListener {
                    Toast.makeText(this, "✅ Order Success! Kitchen notified.", Toast.LENGTH_LONG).show()
                    finish() // Tutup page
                }
                .addOnFailureListener {
                    Toast.makeText(this, "❌ Order Failed. Try again.", Toast.LENGTH_SHORT).show()
                }
        }
    }
}