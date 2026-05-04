package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView

// 1. Data Model
data class Turf(val name: String, val area: String, val type: String, val imageResId: Int)

class HomeActivity : AppCompatActivity() {

    private lateinit var turfAdapter: SimpleTurfAdapter
    private lateinit var allTurfs: List<Turf>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // 2. Dummy Data List
        allTurfs = listOf(
            Turf("Green Arena", "Wakad", "5-a-side Football Turf", R.drawable.turf_arena_1),
            Turf("Victory Grounds", "Hinjewadi", "7-a-side Cricket Turf", R.drawable.turf_arena_2),
            Turf("Elite Sports Hub", "Baner", "Multi-sport Turf", R.drawable.turf_arena_1),
            Turf("GoalZone Turf", "Aundh", "Indoor Football Turf", R.drawable.turf_arena_2),
            Turf("Blue Sky Arena", "Wakad", "Floodlit Turf", R.drawable.turf_arena_1),
            Turf("Power Play", "Hinjewadi", "Synthetic Grass Turf", R.drawable.turf_arena_2),
            Turf("Urban Kick", "Baner", "5-a-side Football Turf", R.drawable.turf_arena_1),
            Turf("Champion Turf", "Aundh", "Cricket & Football", R.drawable.turf_arena_2)
        )

        // Setup RecyclerView
        val recyclerView = findViewById<RecyclerView>(R.id.turfRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        
        turfAdapter = SimpleTurfAdapter(allTurfs) { turf ->
            val intent = Intent(this, TimeSlotActivity::class.java)
            intent.putExtra("TURF_NAME", turf.name)
            intent.putExtra("TURF_LOCATION", "${turf.area}, Pune")
            intent.putExtra("TURF_IMAGE", turf.imageResId)
            startActivity(intent)
        }
        recyclerView.adapter = turfAdapter

        // Setup Spinner with custom layout for white text (ISSUE 1 FIX)
        val areaSpinner = findViewById<Spinner>(R.id.areaSpinner)
        val areas = arrayOf("All Areas", "Wakad", "Hinjewadi", "Baner", "Aundh")
        
        // Use R.layout.spinner_item for both selected view and dropdown views
        val spinnerAdapter = ArrayAdapter(this, R.layout.spinner_item, areas)
        spinnerAdapter.setDropDownViewResource(R.layout.spinner_item)
        areaSpinner.adapter = spinnerAdapter

        // Spinner Behavior
        areaSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedArea = areas[position]
                filterTurfs(selectedArea)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun filterTurfs(area: String) {
        val filteredList = if (area == "All Areas") {
            allTurfs
        } else {
            allTurfs.filter { it.area == area }
        }
        turfAdapter.updateList(filteredList)
    }
}

class SimpleTurfAdapter(
    private var turfs: List<Turf>,
    private val onClick: (Turf) -> Unit
) : RecyclerView.Adapter<SimpleTurfAdapter.TurfViewHolder>() {

    class TurfViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.turfImage)
        val name: TextView = view.findViewById(R.id.turfName)
        val type: TextView = view.findViewById(R.id.turfInfo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TurfViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_turf_card, parent, false)
        return TurfViewHolder(view)
    }

    override fun onBindViewHolder(holder: TurfViewHolder, position: Int) {
        val turf = turfs[position]
        holder.name.text = turf.name
        holder.type.text = turf.type
        holder.image.setImageResource(turf.imageResId)
        holder.itemView.setOnClickListener { onClick(turf) }
    }

    override fun getItemCount() = turfs.size

    fun updateList(newList: List<Turf>) {
        turfs = newList
        notifyDataSetChanged()
    }
}
