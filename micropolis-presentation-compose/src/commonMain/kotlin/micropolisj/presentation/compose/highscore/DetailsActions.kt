package micropolisj.presentation.compose.highscore

/** What the buttons of the details do, as [HighscoreContent] describes it. */
internal class DetailsActions(
  val onRemove: () -> Unit,
  val onCopy: (String) -> Unit,
  val onPublish: () -> Unit,
  val onUnpublish: () -> Unit,
  val onCopyKey: () -> Unit,
)
