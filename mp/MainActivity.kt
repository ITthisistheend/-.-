package com.example.mp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mp.data.Equipment
import com.example.mp.ui.theme.DetailScreen
import com.example.mp.ui.theme.SearchScreen
import com.example.mp.ui.theme.SvgMapScreen
import com.example.mp.ui.theme.KipAppTheme
import com.example.mp.ui.theme.PhotoScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KipAppTheme {
                val navController = rememberNavController()
                val viewModel: EquipmentViewModel = viewModel()
                var selectedEquipment by remember { mutableStateOf<Equipment?>(null) }

                NavHost(
                    navController = navController,
                    startDestination = "search"
                ) {
                    composable("search") {
                        SearchScreen(
                            onItemClick = { equipment ->
                                selectedEquipment = equipment
                                navController.navigate("detail")
                            },
                            viewModel = viewModel
                        )
                    }
                    composable("detail") {
                        selectedEquipment?.let { eq ->
                            DetailScreen(
                                equipment = eq,
                                onBack = { navController.popBackStack() },
                                onShowMap = { navController.navigate("map") },
                                onShowPhoto = { navController.navigate("photo") }
                            )
                        }
                    }
                    composable("map") {
                        SvgMapScreen(
                            equipment = selectedEquipment,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("photo") {
                        selectedEquipment?.let { eq ->
                            PhotoScreen(
                                equipment = eq,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}