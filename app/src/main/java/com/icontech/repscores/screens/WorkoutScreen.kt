package com.icontech.repscores.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.icontech.repscores.R
import kotlinx.coroutines.delay

@Composable
fun WorkoutScreen(onBack: () -> Unit, onWorkoutSaved: () -> Unit) {
    var exerciseName by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var reps by remember { mutableStateOf("") }
    var score by remember { mutableStateOf<Double?>(null) }
    var feedback by remember { mutableStateOf("") }

    // --- Timer States ---
    var timeSeconds by remember { mutableLongStateOf(0L) }
    var isStopwatchRunning by remember { mutableStateOf(false) }
    
    var restSeconds by remember { mutableIntStateOf(60) }
    var isRestTimerRunning by remember { mutableStateOf(false) }

    val db = Firebase.firestore
    val auth = Firebase.auth

    // Stopwatch Logic
    LaunchedEffect(isStopwatchRunning) {
        while (isStopwatchRunning) {
            delay(1000L)
            timeSeconds++
        }
    }

    // Rest Timer Logic
    LaunchedEffect(isRestTimerRunning) {
        while (isRestTimerRunning && restSeconds > 0) {
            delay(1000L)
            restSeconds--
        }
        if (restSeconds == 0) isRestTimerRunning = false
    }

    val formatTime = { totalSeconds: Long ->
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        "%02d:%02d".format(minutes, seconds)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "New Workout", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Image(
            painter = painterResource(id = R.drawable.repsocres),
            contentDescription = "Workout Image",
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Timer Dashboard
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Stopwatch Card
            Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Set Time", fontSize = 12.sp)
                    Text(formatTime(timeSeconds), fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Row {
                        TextButton(onClick = { isStopwatchRunning = !isStopwatchRunning }) {
                            Text(if (isStopwatchRunning) "Pause" else "Start")
                        }
                        TextButton(onClick = { isStopwatchRunning = false; timeSeconds = 0L }) {
                            Text("Reset", color = Color.Gray)
                        }
                    }
                }
            }

            // Rest Timer Card
            Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = if (isRestTimerRunning) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Rest Timer", fontSize = 12.sp)
                    Text("${restSeconds}s", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Row {
                        TextButton(onClick = { isRestTimerRunning = !isRestTimerRunning }) {
                            Text(if (isRestTimerRunning) "Stop" else "Start 60s")
                        }
                        TextButton(onClick = { isRestTimerRunning = false; restSeconds = 60 }) {
                            Text("Reset", color = Color.Gray)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(value = exerciseName, onValueChange = { exerciseName = it }, label = { Text("Exercise Name") }, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Weight (kg)") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = reps, onValueChange = { reps = it }, label = { Text("Reps") }, modifier = Modifier.weight(1f))
        }

        Button(
            onClick = {
                val w = weight.toDoubleOrNull() ?: 0.0
                val r = reps.toIntOrNull() ?: 0
                score = ((w * r) / 10.0).coerceAtMost(100.0)
                feedback = if (score!! < 40.0) "Increase weight next session." else "Good intensity!"
            },
            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
        ) {
            Text("Calculate RepScore")
        }

        AnimatedVisibility(visible = score != null) {
            score?.let { s ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "SCORE: ${"%.1f".format(s)}/100", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF03DAC6))
                        Text(text = feedback, modifier = Modifier.padding(vertical = 8.dp))
                        Button(onClick = {
                            val workout = hashMapOf(
                                "userId" to (auth.currentUser?.uid ?: ""),
                                "exercise" to exerciseName,
                                "weight" to (weight.toDoubleOrNull() ?: 0.0),
                                "reps" to (reps.toIntOrNull() ?: 0),
                                "durationSeconds" to timeSeconds,
                                "score" to s,
                                "timestamp" to com.google.firebase.Timestamp.now()
                            )
                            db.collection("workouts").add(workout).addOnSuccessListener { onWorkoutSaved() }
                        }) {
                            Text("Save Workout")
                        }
                    }
                }
            }
        }
    }
}
