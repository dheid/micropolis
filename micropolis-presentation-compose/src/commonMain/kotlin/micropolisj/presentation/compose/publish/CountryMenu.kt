package micropolisj.presentation.compose.publish

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.dialog.MenuButton
import micropolisj.presentation.compose.theme.MicropolisTheme

// room for most names of countries in one line; the list needs a set width, because it draws only
// the names in sight
private val WIDTH = 300.dp

/** A button with the [label] that opens the [CountryPicker] below it. */
@Composable
internal fun CountryMenu(
  countries: List<PublishCountry>,
  matching: (String) -> List<PublishCountry>,
  country: String,
  searchLabel: String,
  noMatch: String,
  label: String,
  description: String = label,
  enabled: Boolean = true,
  opened: Boolean = false,
  onChoose: (String) -> Unit,
) {
  MenuButton(label, description, enabled, opened) { close ->
    Box(Modifier.width(WIDTH).padding(horizontal = MicropolisTheme.spacing.s)) {
      CountryPicker(countries, matching, country, searchLabel, noMatch, close, onChoose)
    }
  }
}
