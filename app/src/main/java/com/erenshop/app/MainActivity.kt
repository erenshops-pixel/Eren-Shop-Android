
package com.erenshop.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.erenshop.app.network.ApiClient
import com.erenshop.app.network.ApiService

private val NeonCyan = Color(0xFF00E5FF)
private val NeonPurple = Color(0xFF9D4EDD)
private val DarkBackground = Color(0xFF090B16)
private val CardBackground = Color(0xFF171A2B)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = android.graphics.Color.rgb(9, 11, 22)
        window.navigationBarColor = android.graphics.Color.rgb(9, 11, 22)

        ApiClient.initialize(applicationContext)

        val apiService = ApiClient.createService(
            ApiService::class.java
        )

        setContent {
            ErenShopApp(apiService)
        }
    }
}

@Composable
fun ErenShopApp(apiService: ApiService) {

    var games by remember { mutableStateOf<List<String>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(apiService) {
        isLoading = true
        errorMessage = null

        try {
            val response = apiService.getGames()

            if (response.isSuccessful) {
                val body = response.body()
                val gameArray = body?.getAsJsonArray("games")

                games = gameArray?.mapNotNull { item ->
                    try {
                        item.asJsonObject
                            .get("name")
                            ?.asString
                    } catch (_: Exception) {
                        null
                    }
                } ?: emptyList()

                if (games.isEmpty()) {
                    errorMessage = "No games are currently available."
                }
            } else {
                errorMessage = "Unable to load games. Please try again."
            }

        } catch (e: Exception) {
            errorMessage = "Connection failed. Please check your internet."
        }

        isLoading = false
    }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = DarkBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF11152B),
                                DarkBackground
                            )
                        )
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Text(
                    text = "EREN'S SHOP",
                    color = NeonCyan,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    text = "OFFICIAL ANDROID APP",
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    letterSpacing = 2.sp
                )

                Spacer(modifier = Modifier.height(30.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = CardBackground
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = "Welcome to Eren's Shop",
                            color = Color.White,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Your Gaming Top-up Store",
                            color = NeonCyan,
                            fontSize = 14.sp
                        )

                        Spacer(modifier = Modifier.height(15.dp))

                        Text(
                            text = "Connected to Eren's Shop API",
                            color = NeonPurple,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(25.dp))

                Text(
                    text = "ALL AVAILABLE GAMES",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(15.dp))

                when {
                    isLoading -> {
                        CircularProgressIndicator(
                            color = NeonCyan,
                            modifier = Modifier.align(
                                Alignment.CenterHorizontally
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Loading games...",
                            color = Color.LightGray,
                            modifier = Modifier.align(
                                Alignment.CenterHorizontally
                            )
                        )
                    }

                    errorMessage != null -> {
                        Text(
                            text = errorMessage!!,
                            color = Color(0xFFFF7777),
                            fontSize = 14.sp
                        )
                    }

                    else -> {
                        games.forEach { game ->
                            GameCard(game)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(25.dp))

                Text(
                    text = "Powered by Eren's Shop",
                    color = Color.Gray,
                    fontSize = 11.sp,
                    modifier = Modifier.align(
                        Alignment.CenterHorizontally
                    )
                )
            }
        }
    }
}

@Composable
fun GameCard(gameName: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardBackground
        )
    ) {
        Row(
            modifier = Modifier.padding(17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = gameName,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
