package micropolisj.presentation.compose.window

import java.awt.Container
import java.awt.Panel
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class RenderApiTest {
  @Test
  fun findsPanelThatIsDirectChild() {
    val container = Container()
    val panel = Panel()
    container.add(panel)

    assertThat(firstComponent(container, Panel::class.java)).isSameAs(panel)
  }

  @Test
  fun findsPanelNestedTwoContainersDeep() {
    val outer = Container()
    val inner = Container()
    val panel = Panel()
    inner.add(Container().also { it.add(panel) })
    outer.add(inner)

    assertThat(firstComponent(outer, Panel::class.java)).isSameAs(panel)
  }

  @Test
  fun findsNoPanelInEmptyContainer() {
    assertThat(firstComponent(Container(), Panel::class.java)).isNull()
  }

  @Test
  fun apiIsUnknownWithoutSkiaLayer() {
    assertThat(renderApiOf(Container())).isEqualTo("UNKNOWN")
  }

  @Test
  fun infoIsEmptyWithoutSkiaLayer() {
    assertThat(renderInfoOf(Container())).isEmpty()
  }

  @Test
  fun gpuApisDrawWithGpu() {
    assertThat(listOf("OPENGL", "METAL", "DIRECT3D")).allMatch { drawsWithGpu(it) }
  }

  @Test
  fun softwareApisAndUnknownDoNotDrawWithGpu() {
    assertThat(listOf("SOFTWARE_FAST", "SOFTWARE_COMPAT", "UNKNOWN")).noneMatch { drawsWithGpu(it) }
  }
}
