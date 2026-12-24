package micropolisj.presentation.client.photo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PhotoChoicesTest {
  private final PhotoChoices choices = new PhotoChoices(() -> {});

  @Test
  void framesTheVisibleTilesAtFirst() {
    assertThat(choices.frameOf(FixedSource.standard()).area())
        .isEqualTo(new PhotoArea(10, 20, 40, 30));
  }

  @Test
  void framesTheWholeMapWhenChosen() {
    choices.chooseRegion(PhotoRegion.WHOLE_MAP);

    assertThat(choices.frameOf(FixedSource.standard()).area())
        .isEqualTo(new PhotoArea(0, 0, 120, 100));
  }

  @Test
  void framesAtTheChosenScale() {
    choices.chooseScale(PhotoScale.FOUR);

    assertThat(choices.frameOf(FixedSource.standard()).scale()).isEqualTo(PhotoScale.FOUR);
  }

  @Test
  void leavesTheChalkOutAtFirst() {
    assertThat(choices.frameOf(FixedSource.standard()).withChalk()).isFalse();
  }

  @Test
  void includesTheChalkWhenChosen() {
    choices.includeChalk(true);

    assertThat(choices.frameOf(FixedSource.standard()).withChalk()).isTrue();
  }

  @Test
  void addsNoCaptionAtFirst() {
    assertThat(choices.isWithCaption()).isFalse();
  }

  @Test
  void addsTheCaptionWhenChosen() {
    choices.includeCaption(true);

    assertThat(choices.isWithCaption()).isTrue();
  }
}
