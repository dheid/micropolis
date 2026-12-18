package micropolisj.presentation.client.menu;

/** How a menu command shows its state. */
public enum CommandKind {
  /** Only runs. */
  PLAIN,
  /** Is ticked or not, and flips on each run. */
  CHECK,
  /** Is the chosen one of a group, or not. */
  RADIO
}
