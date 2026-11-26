package com.example.noughts_and_crosses

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.noughts_and_crosses.ui.theme.NoughtsandcrossesTheme

private const val HOME_ROUTE = "home"
private const val GAME_ROUTE = "game"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NoughtsandcrossesTheme {
                val navController = rememberNavController()

                Scaffold { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        NavHost(
                            navController = navController,
                            startDestination = HOME_ROUTE
                        ) {
                            composable(HOME_ROUTE) {
                                HomeScreen(
                                    onStartGame = { navController.navigate(GAME_ROUTE) }
                                )
                            }

                            composable(GAME_ROUTE) {
                                NoughtsAndCrossesGame(
                                    onBackHome = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(onStartGame: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Noughts and Crosses",
            fontSize = 36.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = onStartGame) {
            Text(text = "Start Game", fontSize = 18.sp)
        }
    }
}

@Composable
fun NoughtsAndCrossesGame(onBackHome: () -> Unit) {
    // 3x3 board represented as a flat list of 9 nullable strings ("X", "O", or null)
    var board by rememberSaveable { mutableStateOf(List<String?>(9) { null }) }
    var currentPlayer by rememberSaveable { mutableStateOf("X") }
    var winner by rememberSaveable { mutableStateOf<String?>(null) }

    val isDraw = winner == null && board.none { it == null }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Game Status Header
        Text(
            text = when {
                winner != null -> "Player $winner Wins!"
                isDraw -> "It's a Draw!"
                else -> "Player $currentPlayer's Turn"
            },
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // 3x3 Grid
        Column(
            modifier = Modifier.border(2.dp, Color.DarkGray)
        ) {
            for (row in 0 until 3) {
                Row {
                    for (col in 0 until 3) {
                        val index = row * 3 + col
                        BoardCell(
                            symbol = board[index],
                            onClick = {
                                if (board[index] == null && winner == null) {
                                    val updatedBoard = board.toMutableList().apply {
                                        this[index] = currentPlayer
                                    }
                                    board = updatedBoard
                                    winner = checkWinner(updatedBoard)
                                    if (winner == null) {
                                        currentPlayer = if (currentPlayer == "X") "O" else "X"
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Reset Button
        Button(
            onClick = {
                board = List(9) { null }
                currentPlayer = "X"
                winner = null
            }
        ) {
            Text(text = "Restart Game", fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(onClick = onBackHome) {
            Text(text = "Back to Home", fontSize = 16.sp)
        }
    }
}

@Composable
fun BoardCell(symbol: String?, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(100.dp)
            .border(1.dp, Color.Gray)
            .clickable(enabled = symbol == null) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol ?: "",
            fontSize = 42.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (symbol == "X") Color(0xFFD32F2F) else Color(0xFF1976D2)
        )
    }
}

fun checkWinner(board: List<String?>): String? {
    val winningLines = listOf(
        listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8), // Rows
        listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8), // Columns
        listOf(0, 4, 8), listOf(2, 4, 6)                   // Diagonals
    )

    for (line in winningLines) {
        val (a, b, c) = line
        if (board[a] != null && board[a] == board[b] && board[a] == board[c]) {
            return board[a]
        }
    }
    return null
}