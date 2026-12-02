package com.task.trackapplying

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.task.trackapplying.ui.theme.TrackApplyingTheme

/** The app's single activity. All screens will be Compose screens shown inside it. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // draw behind the status bar, as in the design
        setContent {
            TrackApplyingTheme {
                FoundationCheck()
            }
        }
    }
}

/** Temporary screen that proves the font, colours and theme work. Removed in the navigation branch. */
@Composable
private fun FoundationCheck() {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.statusBarsPadding().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("TrackApplying", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Foundation check: Poppins and palette",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = {}) { Text("Primary button") }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FoundationCheckLightPreview() {
    TrackApplyingTheme(darkTheme = false) { FoundationCheck() }
}

@Preview(showBackground = true)
@Composable
private fun FoundationCheckDarkPreview() {
    TrackApplyingTheme(darkTheme = true) { FoundationCheck() }
}