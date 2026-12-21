package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ViewGlideTest {
  private static final double START = 16;
  private static final double TARGET = 32;

  @Test
  void showsTheStartWhenTheGlideBegins() {
    assertThat(ViewGlide.between(START, TARGET, 0)).isEqualTo(START);
  }

  @Test
  void showsTheTargetWhenTheGlideEnds() {
    assertThat(ViewGlide.between(START, TARGET, ViewGlide.GLIDE_MILLIS)).isEqualTo(TARGET);
  }

  @Test
  void keepsTheTargetAfterTheGlide() {
    assertThat(ViewGlide.between(START, TARGET, 10 * ViewGlide.GLIDE_MILLIS)).isEqualTo(TARGET);
  }

  @Test
  void showsAValueBetweenStartAndTargetInTheMiddleOfTheGlide() {
    assertThat(ViewGlide.between(START, TARGET, 40)).isStrictlyBetween(START, TARGET);
  }

  @Test
  void isMoreThanHalfWayAfterHalfTheTime() {
    assertThat(ViewGlide.between(START, TARGET, 90)).isGreaterThan((START + TARGET) / 2);
  }

  @Test
  void glidesDownwardsToo() {
    assertThat(ViewGlide.between(/* start= */ TARGET, /* target= */ START, 90))
        .isLessThan((START + TARGET) / 2);
  }

  @Test
  void startsFromTheShownValueWhenTheTargetChangesWhileGliding() {
    ViewGlide glide = new ViewGlide(START);
    glide.glideTo(TARGET, 1000);
    double shown = glide.valueAt(1090);
    glide.glideTo(64, 1090);

    assertThat(glide.valueAt(1090)).isEqualTo(shown);
  }

  @Test
  void reachesTheNewTargetAfterTheRetargetedGlide() {
    ViewGlide glide = new ViewGlide(START);
    glide.glideTo(TARGET, 1000);
    glide.glideTo(64, 1090);

    assertThat(glide.valueAt(1090 + ViewGlide.GLIDE_MILLIS)).isEqualTo(64);
  }

  @Test
  void isNotSettledWhileGliding() {
    ViewGlide glide = new ViewGlide(START);
    glide.glideTo(TARGET, 1000);

    assertThat(glide.isSettled(1090)).isFalse();
  }

  @Test
  void isSettledAfterTheGlide() {
    ViewGlide glide = new ViewGlide(START);
    glide.glideTo(TARGET, 1000);

    assertThat(glide.isSettled(1000 + ViewGlide.GLIDE_MILLIS)).isTrue();
  }

  @Test
  void isSettledBeforeAnyGlide() {
    assertThat(new ViewGlide(START).isSettled(0)).isTrue();
  }
}
