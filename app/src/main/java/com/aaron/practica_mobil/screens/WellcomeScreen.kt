package com.aaron.practica_mobil.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.aaron.practica_mobil.ui.theme.Practica_MobilTheme
import com.aaron.practica_mobil.R

@Composable
fun WellcomeScreen(navController: NavController){
    Box(modifier = Modifier.fillMaxSize()){
        Image(
            painter = painterResource(id = R.drawable.fondo),
            contentDescription = "Fondo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .statusBarsPadding(),
            Arrangement.Top,
            Alignment.CenterHorizontally
            
        ) {
           

            Column (modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
                Arrangement.Center,
                Alignment.CenterHorizontally
            ) {
                
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(width = 300.dp, height = 80.dp)
                        .clickable{ navController.navigate("signup")}
                    
                ){
                    Image(
                        painter = painterResource(id = R.drawable.littlebutton),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize()
                    )
                    Text(
                        text = "Crear Cuenta",
                        color = Color.Black
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(width = 300.dp, height = 80.dp)
                        .clickable{ navController.navigate("login")}
                ){
                    Image(
                        painter = painterResource(id = R.drawable.littlebutton),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize()
                    )
                    Text(
                        text = "Iniciar Sesión",
                        color = Color.Black
                    )
                    
                    
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(width = 300.dp, height = 80.dp)
                        .clickable{ navController.navigate("main")}
                ){
                    Image(
                        painter = painterResource(id = R.drawable.littlebutton),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize()
                    )
                    Text(
                        text = "Entrar sin cuenta",
                        color = Color.Black
                    )


                }
                
        }
        
    }
           
           }

       }
    

@Preview(showBackground = true)
@Composable
fun WellcomePreview(){
    Practica_MobilTheme{
        val navController = rememberNavController()
        WellcomeScreen(navController)
    }
}