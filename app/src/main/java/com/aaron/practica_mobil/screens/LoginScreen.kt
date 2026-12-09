package com.aaron.practica_mobil.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.aaron.practica_mobil.R
import com.aaron.practica_mobil.data.remote.ApiErrorParser
import com.aaron.practica_mobil.data.remote.LoginRequest
import com.aaron.practica_mobil.data.remote.UsuarioDto
import com.aaron.practica_mobil.data.remote.RetrofitClient.apiService
import com.aaron.practica_mobil.ui.theme.Practica_MobilTheme
import kotlinx.coroutines.launch

@Composable
fun ImageButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    width: Dp = 140.dp,
    height: Dp = 48.dp,
    textColor: Color = Color(0xFF0B3C5D)
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .width(width)
            .height(height)
            .alpha(if (enabled) 1f else 0.45f)
            .semantics() {
                if (!enabled) disabled()
            }
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
    ) {
        Image(
            painter = painterResource(id = R.drawable.littlebutton),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
        Text(
            text = text,
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 14.dp)
        )
    }
}

@Composable
fun LoginScreen(
    navController: NavController,
    onLoginSuccess: (UsuarioDto) -> Unit = {}
) {

    var pass by remember { mutableStateOf("") }
    var mail by remember { mutableStateOf("") }
    var mailError by remember { mutableStateOf(false) }

    fun validEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    val passValida = pass.length >= 8
    val correoListo = mail.trim().isNotEmpty() && validEmail(mail.trim())
    val puedeContinuar = correoListo && passValida

    /* autenticacion login */
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.fondo2),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Inicie sesion",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(16.dp))

            TextField(
                value = mail,
                onValueChange = {
                    mail = it
                    val limpio = it.trim()
                    mailError = limpio.isNotEmpty() && !validEmail(limpio)
                },
                label = { Text("Correo") },
                isError = mailError,
                supportingText = {
                    if (mailError) {
                        Text("Ingresa un correo válido")
                    }
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedLabelColor = Color(0xFF75BEFF),
                    unfocusedLabelColor = Color.White.copy(alpha = 0.8f),
                    cursorColor = Color.White
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                )
            )

            TextField(
                value = pass,
                onValueChange = { pass = it },
                label = { Text("Contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                isError = pass.isNotEmpty() && !passValida,
                supportingText = {
                    if (pass.isNotEmpty() && !passValida) {
                        Text("Mínimo 8 caracteres", color = Color(0xFFFF6B6B))
                    }
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedLabelColor = Color(0xFF75BEFF),
                    unfocusedLabelColor = Color.White.copy(alpha = 0.8f),
                    cursorColor = Color.White
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                )
            )

            Spacer(modifier = Modifier.height(26.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ImageButton(
                    text = "Cancelar",
                    enabled = true,
                    width = 135.dp,
                    height = 48.dp,
                    onClick = { navController.navigate("welcome") }
                )

                ImageButton(
                    text = if (isLoading) "Entrando..." else "Ingresar",
                    enabled = puedeContinuar && !isLoading,
                    width = 135.dp,
                    height = 48.dp,
                    onClick = {
                        scope.launch {
                            isLoading = true
                            errorMessage = null
                            try {
                                val response = apiService.login(
                                    LoginRequest(
                                        correo = mail.trim(),
                                        contrasena = pass
                                    )
                                )
                                onLoginSuccess(response.usuario)
                                navController.navigate("main") {
                                    popUpTo("login") {inclusive = true}
                                }
                            } catch (e: Exception) {
                                errorMessage = ApiErrorParser.parseError(e, "No se pudo iniciar sesión")
                            } finally {
                                isLoading = false
                            }
                        }

                    }
                )
            }

            errorMessage?.let { msg ->
                Text(
                    text = msg,
                    color = Color(0xFFC62828),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(166.dp))

            Text(
                text = "No tienes cuenta?, cree una nueva",
                color= Color.Black

            )

            Spacer(modifier = Modifier.height(16.dp))

            ImageButton(
                text = "Crear cuenta",
                enabled = true,
                width = 170.dp,
                height = 50.dp,
                onClick = { navController.navigate("signup") }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginPreview() {
    Practica_MobilTheme {
        val navController = rememberNavController()
        LoginScreen(navController)
    }
}