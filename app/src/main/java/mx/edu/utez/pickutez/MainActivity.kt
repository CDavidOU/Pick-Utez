package mx.edu.utez.pickutez

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import mx.edu.utez.pickutez.navigation.AppNavGraph

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appContainer = (application as PickUtezApplication).appContainer

        setContent {
            MaterialTheme {
                AppNavGraph(appContainer = appContainer)
            }
        }
    }
}
