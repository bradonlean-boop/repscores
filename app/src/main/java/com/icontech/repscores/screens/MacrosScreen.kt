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
fun MacrosScreen(onBack: () -> Unit) {
    var weight by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Male") }
    var activityLevel by remember { mutableStateOf("moderate") }
    var goal by remember { mutableStateOf("maintenance") }
    
    var results by remember { mutableStateOf<MacroResults?>(null) }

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
                text = "Macros Calculator",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Image(
            painter = painterResource(id = R.drawable.repsocres),
            contentDescription = "Macros Header",
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = weight,
            onValueChange = { weight = it },
            label = { Text("Weight (kg)") },
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = height,
            onValueChange = { height = it },
            label = { Text("Height (cm)") },
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = age,
            onValueChange = { age = it },
            label = { Text("Age") },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        Text("Gender", fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
        Row(Modifier.fillMaxWidth()) {
            listOf("Male", "Female").forEach { text ->
                Row(
                    modifier = Modifier
                        .selectable(
                            selected = (text == gender),
                            onClick = { gender = text }
                        )
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = (text == gender), onClick = { gender = text })
                    Text(text = text, modifier = Modifier.padding(start = 8.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Activity Level", fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
        val activityOptions = listOf("low", "moderate", "active")
        activityOptions.forEach { level ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = (level == activityLevel),
                        onClick = { activityLevel = level }
                    )
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = (level == activityLevel), onClick = { activityLevel = level })
                Text(
                    text = level.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() },
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Goal", fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
        val goalOptions = listOf("fat loss", "maintenance", "muscle gain")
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
                Text(
                    text = option.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() },
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }

        Button(
            onClick = {
                val w = weight.toDoubleOrNull() ?: return@Button
                val h = height.toDoubleOrNull() ?: return@Button
                val a = age.toIntOrNull() ?: return@Button
                
                results = calculateAll(w, h, a, gender, activityLevel, goal)
            },
            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
        ) {
            Text("Calculate Macros")
        }

        results?.let { res ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Daily Targets", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Calories: ${res.calories} kcal", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        MacroInfo("Protein", "${res.protein}g", Color(0xFFBB86FC))
                        MacroInfo("Carbs", "${res.carbs}g", Color(0xFF03DAC6))
                        MacroInfo("Fats", "${res.fats}g", Color(0xFFFFB74D))
                    }
                }
            }
        }
    }
}

@Composable
fun MacroInfo(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 14.sp, color = Color.Gray)
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

data class MacroResults(val calories: Int, val protein: Int, val carbs: Int, val fats: Int)

fun calculateAll(w: Double, h: Double, a: Int, gender: String, activity: String, goal: String): MacroResults {
    // BMR (Mifflin-St Jeor)
    val bmr = if (gender.lowercase() == "male") {
        10 * w + 6.25 * h - 5 * a + 5
    } else {
        10 * w + 6.25 * h - 5 * a - 161
    }

    // TDEE Activity Multipliers
    val multiplier = when (activity) {
        "low" -> 1.2
        "active" -> 1.725
        else -> 1.55 // moderate
    }
    val tdee = bmr * multiplier

    // Goal adjustment
    val targetCalories = when (goal) {
        "fat loss" -> tdee - 500
        "muscle gain" -> tdee + 300
        else -> tdee
    }.toInt()

    // Macro Ratios
    val (pRatio, cRatio, fRatio) = when (goal) {
        "muscle gain" -> Triple(0.30, 0.50, 0.20)
        "fat loss" -> Triple(0.40, 0.30, 0.30)
        else -> Triple(0.30, 0.40, 0.30) // maintenance
    }

    return MacroResults(
        calories = targetCalories,
        protein = Math.round(targetCalories * pRatio / 4).toInt(),
        carbs = Math.round(targetCalories * cRatio / 4).toInt(),
        fats = Math.round(targetCalories * fRatio / 9).toInt()
    )
}
