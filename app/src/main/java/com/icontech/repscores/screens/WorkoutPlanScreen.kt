package com.icontech.repscores.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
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
import com.icontech.repscores.R
import java.util.Locale

@Composable
fun WorkoutPlanScreen(onBack: () -> Unit) {
    var goal by remember { mutableStateOf("muscle gain") }
    var level by remember { mutableStateOf("beginner") }
    var days by remember { mutableStateOf("3") }
    var location by remember { mutableStateOf("gym") }
    
    var generatedPlan by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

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
            Text(
                text = "Workout Plan Generator",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Image(
            painter = painterResource(id = R.drawable.repsocres),
            contentDescription = "Workout Plan Header",
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Goal Selection
        Text("What is your goal?", fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
        val goalOptions = listOf("muscle gain", "fat loss", "maintenance")
        goalOptions.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = (option == goal),
                        onClick = { goal = option }
                    )
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = (option == goal), onClick = { goal = option })
                Text(text = option.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }, modifier = Modifier.padding(start = 8.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Level Selection
        Text("Experience Level", fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
        val levelOptions = listOf("beginner", "intermediate", "advanced")
        levelOptions.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = (option == level),
                        onClick = { level = option }
                    )
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = (option == level), onClick = { level = option })
                Text(text = option.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }, modifier = Modifier.padding(start = 8.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Days Selection
        OutlinedTextField(
            value = days,
            onValueChange = { days = it },
            label = { Text("Days per week (1-7)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Location Selection
        Text("Workout Location", fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
        val locationOptions = listOf("gym", "home")
        locationOptions.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = (option == location),
                        onClick = { location = option }
                    )
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = (option == location), onClick = { location = option })
                Text(text = option.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }, modifier = Modifier.padding(start = 8.dp))
            }
        }

        Button(
            onClick = {
                isLoading = true
                // Simulating AI generation based on your prompt logic
                generatedPlan = generateMockPlan(goal, level, days, location)
                isLoading = false
            },
            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
        ) {
            if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            else Text("Generate My Plan")
        }

        generatedPlan?.let { plan ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Your Professional Plan", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(plan, fontSize = 14.sp)
                }
            }
        }
    }
}

fun generateMockPlan(goal: String, level: String, days: String, location: String): String {
    val d = days.toIntOrNull() ?: 3
    return """
        Professional Fitness Coach recommendation for $goal ($level level) at $location, $d days/week:
        
        Day 1: Full Body Focus
        - Squats: 3 Sets x 10-12 Reps
        - Push-Ups: 3 Sets x Max Reps
        - Dumbbell Rows: 3 Sets x 10 Reps
        
        Day 2: Rest or Light Cardio
        
        Day 3: Strength & Core
        - Lunges: 3 Sets x 12 Reps
        - Shoulder Press: 3 Sets x 10 Reps
        - Plank: 3 Sets x 45 Seconds
        
        (This is a sample structured plan based on your compound + isolation focus.)
    """.trimIndent()
}
