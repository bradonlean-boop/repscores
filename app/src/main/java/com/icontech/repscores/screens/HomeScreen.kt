package com.icontech.repscores.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.icontech.repscores.R

@Composable
fun HomeScreen(
    onStartWorkout: () -> Unit,
    onViewProgress: () -> Unit,
    onCalculateMacros: () -> Unit,
    onGenerateWorkoutPlan: () -> Unit,
    onLogout: () -> Unit
) {
    val user = FirebaseAuth.getInstance().currentUser

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.repsocres),
            contentDescription = "Workout Header",
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(16.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Welcome, ${user?.email?.split("@")?.get(0) ?: "Champ"}!",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        Button(
            onClick = onStartWorkout,
            modifier = Modifier.fillMaxWidth().height(60.dp).padding(bottom = 16.dp)
        ) {
            Text("START WORKOUT", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
            onClick = onViewProgress,
            modifier = Modifier.fillMaxWidth().height(60.dp).padding(bottom = 16.dp)
        ) {
            Text("VIEW PROGRESS", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
            onClick = onCalculateMacros,
            modifier = Modifier.fillMaxWidth().height(60.dp).padding(bottom = 16.dp)
        ) {
            Text("MACROS CALCULATOR", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
            onClick = onGenerateWorkoutPlan,
            modifier = Modifier.fillMaxWidth().height(60.dp).padding(bottom = 16.dp)
        ) {
            Text("GENERATE WORKOUT PLAN", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        TextButton(onClick = onLogout) {
            Text("Logout", color = MaterialTheme.colorScheme.error)
        }
    }
}
