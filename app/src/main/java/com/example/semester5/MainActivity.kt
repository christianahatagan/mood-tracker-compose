package com.example.semester5

import androidx.compose.ui.unit.dp
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.semester5.data.MoodRepository
import com.example.semester5.data.local.AppDb
import com.example.semester5.data.local.MoodEntry
import com.example.semester5.ui.MoodViewModel
import com.example.semester5.ui.theme.Semester5Theme
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // DB + Repository
        val db = AppDb.get(applicationContext)
        val repo = MoodRepository(db.moodDao())

        setContent {
            Semester5Theme {
                // VM via factory
                val vm: MoodViewModel = viewModel(factory = VmFactory(repo))
                val nav = rememberNavController()

                NavHost(
                    navController = nav,
                    startDestination = "login"
                ) {
                    /* ---------------- LOGIN ---------------- */
                    composable("login") {
                        LoginScreen { userId, _ ->
                            vm.setUser(userId)
                            nav.navigate("calendar") {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                    }

                    /* -------------- CALENDAR (HOME) -------------- */
                    composable("calendar") {
                        val items by vm.moods.collectAsState()
                        CalendarScreen(
                            items = items,
                            onAddForDate = { date -> nav.navigate("add/$date") },      // trecem data selectată
                            onRequestUpdate = { entry -> nav.navigate("edit/${entry.id}") },
                            onRequestDelete = { id -> vm.delete(id) }
                        )
                    }

                    /* -------------- ADD -------------- */
                    composable(
                        route = "add/{isoDate}",
                        arguments = listOf(navArgument("isoDate") { nullable = true })
                    ) { backStackEntry ->
                        val iso = backStackEntry.arguments?.getString("isoDate")
                        val initialDate = iso?.let { LocalDate.parse(it) }
                        val uid = vm.currentUserId.collectAsState().value ?: return@composable

                        AddMoodScreen(
                            onSave = { vm.create(it); nav.popBackStack() },
                            onCancel = { nav.popBackStack() },
                            userId = uid,
                            initialDate = initialDate,   // pre-populat din calendar
                            lockDate = true
                        )
                    }

                    /* -------------- ADD simplu -------------- */
                    composable("add") {
                        val uid = vm.currentUserId.collectAsState().value ?: return@composable
                        AddMoodScreen(
                            onSave = { vm.create(it); nav.popBackStack() },
                            onCancel = { nav.popBackStack() },
                            userId = uid
                        )
                    }

                    /* -------------- UPDATE -------------- */
                    composable(
                        route = "edit/{id}",
                        arguments = listOf(navArgument("id") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val id = backStackEntry.arguments?.getInt("id")
                        val entry: MoodEntry? = vm.moods.collectAsState().value.firstOrNull { it.id == id }
                        if (entry != null) {
                            UpdateMoodScreen(
                                initial = entry,
                                onSave = { updated ->
                                    vm.update(updated)
                                    nav.popBackStack()
                                },
                                onCancel = { nav.popBackStack() }
                            )
                        } else {
                            Text("Entry not found", modifier = Modifier.padding(24.dp))
                        }
                    }
                }
            }
        }
    }
}

class VmFactory(private val repo: MoodRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MoodViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MoodViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
