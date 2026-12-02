package com.example.test_2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.test_2.ui.theme.Test2Theme
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

class PaymentActivity : ComponentActivity() {
    @OptIn(ExperimentalTime::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("config", MODE_PRIVATE)
        val fee = prefs.getInt("fee", 600)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val db = DBHelper(context.applicationContext)

            val id = intent.getIntExtra("id", -1)
            val parking = db.readOne(id)
            val now = Clock.System.now()
            // so the lsp is happy
            if (parking != null)
                MaterialTheme {
                    val from = Instant.fromEpochMilliseconds(parking.arrivalTime)
                    val milliseconds = (now - from).inWholeMilliseconds
                    val hours = (milliseconds  + 60 * 60 * 1000 - 1)/ (60 * 60 * 1000)
                    val price = hours * fee
                    Column(Modifier.safeDrawingPadding().padding(20.dp)) {
                        Text(parking.plate)
                        Text("from $from")
                        Text("to $now")
                        Text("fee $fee")
                        Text("total time (hours) $hours")
                        Text("price: $price")
                        TextButton({
                            db.update(id, parking.plate, parking.arrivalTime, now.toEpochMilliseconds(), price.toInt())
                            finish()
                        }) { Text("pay") }
                    }
                }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Test2Theme {
        Greeting("Android")
    }
}