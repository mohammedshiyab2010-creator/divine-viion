package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.data.BrowserDatabase
import com.example.data.BrowserRepository
import com.example.ui.BrowserMainScreen
import com.example.ui.BrowserViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: BrowserViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 1. Initialize the local Room database to store Bookmarks and History
        val database = BrowserDatabase.getDatabase(this)
        
        // 2. Instantiate the repository
        val repository = BrowserRepository(database)
        
        // 3. Create the BrowserViewModel with its custom factory
        val viewModelFactory = BrowserViewModel.Factory(repository)
        viewModel = ViewModelProvider(this, viewModelFactory)[BrowserViewModel::class.java]

        // Load theme and dynamic launcher icon from Preferences
        viewModel.initThemeAndIcon(this)

        // Explicitly guarantee home page loads first on initial open
        viewModel.navigateToUrl("about:home")

        // Enable edge-to-edge drawing
        enableEdgeToEdge()

        setContent {
            val currentTheme by viewModel.currentTheme.collectAsState()
            
            MyApplicationTheme(appTheme = currentTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    BrowserMainScreen(
                        viewModel = viewModel,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        // Ensure home screen is loaded when app is re-opened/launched from launcher
        if (::viewModel.isInitialized) {
            viewModel.navigateToUrl("about:home")
        }
    }
}
