package edu.ap.tobadtoostay

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import edu.ap.tobadtoostay.data.repository.UserRepository
import edu.ap.tobadtoostay.ui.navigation.AppNavHost
import edu.ap.tobadtoostay.ui.navigation.Routes
import edu.ap.tobadtoostay.ui.theme.ToBadTooStayTheme

/** The only activity: every screen is a destination in [AppNavHost]. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // A logged in user skips the login screen (A2)
        val startDestination = if (UserRepository().currentUserId() != null) Routes.HOME else Routes.LOGIN

        enableEdgeToEdge()
        setContent {
            ToBadTooStayTheme {
                AppNavHost(startDestination = startDestination)
            }
        }
    }
}
