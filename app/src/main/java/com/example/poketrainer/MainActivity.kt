package com.example.poketrainer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.compose.PokeTrainerTheme
import com.example.poketrainer.ui.navigation.PokeTrainerNavigation

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            PokeTrainerTheme {
                PokeTrainerNavigation()
            }
        }
    }
}

@Preview
@Composable
fun Preview(){
    PokeTrainerTheme {
        PokeTrainerNavigation()
    }
}