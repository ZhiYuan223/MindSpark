package com.example.mindspark.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindspark.R


private val RegHeaderTeal = Color(0xFF5FCBC4)
private val RegButtonBlue = Color(0xFF3FA9C0)
private val RegDarkTeal = Color(0xFF1B6F7A)

/* ------------------------------------------------------------------ */
/*  Validation functions                                                */
/* ------------------------------------------------------------------ */

/** Only accepts addresses like name@gmail.com */
fun isValidGmail(email: String): Boolean =
    Regex("^[A-Za-z0-9._%+-]+@gmail\\.com$").matches(email.trim())

/** Supabase requires at least 6 characters by default. */
fun isValidPassword(password: String): Boolean = password.length >= 6

/* ------------------------------------------------------------------ */
/*  Register screen                                                */
/* ------------------------------------------------------------------ */

@Composable
fun RegisterScreen(
    // Called only after all local checks pass.
    // Do the Supabase sign-up here (or in your ViewModel) and use isLoading / serverError below.
    onSignUp: (username: String, email: String, password: String) -> Unit = { _, _, _ -> },
    onLogin: () -> Unit = {},
    isLoading: Boolean = false,
    serverError: String? = null,
) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var agreed by remember { mutableStateOf(false) }

    // Errors only appear after the user presses SIGN UP, then update live while they fix it
    var submitted by remember { mutableStateOf(false) }
    val usernameError = if (submitted && username.isBlank()) "Username is required" else null
    val emailError = if (submitted && !isValidGmail(email)) "Wrong gmail format" else null
    val passwordError =
        if (submitted && !isValidPassword(password)) "Password must be at least 6 characters" else null
    val confirmError =
        if (submitted && password != confirmPassword) "Password does not match" else null
    val agreeError = if (submitted && !agreed) "Please accept the terms to continue" else null

    val linkStyle = SpanStyle(color = RegDarkTeal, textDecoration = TextDecoration.Underline)
    val agreeText = buildAnnotatedString {
        append("I agree to the ")
        withStyle(linkStyle) { append("Terms of Service") }
        append(" and ")
        withStyle(linkStyle) { append("Privacy Policy") }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(Color(0xFFC9F1F7), Color(0xFFE2F8EE))))
            .verticalScroll(rememberScrollState())
    ) {
        // ----- Header with the downward curve -----
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
                .background(RegHeaderTeal, BulgeBottomShape(bulgeFraction = 0.12f)),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier.padding(top = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.mindspark_logo),
                    contentDescription = "MindSpark logo",
                    modifier = Modifier.size(120.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "MINDSPARK",
                    color = Color.White,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        // ----- Form -----
        Column(modifier = Modifier.padding(horizontal = 32.dp)) {
            Spacer(Modifier.height(8.dp))

            RegisterTextField(
                value = username,
                onValueChange = { username = it },
                placeholder = "Username",
                leadingIcon = Icons.Outlined.AccountCircle,
                errorMessage = usernameError
            )
            Spacer(Modifier.height(12.dp))
            RegisterTextField(
                value = email,
                onValueChange = { email = it },
                placeholder = "Email Address",
                leadingIcon = Icons.Outlined.Email,
                keyboardType = KeyboardType.Email,
                errorMessage = emailError
            )
            Spacer(Modifier.height(12.dp))
            RegisterTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = "Password",
                leadingIcon = Icons.Filled.Lock,
                isPassword = true,
                errorMessage = passwordError
            )
            Spacer(Modifier.height(12.dp))
            RegisterTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                placeholder = "Confirm Password",
                leadingIcon = Icons.Filled.Lock,
                isPassword = true,
                errorMessage = confirmError
            )

            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = agreed,
                    onCheckedChange = { agreed = it },
                    colors = CheckboxDefaults.colors(checkedColor = RegButtonBlue)
                )
                Text(text = agreeText, fontSize = 12.sp, color = Color(0xFF444444))
            }
            if (agreeError != null) {
                Text(
                    text = agreeError,
                    color = Color(0xFFD32F2F),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }

            // Error coming back from the server (e.g. "User already registered")
            if (serverError != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = serverError,
                    color = Color(0xFFD32F2F),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(12.dp))
            RegisterPrimaryButton(
                text = "SIGN UP",
                isLoading = isLoading,
                onClick = {
                    submitted = true
                    val allValid = username.isNotBlank() &&
                            isValidGmail(email) &&
                            isValidPassword(password) &&
                            password == confirmPassword &&
                            agreed
                    if (allValid) {
                        onSignUp(username.trim(), email.trim(), password)
                    }
                }
            )

            Spacer(Modifier.height(16.dp))
            Text(
                text = "Already have an account?",
                color = RegDarkTeal,
                fontSize = 12.sp,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier
                    .align(Alignment.Start)
                    .clickable { onLogin() }
            )
            Spacer(Modifier.height(8.dp))
            RegisterOutlinedButton(text = "LOG IN", onClick = onLogin)

            Spacer(Modifier.height(24.dp))
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Reusable pieces                                                     */
/* ------------------------------------------------------------------ */

/** Rounded text field with leading icon, optional Show/Hide for passwords and an error line. */
@Composable
private fun RegisterTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    errorMessage: String? = null,
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Column {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, fontSize = 13.sp) },
            leadingIcon = {
                Icon(imageVector = leadingIcon, contentDescription = null, tint = Color(0xFF555555))
            },
            trailingIcon = if (isPassword) {
                {
                    Text(
                        text = if (passwordVisible) "Hide" else "Show",
                        fontSize = 11.sp,
                        color = Color(0xFF555555),
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .clickable { passwordVisible = !passwordVisible }
                    )
                }
            } else null,
            singleLine = true,
            isError = errorMessage != null,
            shape = RoundedCornerShape(28.dp),
            visualTransformation = if (isPassword && !passwordVisible)
                PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = RegButtonBlue,
                unfocusedBorderColor = Color(0xFFB0B0B0),
            )
        )
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = Color(0xFFD32F2F),
                fontSize = 11.sp,
                modifier = Modifier.padding(start = 16.dp, top = 2.dp)
            )
        }
    }
}

@Composable
private fun RegisterPrimaryButton(
    text: String,
    isLoading: Boolean = false,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = !isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(containerColor = RegButtonBlue)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = Color.White,
                strokeWidth = 2.dp
            )
        } else {
            Text(text, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        }
    }
}

@Composable
private fun RegisterOutlinedButton(text: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, RegButtonBlue)
    ) {
        Text(text, color = RegButtonBlue, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    }
}

/** Rectangle whose bottom edge curves downward in the middle (the header curve). */
private class BulgeBottomShape(private val bulgeFraction: Float = 0.12f) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val baseY = size.height * (1f - bulgeFraction)
        val controlY = size.height * (1f + bulgeFraction)
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, baseY)
            quadraticBezierTo(size.width / 2f, controlY, 0f, baseY)
            close()
        }
        return Outline.Generic(path)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun RegisterScreenPreview() {
    RegisterScreen()
}
