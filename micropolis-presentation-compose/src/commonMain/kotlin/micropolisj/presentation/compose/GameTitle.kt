package micropolisj.presentation.compose

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

/** Shows the title of the game. */
@Composable
public fun GameTitle(text: String) {
  Text(text = text, style = MaterialTheme.typography.headlineMedium)
}
