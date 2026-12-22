package micropolisj.presentation.client.history;

import static micropolisj.presentation.client.history.Moments.left;
import static micropolisj.presentation.client.history.Moments.year;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.presentation.client.maplook.GraphicsSet;
import org.junit.jupiter.api.Test;

class TimeTravelViewTest {

  private static final MomentFacts NOW = new MomentFacts("now", "0", "0");

  private static TimeTravelView twoBranches() {
    CityTimeline timeline = new CityTimeline();
    timeline.record(year(0));
    timeline.record(year(48));
    timeline.travelTo(timeline.current(), year(0), left(60));
    return TimeTravelView.showing(timeline, NOW, GraphicsSet.classic());
  }

  @Test
  void listsTheMomentsOfEveryBranchTheNewestFirst() {
    assertThat(twoBranches().entries())
        .extracting(TimeTravelEntry::moment)
        .containsExactly(left(60), year(48), year(0), year(0));
  }

  @Test
  void tellsTheBranchesApartByLetters() {
    assertThat(twoBranches().entries())
        .extracting(TimeTravelEntry::branchName)
        .contains("Timeline A", "Timeline B (Current)");
  }

  @Test
  void saysWhyAMomentWasKept() {
    assertThat(twoBranches().entries().getFirst().reason()).isEqualTo("Before You Went Back");
  }

  @Test
  void callsAMomentKeptWithinAYearTheStartOfPlay() {
    CityTimeline timeline = new CityTimeline();
    timeline.record(year(40));

    assertThat(
            TimeTravelView.showing(timeline, NOW, GraphicsSet.classic())
                .entries()
                .getFirst()
                .reason())
        .isEqualTo("Start of Play");
  }

  @Test
  void showsTheMapOfAMoment() {
    assertThat(List.of(MomentPreview.tiles(year(0)))).doesNotContainNull();
  }
}
