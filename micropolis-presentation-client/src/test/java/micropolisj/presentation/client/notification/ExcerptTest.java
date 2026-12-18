package micropolisj.presentation.client.notification;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ExcerptTest {
  private static final int TILE = 16;
  private static final int VIEW = 160;
  private static final int MAP = 480;

  @Test
  void centersTheTileInTheView() {
    assertThat(Excerpt.origin(15, TILE, VIEW, MAP)).isEqualTo(15 * TILE + TILE / 2 - VIEW / 2);
  }

  @Test
  void startsAtTheEdgeForATileNearTheStart() {
    assertThat(Excerpt.origin(0, TILE, VIEW, MAP)).isZero();
  }

  @Test
  void endsAtTheEdgeForATileNearTheEnd() {
    assertThat(Excerpt.origin(29, TILE, VIEW, MAP)).isEqualTo(MAP - VIEW);
  }

  @Test
  void startsAtTheEdgeWhereTheMapIsSmallerThanTheView() {
    assertThat(Excerpt.origin(2, TILE, VIEW, VIEW / 2)).isZero();
  }
}
