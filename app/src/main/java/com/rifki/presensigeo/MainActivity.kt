package com.rifki.presensigeo

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.rifki.presensigeo.ui.screen.CameraScreen
import com.rifki.presensigeo.ui.screen.HomeScreen
import com.rifki.presensigeo.ui.theme.PresensiGeoTheme
import com.rifki.presensigeo.ui.viewmodel.AttendanceViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PresensiGeoTheme {
                val navController = rememberNavController()
                val attendanceViewModel: AttendanceViewModel = viewModel()
                val selectedType by attendanceViewModel.selectedAttendanceType.collectAsState()
                val context = LocalContext.current

                NavHost(
                    navController = navController,
                    startDestination = "home"
                ) {
                    composable("home") {
                        HomeScreen(
                            viewModel = attendanceViewModel,
                            onOpenCamera = { attendanceType ->
                                attendanceViewModel.selectAttendanceType(attendanceType)
                                navController.navigate("camera")
                            }
                        )
                    }

                    composable("camera") {
                        CameraScreen(
                            attendanceType = selectedType,
                            onPhotoCaptured = { base64Photo ->
                                attendanceViewModel.submitAttendance(base64Photo) {
                                    Toast.makeText(
                                        context,
                                        "Presensi berhasil disimpan ke perangkat!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    navController.popBackStack()
                                }
                            },
                            onNavigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}