package com.example.semana3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.semana3.ui.theme.Semana3Theme
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Retrofit
        val retrofit = Retrofit.Builder()
            .baseUrl("https://pokeapi.co/api/v2/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        val api = retrofit.create(ApiService::class.java)

        setContent {
            Semana3Theme {
                var pokemons by remember { mutableStateOf<List<Pokemon>>(emptyList()) }
                var isLoading by remember { mutableStateOf(true) }

                // Llamada a la API
                LaunchedEffect(Unit) {
                    api.getPokemons().enqueue(object : Callback<Map<String, Any>> {
                        override fun onResponse(
                            call: Call<Map<String, Any>>,
                            response: Response<Map<String, Any>>
                        ) {
                            if (response.isSuccessful) {
                                val body = response.body()
                                val results = body?.get("results") as? List<Map<String, String>>
                                pokemons = results?.map {
                                    Pokemon(it["name"] ?: "", it["url"] ?: "")
                                } ?: emptyList()
                            }
                            isLoading = false
                        }

                        override fun onFailure(call: Call<Map<String, Any>>, t: Throwable) {
                            isLoading = false
                        }
                    })
                }

                // UI
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            isLoading -> CircularProgressIndicator()
                            pokemons.isEmpty() -> Text("No se recibieron pokemones")
                            else -> LazyColumn(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                items(pokemons) { pokemon ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(8.dp)
                                    ) {
                                        Text(
                                            text = pokemon.name.replaceFirstChar { it.uppercase() },
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                        Text(
                                            text = pokemon.url,
                                            style = MaterialTheme.typography.bodySmall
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
}
