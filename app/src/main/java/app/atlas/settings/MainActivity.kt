package app.atlas.settings

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.ui.graphics.Color

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base.localized())
    }

    val store: Store by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val dark = isSystemInDarkTheme()
            val colors =
                if (dark)
                    darkColorScheme(
                        background = Color(0xff101514),
                        surface = Color(0xff19211f),
                        primary = Color(0xffa5edc2),
                        onPrimary = Color(0xff0f392d),
                        surfaceVariant = Color(0xff283430),
                        onSurfaceVariant = Color(0xffa7b8b1),
                        onSurface = Color(0xfff0f6f1),
                        outlineVariant = Color(0xff303c38),
                    )
                else
                    lightColorScheme(
                        background = Color(0xfff3f5f3),
                        surface = Color.White,
                        primary = Color(0xff11634e),
                        onPrimary = Color.White,
                        surfaceVariant = Color(0xffe4ede8),
                        onSurfaceVariant = Color(0xff5b6d66),
                        onSurface = Color(0xff14261f),
                        outlineVariant = Color(0xffe5ebe7),
                    )
            MaterialTheme(colorScheme = colors) { Home(store) }
        }
    }

    override fun onResume() {
        super.onResume()
        store.refresh()
    }
}
