package micropolisj.presentation.compose.dialog

/** A button of a dialog: its [label] and what it does. */
public class DialogAction(public val label: String, public val onClick: () -> Unit)
