package com.rutilantech.iot

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {

    private lateinit var phText: TextView
    private lateinit var turbidityText: TextView
    private lateinit var tdsText: TextView

    companion object {
        private const val TAG = "RTDB_TEST"

        private const val DATABASE_URL =
            "https://rowithphone-default-rtdb.asia-southeast1.firebasedatabase.app/"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        phText = findViewById(R.id.ph)
        turbidityText = findViewById(R.id.turbidity)
        tdsText = findViewById(R.id.tds)

        // App စတင်အလုပ်လုပ်နေကြောင်း သိနိုင်ရန်
        phText.text = "pH : Connecting..."
        turbidityText.text = "Turbidity : Connecting..."
        tdsText.text = "TDS : Connecting..."

        readFirebase()
    }

    private fun readFirebase() {

        // သင့် Asia Southeast Database URL ကို အတိအကျပေးထားသည်
        val database = FirebaseDatabase.getInstance(DATABASE_URL)

        // Firebase root path "/"
        val reference = database.reference

        Log.d(TAG, "Connecting to $DATABASE_URL")

        reference.addValueEventListener(
            object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {

                    Log.d(TAG, "Snapshot exists: ${snapshot.exists()}")
                    Log.d(TAG, "Snapshot value: ${snapshot.value}")

                    if (!snapshot.exists()) {
                        phText.text = "Firebase database is empty"
                        turbidityText.text = "Turbidity : -- NTU"
                        tdsText.text = "TDS : -- ppm"
                        return
                    }

                    // Firebase key တွေက case-sensitive ဖြစ်သည်
                    val phValue = readNumber(snapshot, "pH")
                    val turbidityValue =
                        readNumber(snapshot, "turbidity")
                    val tdsValue = readNumber(snapshot, "tds")

                    phText.text =
                        "pH : ${phValue ?: "Key not found"}"

                    turbidityText.text =
                        "Turbidity : ${turbidityValue ?: "Key not found"} NTU"

                    tdsText.text =
                        "TDS : ${tdsValue ?: "Key not found"} ppm"

                    Log.d(
                        TAG,
                        "pH=$phValue, turbidity=$turbidityValue, tds=$tdsValue"
                    )
                }

                override fun onCancelled(error: DatabaseError) {

                    val message =
                        "Firebase Error: ${error.message}"

                    Log.e(TAG, message, error.toException())

                    phText.text = message
                    turbidityText.text = "Database read failed"
                    tdsText.text = "Check Firebase Rules"

                    Toast.makeText(
                        this@MainActivity,
                        message,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        )
    }

    private fun readNumber(
        snapshot: DataSnapshot,
        key: String
    ): Double? {

        val value = snapshot.child(key).value

        Log.d(TAG, "$key raw value = $value")

        return when (value) {
            is Number -> value.toDouble()
            is String -> value.toDoubleOrNull()
            else -> null
        }
    }
}