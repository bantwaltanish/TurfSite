package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.data.BookingManager
import com.example.myapplication.data.SimpleBooking
import com.google.android.material.bottomnavigation.BottomNavigationView

class BookingHistoryActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking_history)

        val recyclerView = findViewById<RecyclerView>(R.id.bookingsRecyclerView)
        val noBookingsText = findViewById<TextView>(R.id.noBookingsText)

        if (BookingManager.bookings.isEmpty()) {
            noBookingsText.visibility = View.VISIBLE
        } else {
            noBookingsText.visibility = View.GONE
            recyclerView.layoutManager = LinearLayoutManager(this)
            recyclerView.adapter = BookingAdapter(BookingManager.bookings)
        }

        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)
        bottomNav.selectedItemId = R.id.nav_bookings
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    val intent = Intent(this, LocationActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                    startActivity(intent)
                    finish()
                    true
                }
                R.id.nav_bookings -> true
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }
    }
}

class BookingAdapter(private val bookings: List<SimpleBooking>) :
    RecyclerView.Adapter<BookingAdapter.BookingVH>() {

    class BookingVH(v: View) : RecyclerView.ViewHolder(v) {
        val name: TextView = v.findViewById(R.id.bookingTurfName)
        val date: TextView = v.findViewById(R.id.bookingDate)
        val time: TextView = v.findViewById(R.id.bookingTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingVH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_booking, parent, false)
        return BookingVH(v)
    }

    override fun onBindViewHolder(holder: BookingVH, position: Int) {
        val booking = bookings[position]
        holder.name.text = booking.turfName
        holder.date.text = "Date: ${booking.date}"
        holder.time.text = "Time: ${booking.timeSlot}"
    }

    override fun getItemCount() = bookings.size
}
