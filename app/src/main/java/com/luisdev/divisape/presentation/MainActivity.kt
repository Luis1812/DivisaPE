package com.luisdev.divisape.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.luisdev.divisape.presentation.ui.screens.convert.ConvertScreen
import com.luisdev.divisape.presentation.ui.screens.rates.ExchangeRatesScreen
import com.luisdev.divisape.presentation.ui.theme.DivisaPETheme
import com.luisdev.divisape.presentation.ui.theme.LightGrayBackground
import com.luisdev.divisape.presentation.ui.theme.PrimaryBlue
import com.luisdev.divisape.presentation.ui.theme.TextGray
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DivisaPETheme {
                MainScreen()
            }
        }
    }
}

sealed class Screen(val route: String) {
    object Convert : Screen("convert")
    object Rates : Screen("rates")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Convert) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    when (currentScreen) {
                        Screen.Convert -> Text("Conversor", fontWeight = FontWeight.Bold)
                        Screen.Rates -> Text("Tipo de Cambio", fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color.Black
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                contentColor = PrimaryBlue,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = currentScreen == Screen.Convert,
                    onClick = { currentScreen = Screen.Convert },
                    label = {
                        Text("Conversor", fontWeight = if (currentScreen == Screen.Convert) FontWeight.Bold else FontWeight.Normal)
                    },
                    icon = { 
                        Icon(
                            imageVector = Icons.Default.Refresh, 
                            contentDescription = "Conversor"
                        ) 
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryBlue,
                        selectedTextColor = PrimaryBlue,
                        indicatorColor = PrimaryBlue.copy(alpha = 0.15f),
                        unselectedIconColor = TextGray,
                        unselectedTextColor = TextGray
                    )
                )
                NavigationBarItem(
                    selected = currentScreen == Screen.Rates,
                    onClick = { currentScreen = Screen.Rates },
                    label = { Text("Tipo de Cambio", fontWeight = if (currentScreen == Screen.Rates) FontWeight.Bold else FontWeight.Normal) },
                    icon = { 
                        Icon(
                            imageVector = Icons.Default.List,
                            contentDescription = "Tipo de Cambio"
                        ) 
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryBlue,
                        selectedTextColor = PrimaryBlue,
                        indicatorColor = PrimaryBlue.copy(alpha = 0.15f),
                        unselectedIconColor = TextGray,
                        unselectedTextColor = TextGray
                    )
                )
            }
        },
        containerColor = LightGrayBackground
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentScreen) {
                Screen.Convert -> ConvertScreen()
                Screen.Rates -> ExchangeRatesScreen()
            }
        }
    }
}
