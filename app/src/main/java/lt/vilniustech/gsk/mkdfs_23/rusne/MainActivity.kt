package lt.vilniustech.gsk.mkdfs_23.rusne

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import lt.vilniustech.gsk.mkdfs_23.rusne.ui.VizitineApp
import lt.vilniustech.gsk.mkdfs_23.rusne.ui.theme.VizitineTheme

class MainActivity : AppCompatActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            VizitineTheme {
                val windowSize = calculateWindowSizeClass(this)
                VizitineApp(widthClass = windowSize.widthSizeClass)
            }
        }
    }
}
