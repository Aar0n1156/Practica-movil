package com.aaron.practica_mobil.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aaron.practica_mobil.R
import com.aaron.practica_mobil.data.model.Song
import com.aaron.practica_mobil.ui.components.SongBox
import com.aaron.practica_mobil.ui.songlist.SongViewModel
import com.aaron.practica_mobil.ui.songlist.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongListScreen(
    currentSongId: Int?,
    onSongClick: (Song) -> Unit,
    onAddToPlaylist: ((Song) -> Unit)? = null,
    modifier: Modifier = Modifier,
    songViewModel: SongViewModel = viewModel()
){
    val uiState by songViewModel.uiState.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.fondo2),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Scaffold(
            containerColor = Color.Transparent,
            modifier = modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    title = { Text("Canciones") }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ){
                when (val state = uiState){
                    is UiState.Loading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    is UiState.Error -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.align(Alignment.Center).padding(24.dp)
                        ) {
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .width(140.dp)
                                    .height(45.dp)
                                    .clickable { songViewModel.fetchSongs() }
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.littlebutton),
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.FillBounds
                                )
                                Text("Reintentar", fontWeight = FontWeight.Bold, color = Color.Black)
                            }
                        }
                    }

                    is UiState.Success -> {
                        if (state.song.isEmpty()) {
                            Text(
                                text = "No hay canciones para mostrar.",
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }else{
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(state.song, key = {it.id}){ song ->
                                    SongBox(
                                        song = song,
                                        isPlaying = song.id == currentSongId,
                                        onClick = { onSongClick(song) },
                                        onAddToPlaylist = onAddToPlaylist?.let { cb -> { cb(song) } }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
