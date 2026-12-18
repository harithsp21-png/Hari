package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.example.data.AppDatabase
import com.example.data.MedicineRepository
import com.example.ui.InventoryScreen
import com.example.ui.MedicineViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext, lifecycleScope)
        val repository = MedicineRepository(database.medicineDao(), database.undoStackDao())
        val viewModel = MedicineViewModel(repository)

        setContent {
            MyApplicationTheme {
                InventoryScreen(viewModel = viewModel)
            }
        }
    }
}
