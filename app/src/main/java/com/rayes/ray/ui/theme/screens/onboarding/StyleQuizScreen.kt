package com.rayes.ray.ui.theme.screens.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.rayes.ray.data.OnboardingViewModel
import com.rayes.ray.models.UserPreferences
import com.rayes.ray.navigation.Routes_Home
import com.rayes.ray.ui.theme.*

@Composable
fun StyleQuizScreen(
    navController: NavHostController,
    viewModel: OnboardingViewModel = viewModel()
) {
    var step by remember { mutableStateOf(1) }
    val totalSteps = 4
    var preferences by remember { mutableStateOf(UserPreferences()) }

    Scaffold(
        containerColor = LuxeBackground,
        topBar = {
            LinearProgressIndicator(
                progress = { step.toFloat() / totalSteps },
                modifier = Modifier.fillMaxWidth().height(4.dp),
                color = LuxeAccent,
                trackColor = LuxeDivider
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(32.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            when (step) {
                1 -> StyleQuestion(
                    selected = preferences.style,
                    onSelect = { preferences = preferences.copy(style = it) }
                )
                2 -> BudgetQuestion(
                    selected = preferences.budget,
                    onSelect = { preferences = preferences.copy(budget = it) }
                )
                3 -> OccasionQuestion(
                    selected = preferences.occasion,
                    onSelect = { preferences = preferences.copy(occasion = it) }
                )
                4 -> SizeQuestion(
                    preferences = preferences,
                    onUpdate = { preferences = it }
                )
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(32.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (step > 1) {
                    TextButton(onClick = { step-- }) {
                        Text("BACK", style = Typography.labelSmall, color = LuxeSecondaryText)
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                LuxeGoldButton(
                    onClick = {
                        if (step < totalSteps) {
                            step++
                        } else {
                            viewModel.savePreferences(preferences) {
                                navController.navigate(Routes_Home) {
                                    popUpTo(0)
                                }
                            }
                        }
                    },
                    modifier = Modifier.width(150.dp).height(48.dp),
                    text = if (step == totalSteps) "FINISH" else "NEXT",
                    shape = RoundedCornerShape(14.dp)
                )
            }
        }
    }
}

@Composable
fun StyleQuestion(selected: String, onSelect: (String) -> Unit) {
    QuizHeader(title = "DEFINE YOUR STYLE", subtitle = "Choose the aesthetic that speaks to you most.")
    
    val styles = listOf(
        "MINIMAL" to "Clean lines and timeless simplicity.",
        "BOLD" to "Statement pieces that demand attention.",
        "LUXURY" to "High-end craftsmanship and rich details.",
        "CASUAL" to "Effortless elegance for every day."
    )

    styles.forEach { (title, desc) ->
        QuizOption(
            title = title,
            description = desc,
            isSelected = selected == title.lowercase(),
            onClick = { onSelect(title.lowercase()) }
        )
    }
}

@Composable
fun BudgetQuestion(selected: String, onSelect: (String) -> Unit) {
    QuizHeader(title = "YOUR BUDGET RANGE", subtitle = "This helps us curate items within your comfort zone.")
    
    val budgets = listOf(
        "ESSENTIAL" to "Quality pieces for smart investments.",
        "PREMIUM" to "Elevated luxury and superior materials.",
        "EXCLUSIVE" to "Rare finds and couture-level luxury."
    )

    budgets.forEach { (title, desc) ->
        QuizOption(
            title = title,
            description = desc,
            isSelected = selected == title.lowercase(),
            onClick = { onSelect(title.lowercase()) }
        )
    }
}

@Composable
fun OccasionQuestion(selected: String, onSelect: (String) -> Unit) {
    QuizHeader(title = "PRIMARY OCCASION", subtitle = "What are you usually dressing for?")
    
    val occasions = listOf(
        "DAILY LUXURY" to "Everyday elegance.",
        "GALA & EVENTS" to "Black tie and special celebrations.",
        "WEDDING" to "Bridal and guest perfection.",
        "PROFESSIONAL" to "Power dressing for the modern woman."
    )

    occasions.forEach { (title, desc) ->
        QuizOption(
            title = title,
            description = desc,
            isSelected = selected == title.lowercase(),
            onClick = { onSelect(title.lowercase()) }
        )
    }
}

@Composable
fun SizeQuestion(preferences: UserPreferences, onUpdate: (UserPreferences) -> Unit) {
    QuizHeader(title = "YOUR SIZES", subtitle = "Optional, but helps with better fit recommendations.")
    
    SizeField("RING SIZE (US)", preferences.sizeRing) { onUpdate(preferences.copy(sizeRing = it)) }
    SizeField("CLOTHES SIZE", preferences.sizeClothes) { onUpdate(preferences.copy(sizeClothes = it)) }
    SizeField("NECKLACE LENGTH", preferences.sizeNecklace) { onUpdate(preferences.copy(sizeNecklace = it)) }
}

@Composable
fun QuizHeader(title: String, subtitle: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = title,
            style = Typography.displayLarge,
            fontSize = 24.sp,
            color = LuxeText,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = subtitle,
            style = Typography.bodyMedium,
            color = LuxeSecondaryText,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(48.dp))
    }
}

@Composable
fun QuizOption(title: String, description: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(0.dp),
        border = BorderStroke(1.dp, if (isSelected) LuxeAccent else LuxeDivider),
        color = if (isSelected) LuxeAccent.copy(alpha = 0.05f) else Color.Transparent
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = title,
                style = Typography.labelMedium,
                color = if (isSelected) LuxeAccent else LuxeText,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = Typography.bodySmall,
                color = LuxeSecondaryText
            )
        }
    }
}

@Composable
fun SizeField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = Typography.labelSmall) },
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        shape = RoundedCornerShape(0.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = LuxeAccent,
            unfocusedBorderColor = LuxeDivider
        )
    )
}
