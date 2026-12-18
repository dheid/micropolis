package micropolisj.presentation.compose.about

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class CreditsTest {
  @Test
  fun splitsALineIntoRoleAndNames() {
    assertThat(creditsOf("Maintainer: Daniel Heid"))
      .containsExactly(Credit("Maintainer", "Daniel Heid"))
  }

  @Test
  fun splitsAtTheFullWidthColon() {
    assertThat(creditsOf("翻译：Jason Long")).containsExactly(Credit("翻译", "Jason Long"))
  }

  @Test
  fun splitsAtTheFirstColonOnly() {
    assertThat(creditsOf("Java version: MicropolisJ: Jason Long"))
      .containsExactly(Credit("Java version", "MicropolisJ: Jason Long"))
  }

  @Test
  fun keepsALineWithoutRoleAsNames() {
    assertThat(creditsOf("Everyone")).containsExactly(Credit("", "Everyone"))
  }

  @Test
  fun readsEveryLine() {
    assertThat(creditsOf("A: 1\nB : 2")).hasSize(2)
  }
}
