package com.example.semester5

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.semester5.ui.components.AppTextField
import com.example.semester5.ui.components.HoverButton

@Composable
fun LoginScreen(
    onLogin: (userId: Int, nickname: String) -> Unit
) {
    var nickname by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    val cs = MaterialTheme.colorScheme
    val gradient = Brush.verticalGradient(
        colors = listOf(cs.background, cs.background.copy(alpha = 0.9f))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp)
                .wrapContentHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Titlu elegant
            Text(
                text = "MoodTracker",
                style = MaterialTheme.typography.displayLarge,
                color = cs.primary
            )

            Text(
                text = "Create or Login",
                style = MaterialTheme.typography.headlineMedium,
                color = cs.primary.copy(alpha = .85f)
            )

            Spacer(Modifier.height(24.dp))

            // Nickname
            AppTextField(
                value = nickname,
                onValueChange = { nickname = it; error = null },
                placeholder = "Nickname",
                isError = error != null && nickname.isBlank(),
                supportingText = if (error != null && nickname.isBlank()) "Nickname required" else null
            )

            // Password
            AppTextField(
                value = password,
                onValueChange = { password = it; error = null },
                placeholder = "Password",
                isPassword = true,
                isError = error != null && password.isBlank(),
                supportingText = if (error != null && password.isBlank()) "Password required" else null
            )

            if (error != null && nickname.isNotBlank() && password.isNotBlank()) {
                Text(
                    error!!,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            HoverButton(
                onClick = {
                    if (nickname.isBlank() || password.isBlank()) {
                        error = "Please enter nickname and password."
                        return@HoverButton
                    }
                    val userId = (nickname.lowercase().hashCode() and 0x7fffffff) % 1_000_000
                    onLogin(userId, nickname.trim())
                },
                text = "Login",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            )

            Spacer(Modifier.height(20.dp))

            Text(
                text = "The magic of the Universe is\nalways beckoning us to light\nup our divine spark.",
                color = cs.primary.copy(alpha = .9f),
                style = TextStyle(fontStyle = FontStyle.Italic, fontSize = 18.sp),
                lineHeight = 24.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
