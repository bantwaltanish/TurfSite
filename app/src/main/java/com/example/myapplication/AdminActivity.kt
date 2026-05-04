package com.example.myapplication

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.data.TurfEntity
import com.example.myapplication.utils.LocationData
import kotlinx.coroutines.launch
import android.view.View
import android.widget.AdapterView

class AdminActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        val turfNameInput = findViewById<EditText>(R.id.turfNameInput)
        val turfInfoInput = findViewById<EditText>(R.id.turfInfoInput)
        val stateSpinner = findViewById<Spinner>(R.id.stateSpinner)
        val districtSpinner = findViewById<Spinner>(R.id.districtSpinner)
        val addButton = findViewById<Button>(R.id.addTurfButton)

        val states = LocationData.statesAndDistricts.keys.toList()
        val stateAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, states)
        stateAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        stateSpinner.adapter = stateAdapter

        stateSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedState = states[position]
                val districts = LocationData.statesAndDistricts[selectedState] ?: emptyList()
                val districtAdapter = ArrayAdapter(this@AdminActivity, android.R.layout.simple_spinner_item, districts)
                districtAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                districtSpinner.adapter = districtAdapter
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        val db = AppDatabase.getDatabase(this)

        addButton.setOnClickListener {
            val name = turfNameInput.text.toString().trim()
            val info = turfInfoInput.text.toString().trim()
            val state = stateSpinner.selectedItem?.toString() ?: ""
            val district = districtSpinner.selectedItem?.toString() ?: ""

            if (name.isEmpty() || info.isEmpty() || state.isEmpty() || district.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val turf = TurfEntity(
                    name = name,
                    info = info,
                    imageResId = R.drawable.turf_arena_1, // Default image
                    state = state,
                    district = district
                )
                db.turfDao().insertTurf(turf)
                Toast.makeText(this@AdminActivity, "Turf added successfully", Toast.LENGTH_SHORT).show()
                turfNameInput.text.clear()
                turfInfoInput.text.clear()
            }
        }
    }
}
