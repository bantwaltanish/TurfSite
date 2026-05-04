package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.utils.LocationData

class LocationActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_location)

        val stateText = findViewById<TextView>(R.id.stateText)
        val districtText = findViewById<TextView>(R.id.districtText)
        val stateContainer = findViewById<View>(R.id.stateDropdownContainer)
        val districtContainer = findViewById<View>(R.id.districtDropdownContainer)
        val continueButton = findViewById<Button>(R.id.continueButton)

        // Using simple dialogs or a custom picker for state/district selection
        // since the original UI used FrameLayouts with TextViews as "dropdowns"
        
        stateContainer.setOnClickListener {
            showStatePicker(stateText, districtText)
        }

        districtContainer.setOnClickListener {
            showDistrictPicker(stateText.text.toString(), districtText)
        }

        continueButton.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.putExtra("STATE", stateText.text.toString())
            intent.putExtra("DISTRICT", districtText.text.toString())
            startActivity(intent)
        }
    }

    private fun showStatePicker(stateText: TextView, districtText: TextView) {
        val states = LocationData.statesAndDistricts.keys.toTypedArray()
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Select State")
            .setItems(states) { _, which ->
                stateText.text = states[which]
                // Reset district when state changes
                districtText.text = "Select District"
            }
            .show()
    }

    private fun showDistrictPicker(state: String, districtText: TextView) {
        val districts = LocationData.statesAndDistricts[state]?.toTypedArray()
        if (districts == null) {
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setMessage("Please select a state first")
                .setPositiveButton("OK", null)
                .show()
            return
        }
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Select District")
            .setItems(districts) { _, which ->
                districtText.text = districts[which]
            }
            .show()
    }
}
