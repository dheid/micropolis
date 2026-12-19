package micropolisj.presentation.compose.about

/** A line of the credits: the [role] and the [names] of those who filled it. */
public data class Credit(val role: String, val names: String)

// the colons that end a role, the ASCII one and the full-width one of Chinese
private val ROLE_END = Regex("[:：]")

/**
 * The lines of [credits], each "role: names", split at the first colon; a line without one has no
 * role.
 */
public fun creditsOf(credits: String): List<Credit> =
  credits
    .lines()
    .filter { it.isNotBlank() }
    .map { line ->
      val end = ROLE_END.find(line)
      if (end == null) Credit("", line.trim())
      else
        Credit(line.substring(0, end.range.first).trim(), line.substring(end.range.last + 1).trim())
    }
