package com.vending.inventory

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.vending.inventory.ui.VendingInventoryApp
import com.vending.inventory.ui.theme.VendingInventoryTheme
import dagger.hilt.android.AndroidEntryPoint

/** Single-activity host for the camera → results navigation flow. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VendingInventoryTheme {
                VendingInventoryApp()
            }
        }
    }
}
