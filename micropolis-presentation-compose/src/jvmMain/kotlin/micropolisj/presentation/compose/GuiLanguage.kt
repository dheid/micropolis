package micropolisj.presentation.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import java.util.Locale

/**
 * Shows [content] in the language of [locale]: [guiText] answers in it, and every model state of
 * the content ([rememberModelState]) reads its model again, because the model may have formatted
 * texts in the new language. A switch of [locale] recomposes the content that stays composed, so
 * the game need not restart for another language.
 */
@Composable
public fun GuiLanguage(locale: Locale, content: @Composable () -> Unit) {
  CompositionLocalProvider(
    LocalGuiLocale provides locale,
    LocalModelReading provides locale,
    content = content,
  )
}
