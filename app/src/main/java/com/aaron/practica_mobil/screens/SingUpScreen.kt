package com.aaron.practica_mobil.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.aaron.practica_mobil.data.remote.ApiErrorParser
import com.aaron.practica_mobil.data.remote.RegisterRequest
import com.aaron.practica_mobil.data.remote.UsuarioDto
import com.aaron.practica_mobil.data.remote.RetrofitClient.apiService
import com.aaron.practica_mobil.ui.theme.Practica_MobilTheme
import kotlinx.coroutines.launch

@Composable
fun SignUpScreen(
    navController: NavController,
    onSignUpSuccess: (UsuarioDto) -> Unit = {}
){
    var nombre by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var passconf by remember { mutableStateOf("") }
    var tel by remember { mutableStateOf("") }
    var mail by remember { mutableStateOf("") }
    var mailError by remember { mutableStateOf(false) }

    fun ValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    val passValida = pass.length >= 8
    val passCoincide = passconf.isNotEmpty() && pass == passconf
    val passConfError = passconf.isNotEmpty() && pass != passconf
    val correoListo = mail.trim().isNotEmpty() && ValidEmail(mail.trim())
    val puedeContinuar = correoListo && passValida && passCoincide

    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = com.aaron.practica_mobil.R.drawable.fondo2),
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
                text = "Crea tu cuenta",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            TextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre") },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text
                )
            )

            TextField(
                value = mail,
                onValueChange = {
                    mail = it
                    val limpio = it.trim()
                    mailError = limpio.isNotEmpty() && !ValidEmail(limpio)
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
                    unfocusedContainerColor = Color.Transparent
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                )
            )

            TextField(
                value = tel,
                onValueChange = { newValue ->
                    if (newValue.all { it.isDigit() }) {
                        tel = newValue
                    }
                },
                label = { Text("Telefono") },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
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
                        Text("Mínimo 8 caracteres")
                    }
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                )
            )

            TextField(
                value = passconf,
                onValueChange = { passconf = it },
                label = { Text("Confirmar Contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                isError = passConfError,
                supportingText = {
                    if (passConfError) {
                        Text("Las contraseñas no conciden")
                    }
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(
                    onClick = {
                        navController.navigate("welcome")
                    },
                    enabled = true,
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        contentColor = Color(0xFF0D3B66),
                    ),
                    modifier = Modifier.size(width = 140.dp, height = 52.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = com.aaron.practica_mobil.R.drawable.littlebutton),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.FillBounds
                        )
                        Text(
                            text = "Cancelar",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Button(
                    onClick = {
                        scope.launch {
                            isLoading = true
                            errorMessage = null
                            try {
                                val regRes = apiService.register(
                                    RegisterRequest(
                                        nombre = nombre.trim(),
                                        correo = mail.trim(),
                                        telefono = tel.trim(),
                                        contrasena = pass
                                    )
                                )
                                onSignUpSuccess(
                                    UsuarioDto(
                                        id_usuario = regRes.id_usuario,
                                        nombre = regRes.nombre,
                                        correo = regRes.correo,
                                        id_suscripcion = regRes.id_suscripcion
                                    )
                                )
                                navController.navigate("main") {
                                    popUpTo("signup") { inclusive = true }
                                }
                            } catch (e: Exception) {
                                errorMessage = ApiErrorParser.parseError(e, "No se pudo crear la cuenta")
                            } finally {
                                isLoading = false
                            }
                        }
                    },
                    enabled = puedeContinuar && !isLoading,
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        contentColor = Color(0xFF0D3B66),
                        disabledContentColor = Color(0xFF0D3B66).copy(alpha = 0.45f)
                    ),
                    modifier = Modifier.size(width = 140.dp, height = 52.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = com.aaron.practica_mobil.R.drawable.littlebutton),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.FillBounds
                        )
                        Text(
                            text = if (isLoading) "Registrando..." else "Aceptar",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            errorMessage?.let { msg ->
                Text(
                    text = msg,
                    color = Color(0xFFC62828),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SingUpPreview(){
    Practica_MobilTheme{
        val navController = rememberNavController()
        SignUpScreen(navController)
    }
}
