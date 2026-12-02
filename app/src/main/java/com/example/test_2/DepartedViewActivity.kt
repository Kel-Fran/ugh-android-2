package com.example.test_2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.test_2.ui.theme.Test2Theme
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

class DepartedViewActivity : ComponentActivity() {
    @OptIn(ExperimentalTime::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                val context = LocalContext.current
                val db = DBHelper(context.applicationContext)

                var parkings by remember { mutableStateOf(db.readDeparted()) }

                LazyColumn(Modifier.safeDrawingPadding().padding(20.dp)) {
                    items(parkings, {it.id}) {
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.fillMaxWidth()) {
                                Text(it.plate)
                                Text("from ${Instant.fromEpochMilliseconds(it.arrivalTime.toLong())}")
                                Text("to ${Instant.fromEpochMilliseconds(it.departureTime?.toLong() ?: 0)}")
                                Text("fee ${it.fee}")
                                TextButton({
                                    db.delete(it.id)
                                    parkings = db.readDeparted()
                                }) { Text("delete") }
                            }
                        }
                    }
                }
            }
        }
    }
}