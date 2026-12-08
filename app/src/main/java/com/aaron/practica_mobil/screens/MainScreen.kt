package com.aaron.practica_mobil.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Queue
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material3.*
import androidx.compose.material3.R
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.aaron.practica_mobil.data.model.Song
import com.aaron.practica_mobil.data.remote.UsuarioDto
import com.aaron.practica_mobil.ui.components.SongBox
import com.aaron.practica_mobil.ui.theme.Practica_MobilTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    navController: NavController,
    featuredSongs: List<Song> = emptyList(),
    recentSongs: List<Song> = emptyList(),
    currentSongId: Int? = null,
    currentUser: UsuarioDto? = null,
    onSongSelected: (Song) -> Unit = {},
    onAddToPlaylist: ((Song) -> Unit)? = null,
    onLogout: () -> Unit = {},
    onRequireLogin: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val activeSong = (featuredSongs + recentSongs).find { it.id == currentSongId }
    Box(
        modifier = Modifier.fillMaxSize()){

        Image(
            painter = painterResource(id = com.aaron.practica_mobil.R.drawable.i),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

    }
    Scaffold(
        containerColor = Color.Transparent,
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent

                ),
                title = {
                    Column() {
                        Text(
                            text = currentUser?.nombre?.let { "Hola, $it" } ?: "Inicio",
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Image(
                            painter = painterResource(id = com.aaron.practica_mobil.R.drawable.j),
                            contentDescription = "Inicio",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.height(40.dp)

                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        if (currentUser == null) {
                            onRequireLogin()
                        } else {
                            navController.navigate("playlists/${currentUser.id_usuario}")
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Rounded.QueueMusic,
                            contentDescription = "Playlists"
                        )
                    }

                    IconButton(onClick = { navController.navigate("song_list") }) {
                        Icon(
                            imageVector = Icons.Rounded.LibraryMusic,
                            contentDescription = "Ver todas las canciones"
                        )
                    }

                    if (currentUser != null) {
                        TextButton(onClick = onLogout) {
                            Text("Salir")
                        }
                    } else {
                        TextButton(onClick = { navController.navigate("login") }) {
                            Text("Entrar")
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (activeSong != null) {
                Surface(
                    tonalElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SongBox(
                        song = activeSong,
                        isPlaying = true,
                        onClick = { navController.navigate("player/${activeSong.id}") },
                        onAddToPlaylist = onAddToPlaylist?.let { cb -> { cb(activeSong) } },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Destacadas",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = { navController.navigate("song_list") }) {
                    Text("Ver todas")
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(featuredSongs, key = { it.id }) { song ->
                    SongBox(
                        song = song,
                        isPlaying = song.id == currentSongId,
                        onClick = {
                            onSongSelected(song)
                            navController.navigate("player/${song.id}")
                        },
                        onAddToPlaylist = onAddToPlaylist?.let { cb -> { cb(song) } },
                        modifier = Modifier.width(280.dp)
                    )
                }
            }

            Text(
                text = "Escuchadas recientemente",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                recentSongs.forEach { song ->
                    SongBox(
                        song = song,
                        isPlaying = song.id == currentSongId,
                        onClick = {
                            onSongSelected(song)
                            navController.navigate("player/${song.id}")
                        },
                        onAddToPlaylist = onAddToPlaylist?.let { cb -> { cb(song) } }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainSPreview(){
    Practica_MobilTheme{
        val navController = rememberNavController()
        MainScreen(navController)
    }
}