package com.icontech.repscores.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.Timestamp
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.icontech.repscores.R
import java.text.SimpleDateFormat
import java.util.*

data class Workout(
    val id: String = "",
    val exercise: String = "",
    val weight: Double = 0.0,
    val reps: Int = 0,
    val score: Double = 0.0,
    val timestamp: Timestamp? = null
)

@Composable
fun ProgressScreen(onBack: () -> Unit) {
    var workouts by remember { mutableStateOf(listOf<Workout>()) }
    var isLoading by remember { mutableStateOf(true) }
    
    val db = Firebase.firestore
    val auth = Firebase.auth

    LaunchedEffect(Unit) {
        val userId = auth.currentUser?.uid ?: ""
        if (userId.isNotEmpty()) {
            db.collection("workouts")
                .whereEqualTo("userId", userId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, e ->
                    isLoading = false
                    if (e != null || snapshot == null) return@addSnapshotListener
                    
                    workouts = snapshot.documents.map { doc ->
                        Workout(
                            id = doc.id,
                            exercise = doc.getString("exercise") ?: "Unknown",
                            weight = doc.getDouble("weight") ?: 0.0,
                            reps = doc.getLong("reps")?.toInt() ?: 0,
                            score = doc.getDouble("score") ?: 0.0,
                            timestamp = doc.getTimestamp("timestamp")
                        )
                    }
                }
        } else {
            isLoading = false
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "My Progress",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Image(
            painter = painterResource(id = R.drawable.repsocres),
            contentDescription = "Progress Header",
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (workouts.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No workouts recorded yet.\nStart training to see your progress!",
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(workouts) { workout ->
                    WorkoutCard(workout)
                }
            }
        }
    }
}

@Composable
fun WorkoutCard(workout: Workout) {
    val dateStr = workout.timestamp?.toDate()?.let {
        SimpleDateFormat("MMM dd, yyyy - HH:mm", Locale.getDefault()).format(it)
    } ?: "N/A"

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = workout.exercise, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(text = "${workout.weight}kg x ${workout.reps} reps", color = Color.Gray)
                Text(text = dateStr, fontSize = 12.sp, color = Color.Gray)
            }
            Text(
                text = "%.1f".format(workout.score),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF03DAC6)
            )
        }
    }
}
