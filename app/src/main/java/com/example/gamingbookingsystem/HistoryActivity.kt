package com.example.gamingbookingsystem

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.util.*

class HistoryActivity : AppCompatActivity() {

    private lateinit var container: LinearLayout
    private lateinit var tvStatus: TextView
    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        container = findViewById(R.id.llHistoryContainer)
        tvStatus = findViewById(R.id.tvStatus)
        val btnBack = findViewById<Button>(R.id.btnBack)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().reference

        btnBack.setOnClickListener { finish() }

        loadHistoryData()
    }

    private fun loadHistoryData() {
        val currentUserEmail = auth.currentUser?.email

        if (currentUserEmail == null) {
            tvStatus.text = "Please login first."
            return
        }

        tvStatus.text = "Fetching data..."

        // --- 1. BACA DATA BOOKING (PC/PS5) ---
        database.child("Bookings").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                container.removeAllViews() // Clear screen

                if (snapshot.exists()) tvStatus.visibility = View.GONE

                for (data in snapshot.children) {
                    val booking = data.getValue(Booking::class.java)
                    val key = data.key

                    if (booking != null && booking.email == currentUserEmail && key != null) {
                        createHistoryCard(
                            id = key,
                            type = "Bookings",
                            title = "🎮 ${booking.device}",
                            details = "Date: ${booking.date}\nDuration: ${booking.duration}\nPrice: ${booking.price}",
                            status = booking.status ?: "Unpaid",
                            bookingData = booking,
                            foodData = null
                        )
                    }
                }
                loadFoodData(currentUserEmail)
            }

            override fun onCancelled(error: DatabaseError) {
                tvStatus.text = "Error: ${error.message}"
            }
        })
    }

    private fun loadFoodData(userEmail: String) {
        database.child("FoodOrders").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                for (data in snapshot.children) {
                    val email = data.child("email").getValue(String::class.java)
                    val key = data.key

                    if (email == userEmail && key != null) {
                        val items = data.child("items").getValue(String::class.java) ?: "-"
                        val price = data.child("totalPrice").getValue(String::class.java) ?: "-"
                        val status = data.child("status").getValue(String::class.java) ?: "Unpaid"

                        val foodMap = mapOf("items" to items, "price" to price)

                        createHistoryCard(
                            id = key,
                            type = "FoodOrders",
                            title = "🍔 FOOD ORDER",
                            details = "Items: $items\nPrice: $price",
                            status = status,
                            bookingData = null,
                            foodData = foodMap
                        )
                    }
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    // --- FUNCTION CREATE CARD ---
    private fun createHistoryCard(
        id: String,
        type: String,
        title: String,
        details: String,
        status: String,
        bookingData: Booking?,
        foodData: Map<String, String>?
    ) {
        // 1. Setup Kotak Utama
        val cardLayout = LinearLayout(this)
        cardLayout.orientation = LinearLayout.VERTICAL
        cardLayout.setPadding(40, 40, 40, 40)

        if (status == "PAID") {
            cardLayout.setBackgroundColor(Color.parseColor("#1B5E20")) // Hijau Gelap
        } else {
            cardLayout.setBackgroundColor(Color.parseColor("#1E1E1E")) // Kelabu Gelap
        }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, 0, 0, 30)
        cardLayout.layoutParams = params

        // 2. Text Content
        val tvTitle = TextView(this)
        tvTitle.text = "$title  [$status]"
        tvTitle.textSize = 18f
        tvTitle.setTextColor(Color.parseColor("#00E676"))
        tvTitle.setTypeface(null, android.graphics.Typeface.BOLD)

        val tvDetails = TextView(this)
        tvDetails.text = details
        tvDetails.textSize = 14f
        tvDetails.setTextColor(Color.WHITE)
        tvDetails.setPadding(0, 10, 0, 20)

        // 3. Layout Button
        val buttonLayout = LinearLayout(this)
        buttonLayout.orientation = LinearLayout.HORIZONTAL
        buttonLayout.gravity = Gravity.END

        // Button PAY
        if (status != "PAID") {
            val btnPay = Button(this)
            btnPay.text = "PAY"
            btnPay.textSize = 12f
            btnPay.setBackgroundColor(Color.parseColor("#FFD700"))
            btnPay.setTextColor(Color.BLACK)
            btnPay.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, 100).apply { setMargins(0,0,10,0) }
            btnPay.setOnClickListener { showPaymentDialog(id, type) }
            buttonLayout.addView(btnPay)
        }

        // Button EDIT
        val btnEdit = Button(this)
        btnEdit.text = "EDIT"
        btnEdit.textSize = 12f
        btnEdit.setBackgroundColor(Color.parseColor("#2979FF"))
        btnEdit.setTextColor(Color.WHITE)
        btnEdit.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, 100).apply { setMargins(0,0,10,0) }

        btnEdit.setOnClickListener {
            if (type == "Bookings" && bookingData != null) {
                showBookingEditDialog(id, bookingData)
            } else if (type == "FoodOrders" && foodData != null) {
                showFoodEditDialog(id, foodData)
            }
        }

        // Button DELETE
        val btnDelete = Button(this)
        btnDelete.text = "X"
        btnDelete.textSize = 12f
        btnDelete.setBackgroundColor(Color.parseColor("#D50000"))
        btnDelete.setTextColor(Color.WHITE)
        btnDelete.layoutParams = LinearLayout.LayoutParams(100, 100)
        btnDelete.setOnClickListener { showDeleteDialog(id, type) }

        buttonLayout.addView(btnEdit)
        buttonLayout.addView(btnDelete)

        cardLayout.addView(tvTitle)
        cardLayout.addView(tvDetails)
        cardLayout.addView(buttonLayout)

        container.addView(cardLayout)
    }

    // --- LOGIC 1: PAYMENT ---
    private fun showPaymentDialog(id: String, type: String) {
        AlertDialog.Builder(this)
            .setTitle("Confirm Payment")
            .setMessage("Pay now using e-Wallet / Online Banking?")
            .setPositiveButton("PAY NOW") { _, _ ->
                database.child(type).child(id).child("status").setValue("PAID")
                Toast.makeText(this, "Payment Successful! ✅", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // --- LOGIC 2: DELETE ---
    private fun showDeleteDialog(id: String, type: String) {
        AlertDialog.Builder(this)
            .setTitle("Cancel Order")
            .setMessage("Are you sure you want to delete this?")
            .setPositiveButton("YES, DELETE") { _, _ ->
                database.child(type).child(id).removeValue()
                Toast.makeText(this, "Deleted 🗑️", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("No", null)
            .show()
    }

    // --- LOGIC 3: ADVANCED EDIT BOOKING (PC) [FIXED DARK MODE] ---
    private fun showBookingEditDialog(id: String, currentData: Booking) {
        val dialogLayout = LinearLayout(this)
        dialogLayout.orientation = LinearLayout.VERTICAL
        dialogLayout.setPadding(50, 40, 50, 10)

        // 1. Pilih Device (Spinner)
        val lblDevice = TextView(this).apply { text = "Select Device:"; setTextColor(Color.BLACK) }
        val spinnerDevice = Spinner(this)
        val devices = arrayOf("High-End PC 01", "High-End PC 02", "PS5 Console", "Racing Simulator")

        // Custom Adapter untuk paksa tulisan HITAM
        val adapter = object : ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, devices) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent)
                val text = view.findViewById<TextView>(android.R.id.text1)
                text.setTextColor(Color.BLACK)
                return view
            }
            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getDropDownView(position, convertView, parent)
                val text = view.findViewById<TextView>(android.R.id.text1)
                text.setTextColor(Color.BLACK)
                text.setBackgroundColor(Color.WHITE)
                return view
            }
        }
        spinnerDevice.adapter = adapter

        val deviceIndex = devices.indexOf(currentData.device)
        if (deviceIndex >= 0) spinnerDevice.setSelection(deviceIndex)

        // 2. Pilih Tarikh
        val lblDate = TextView(this).apply { text = "\nSelect Date:"; setTextColor(Color.BLACK) }
        val etDate = EditText(this)
        etDate.setText(currentData.date)
        etDate.setTextColor(Color.BLACK) // Fix Dark Mode
        etDate.setHintTextColor(Color.GRAY)
        etDate.isFocusable = false
        etDate.setOnClickListener {
            val c = Calendar.getInstance()
            DatePickerDialog(this, { _, y, m, d ->
                etDate.setText("$d/${m + 1}/$y")
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
        }

        // 3. Pilih Masa & Harga (RadioGroup)
        val lblDuration = TextView(this).apply { text = "\nSelect Duration:"; setTextColor(Color.BLACK) }
        val rgDuration = RadioGroup(this)
        val options = mapOf(
            "1 Hour" to 5,
            "2 Hours" to 9,
            "3 Hours" to 12,
            "5 Hours" to 20,
            "8 Hours" to 30
        )

        var selectedPrice = 0
        var selectedDuration = ""

        options.forEach { (durationText, price) ->
            val rb = RadioButton(this)
            rb.text = "$durationText (RM$price)"
            rb.setTextColor(Color.BLACK) // Fix Dark Mode
            rb.id = View.generateViewId()
            rgDuration.addView(rb)

            if (currentData.duration?.startsWith(durationText) == true) {
                rb.isChecked = true
                selectedPrice = price
                selectedDuration = rb.text.toString()
            }
        }

        // 4. TextView Harga (Preview)
        val tvNewPrice = TextView(this).apply {
            text = "Total Price: ${currentData.price}"
            textSize = 16f
            setTextColor(Color.RED)
            gravity = Gravity.END
            setPadding(0, 20, 0, 0)
        }

        rgDuration.setOnCheckedChangeListener { group, checkedId ->
            val rb = group.findViewById<RadioButton>(checkedId)
            val text = rb.text.toString()
            options.forEach { (key, value) ->
                if (text.contains(key)) {
                    selectedPrice = value
                    selectedDuration = text
                    tvNewPrice.text = "Total Price: RM $selectedPrice.00"
                }
            }
        }

        dialogLayout.addView(lblDevice)
        dialogLayout.addView(spinnerDevice)
        dialogLayout.addView(lblDate)
        dialogLayout.addView(etDate)
        dialogLayout.addView(lblDuration)
        dialogLayout.addView(rgDuration)
        dialogLayout.addView(tvNewPrice)

        AlertDialog.Builder(this)
            .setTitle("Edit Booking")
            .setView(dialogLayout)
            .setPositiveButton("UPDATE") { _, _ ->
                val newDevice = spinnerDevice.selectedItem.toString()
                val newDate = etDate.text.toString()
                val newPriceStr = "RM $selectedPrice.00"

                val finalDuration = if (rgDuration.checkedRadioButtonId == -1) currentData.duration else selectedDuration
                val finalPrice = if (rgDuration.checkedRadioButtonId == -1) currentData.price else newPriceStr

                val updateMap = mapOf(
                    "device" to newDevice,
                    "date" to newDate,
                    "duration" to finalDuration,
                    "price" to finalPrice
                )

                database.child("Bookings").child(id).updateChildren(updateMap)
                    .addOnSuccessListener { Toast.makeText(this, "Booking Updated! 📝", Toast.LENGTH_SHORT).show() }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // --- LOGIC 4: EDIT FOOD (Simple) [FIXED DARK MODE] ---
    private fun showFoodEditDialog(id: String, data: Map<String, String>) {
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 40, 50, 10)

        // Saya tambah setTextColor(Color.BLACK) kat sini jugak supaya Food pun nampak jelas
        val etItems = EditText(this).apply {
            hint = "Items (e.g. Burger, Coke)"
            setText(data["items"])
            setTextColor(Color.BLACK)
            setHintTextColor(Color.GRAY)
        }
        val etPrice = EditText(this).apply {
            hint = "Price (e.g. RM 15.00)"
            setText(data["price"])
            inputType = InputType.TYPE_CLASS_TEXT
            setTextColor(Color.BLACK)
            setHintTextColor(Color.GRAY)
        }

        layout.addView(TextView(this).apply { text = "Edit Items:"; setTextColor(Color.BLACK) })
        layout.addView(etItems)
        layout.addView(TextView(this).apply { text = "\nEdit Price:"; setTextColor(Color.BLACK) })
        layout.addView(etPrice)

        AlertDialog.Builder(this)
            .setTitle("Edit Food Order")
            .setView(layout)
            .setPositiveButton("UPDATE") { _, _ ->
                val updateMap = mapOf(
                    "items" to etItems.text.toString(),
                    "totalPrice" to etPrice.text.toString()
                )
                database.child("FoodOrders").child(id).updateChildren(updateMap)
                    .addOnSuccessListener { Toast.makeText(this, "Order Updated! 🍔", Toast.LENGTH_SHORT).show() }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}