package com.example.test_2

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalTime::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("config", MODE_PRIVATE)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                val context = LocalContext.current
                val db = DBHelper(context.applicationContext)

                var licensePlate by remember { mutableStateOf("") }
                var parkings by remember { mutableStateOf(db.readParked()) }

                var fee by remember { mutableStateOf(prefs.getInt("fee", 600).toString()) }

                Column(
                    modifier = Modifier
                        .safeDrawingPadding()
                        .padding(20.dp)
                ) {
                    OutlinedTextField(
                        value = fee,
                        onValueChange = { fee = it },
                        label = { Text("fee") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions.Default.merge(KeyboardOptions(keyboardType = KeyboardType.Number)),
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextButton({
                        with (prefs.edit()) {
                            putInt("fee", fee.toIntOrNull() ?: 600)
                            apply()
                        }
                    }) { Text("set fee") }
                    OutlinedTextField(
                        value = licensePlate,
                        onValueChange = { licensePlate = it },
                        label = { Text("license plate") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextButton(
                        onClick = {
                            try {
                                db.create(
                                    licensePlate,
                                    Clock.System.now().toEpochMilliseconds(),
                                    null,
                                    null
                                )
                                parkings = db.readParked()
                            } catch (e: Exception) {
                                // TODO(vd): don't assume we fail because of the unique constraint not being satisfied
                                Toast.makeText(
                                    context,
                                    "failed to add car: duplicate license plate number",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }, enabled = licensePlate.isNotBlank(), modifier = Modifier.fillMaxWidth()
                    ) { Text("add car") }
                    Row(Modifier.fillMaxWidth()) {
                        Text("currently parking: ${parkings.size}")
                        TextButton({
                            startActivity(
                                Intent(
                                    this@MainActivity,
                                    DepartedViewActivity::class.java
                                )
                            )
                        }) { Text("history") }
                    }
                    LazyColumn() {
                        items(parkings, { it.id }) {
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Column {
                                        Text(it.plate)
                                        Text(it.arrivalTime.toString())
                                    }
                                    TextButton({
                                        startActivity(
                                            Intent(
                                                this@MainActivity,
                                                PaymentActivity::class.java
                                            ).apply {
                                                putExtra("id", it.id)
                                            }
                                        ).also { parkings = db.readParked() }
                                        parkings = db.readParked()
                                    }) { Text("depart") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}