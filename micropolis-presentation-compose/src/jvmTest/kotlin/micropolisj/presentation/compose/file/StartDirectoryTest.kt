package micropolisj.presentation.compose.file

import java.io.File
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val HOME = "/home/mayor"

class StartDirectoryTest {
  @Test
  fun `the file dialog of Linux starts in the home folder`() {
    assertThat(startDirectory(null, "Linux", HOME)).isEqualTo(File(HOME))
  }

  @Test
  fun `the file dialog of Windows keeps the folder that the system remembers`() {
    assertThat(startDirectory(null, "Windows 11", HOME)).isNull()
  }

  @Test
  fun `the file dialog of macOS keeps the folder that the system remembers`() {
    assertThat(startDirectory(null, "Mac OS X", HOME)).isNull()
  }

  @Test
  fun `a given folder comes before the home folder`() {
    assertThat(startDirectory(File("/autosaves"), "Linux", HOME)).isEqualTo(File("/autosaves"))
  }
}
