package com.aaron.practica_mobil

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.aaron.practica_mobil.navegation.AppNavigation
import com.aaron.practica_mobil.ui.theme.Practica_MobilTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Practica_MobilTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Practica_MobilTheme {
        Greeting("Android")
    }
}

@Composable
fun Saludo(nombre:String){
    Text(
        text = "Hola $nombre ESTE ES MI COMPONENTE PERSONALIZADO"
    )
}

@Preview(showBackground = true)
@Composable
fun SaludoPreview(){
    Practica_MobilTheme{
        Saludo(nombre = "SOS")
    }
}