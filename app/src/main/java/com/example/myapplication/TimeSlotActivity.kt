package com.example.myapplication

import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.LayoutInflater
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.data.BookingManager
import com.example.myapplication.data.SimpleBooking
import java.text.SimpleDateFormat
import java.util.*

// Slot Data Model
data class Slot(val time: String, val isBooked: Boolean)

class TimeSlotActivity : AppCompatActivity() {

    private lateinit var selectedDateText: TextView
    private val calendar = Calendar.getInstance()
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private var turfName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_timeslot)

        // 1. Receive data from Intent with default values to prevent null crashes
        turfName = intent.getStringExtra("TURF_NAME") ?: "Ocean Arena"
        val location = intent.getStringExtra("TURF_LOCATION") ?: "Location not available"
        val imageResId = intent.getIntExtra("TURF_IMAGE", R.drawable.turf_arena_1)

        findViewById<TextView>(R.id.detailTurfName).text = turfName
        findViewById<TextView>(R.id.detailTurfLocation).text = location
        findViewById<ImageView>(R.id.detailTurfImage).setImageResource(imageResId)

        // Date Selection
        selectedDateText = findViewById(R.id.selectedDateText)
        val dateSelector = findViewById<View>(R.id.dateSelector)
        
        updateDateText() // Set default today's date

        dateSelector.setOnClickListener {
            showDatePicker()
        }

        // Dummy slots list
        val slots = listOf(
            Slot("6:00 AM", false), Slot("7:00 AM", false), Slot("8:00 AM", true),
            Slot("9:00 AM", false), Slot("10:00 AM", false), Slot("11:00 AM", true),
            Slot("12:00 PM", false), Slot("1:00 PM", false), Slot("2:00 PM", false),
            Slot("3:00 PM", true), Slot("4:00 PM", true), Slot("5:00 PM", false),
            Slot("6:00 PM", false), Slot("7:00 PM", false), Slot("8:00 PM", true),
            Slot("9:00 PM", false)
        )

        val recyclerView = findViewById<RecyclerView>(R.id.slotsRecyclerView)
        recyclerView.layoutManager = GridLayoutManager(this, 3)
        val adapter = SlotAdapter(slots)
        recyclerView.adapter = adapter
        recyclerView.isNestedScrollingEnabled = false

        // Updated Booking Flow
        findViewById<Button>(R.id.bookNowButton).setOnClickListener {
            val selectedSlot = adapter.getSelectedSlot()
            val selectedDate = selectedDateText.text.toString()

            if (selectedSlot == null) {
                Toast.makeText(this, "Select a slot first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Show confirmation dialog with proper text
            showBookingConfirmation(selectedSlot.time, selectedDate)
        }
    }

    private fun updateDateText() {
        selectedDateText.text = dateFormat.format(calendar.time)
    }

    private fun showDatePicker() {
        val datePickerDialog = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                updateDateText()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.datePicker.minDate = System.currentTimeMillis() - 1000
        datePickerDialog.show()
    }

    private fun showBookingConfirmation(timeSlot: String, date: String) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Confirm the booking")
        builder.setMessage("Do you want to book $turfName at $timeSlot on $date?")
        builder.setPositiveButton("YES") { _, _ ->
            // Save booking to memory
            val newBooking = SimpleBooking(turfName, date, timeSlot)
            BookingManager.bookings.add(newBooking)
            
            Toast.makeText(this, "Booking Confirmed Successfully", Toast.LENGTH_LONG).show()
            
            // Navigate to History screen
            val intent = Intent(this, BookingHistoryActivity::class.java)
            startActivity(intent)
            finish()
        }
        builder.setNegativeButton("NO") { dialog, _ ->
            dialog.dismiss()
        }
        
        val dialog = builder.create()
        dialog.show()
    }
}

class SlotAdapter(private val slots: List<Slot>) : RecyclerView.Adapter<SlotAdapter.SlotVH>() {
    private var selectedPosition = -1

    class SlotVH(v: View) : RecyclerView.ViewHolder(v) {
        val card: androidx.cardview.widget.CardView = v.findViewById(R.id.slotCard)
        val text: TextView = v.findViewById(R.id.slotTimeText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SlotVH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_slot, parent, false)
        return SlotVH(v)
    }

    override fun onBindViewHolder(holder: SlotVH, position: Int) {
        val slot = slots[position]
        holder.text.text = slot.time

        if (slot.isBooked) {
            holder.card.setCardBackgroundColor(Color.parseColor("#333333"))
            holder.text.setTextColor(Color.GRAY)
            holder.itemView.isEnabled = false
        } else {
            if (selectedPosition == position) {
                holder.card.setCardBackgroundColor(Color.parseColor("#00BF63"))
                holder.text.setTextColor(Color.WHITE)
            } else {
                holder.card.setCardBackgroundColor(Color.parseColor("#1E1E1E"))
                holder.text.setTextColor(Color.WHITE)
            }
            holder.itemView.isEnabled = true
        }

        holder.itemView.setOnClickListener {
            val prev = selectedPosition
            selectedPosition = holder.bindingAdapterPosition
            if (prev != -1) notifyItemChanged(prev)
            notifyItemChanged(selectedPosition)
        }
    }

    override fun getItemCount() = slots.size
    fun getSelectedSlot() = if (selectedPosition != -1) slots[selectedPosition] else null
}
