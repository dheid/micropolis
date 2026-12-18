package micropolisj.presentation.client.prompt;

/** What a prompt is, which its icon shows. */
public enum PromptKind {
  /** Only something to read. */
  INFORMATION,
  /** A question with answers of equal weight. */
  QUESTION,
  /** A confirmation of an action that cannot be undone. */
  WARNING,
  /** Something went wrong. */
  ERROR
}
