package com.example.myapplication

import android.os.Bundle
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.data.Booking
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class TimeSlot(val time: String, val isAvailable: Boolean)

class DetailActivity : AppCompatActivity() {

    private val slots = listOf(
        TimeSlot("6:00 AM", true), TimeSlot("7:00 AM", true), TimeSlot("8:00 AM", false),
        TimeSlot("9:00 AM", true), TimeSlot("10:00 AM", true), TimeSlot("11:00 AM", false),
        TimeSlot("12:00 PM", true), TimeSlot("1:00 PM", true), TimeSlot("2:00 PM", true),
        TimeSlot("3:00 PM", false), TimeSlot("4:00 PM", false), TimeSlot("5:00 PM", true),
        TimeSlot("6:00 PM", true), TimeSlot("7:00 PM", false), TimeSlot("8:00 PM", false),
        TimeSlot("9:00 PM", true)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        val turfId = intent.getIntExtra("TURF_ID", -1)
        val turfName = intent.getStringExtra("TURF_NAME") ?: "Turf Details"
        val userPhone = getSharedPreferences("AUTH", MODE_PRIVATE).getString("USER_PHONE", "") ?: ""

        findViewById<TextView>(R.id.detailTurfName).text = turfName

        findViewById<ImageView>(R.id.backButton).setOnClickListener {
            finish()
        }

        val openText = findViewById<TextView>(R.id.detailTurfOpen)
        openText.text = Html.fromHtml("<font color='#00BF63'>Open:</font> 6:00 AM - 10:00 PM", Html.FROM_HTML_MODE_LEGACY)

        val recyclerView = findViewById<RecyclerView>(R.id.slotsRecyclerView)
        recyclerView.layoutManager = GridLayoutManager(this, 3)
        val adapter = TimeSlotAdapter(slots) { selectedSlot ->
            // Update logic here if needed
        }
        recyclerView.adapter = adapter

        val db = AppDatabase.getDatabase(this)

        findViewById<Button>(R.id.bookNowButton).setOnClickListener {
            val selected = adapter.getSelectedSlot()
            if (selected != null) {
                if (userPhone.isEmpty()) {
                    Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                lifecycleScope.launch {
                    val booking = Booking(
                        userId = userPhone,
                        turfId = turfId,
                        timeSlot = selected.time,
                        date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                    )
                    db.bookingDao().insertBooking(booking)
                    Toast.makeText(this@DetailActivity, "Booked slot at ${selected.time}!", Toast.LENGTH_SHORT).show()
                    finish()
                }
            } else {
                Toast.makeText(this, "Please select a time slot.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

class TimeSlotAdapter(
    private val slots: List<TimeSlot>,
    private val onSlotSelected: (TimeSlot) -> Unit
) : RecyclerView.Adapter<TimeSlotAdapter.SlotViewHolder>() {

    private var selectedPosition = -1

    class SlotViewHolder(val textView: TextView) : RecyclerView.ViewHolder(textView)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SlotViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_time_slot, parent, false) as TextView
        return SlotViewHolder(view)
    }

    override fun onBindViewHolder(holder: SlotViewHolder, position: Int) {
        val slot = slots[position]
        holder.textView.text = slot.time
        
        holder.textView.isEnabled = slot.isAvailable
        holder.textView.isSelected = position == selectedPosition

        if (!slot.isAvailable) {
            holder.textView.setTextColor(ContextCompat.getColor(holder.textView.context, R.color.text_booked))
        } else {
            holder.textView.setTextColor(ContextCompat.getColor(holder.textView.context, android.R.color.white))
        }

        holder.textView.setOnClickListener {
            if (slot.isAvailable) {
                val previous = selectedPosition
                selectedPosition = holder.bindingAdapterPosition
                if (previous != -1) notifyItemChanged(previous)
                notifyItemChanged(selectedPosition)
                onSlotSelected(slot)
            }
        }
    }

    override fun getItemCount() = slots.size
    
    fun getSelectedSlot(): TimeSlot? {
        return if (selectedPosition != -1) slots[selectedPosition] else null
    }
}
