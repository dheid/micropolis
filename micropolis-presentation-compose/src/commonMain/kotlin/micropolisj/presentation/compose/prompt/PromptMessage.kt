package micropolisj.presentation.compose.prompt

/** The message of a prompt: the [question] in bold and the [explanation] after it, muted. */
public data class PromptMessage(val question: String, val explanation: String)

// the end of a question with more text after it: an ASCII question mark before a space, or the
// full-width one of Chinese and Japanese, which no space follows
private val QUESTION_END = Regex("\\?\\s+|？(?=\\S)")

/** Splits [message] after its first question, if more text follows it. */
public fun promptMessageOf(message: String): PromptMessage {
  val end = QUESTION_END.find(message) ?: return PromptMessage(message, "")
  val question = message.substring(0, end.range.first + 1)
  return PromptMessage(question, message.substring(end.range.last + 1).trim())
}
