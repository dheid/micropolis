package micropolisj.presentation.client.score.comparing;

import static micropolisj.presentation.client.score.comparing.InGroup.CODE;
import static micropolisj.presentation.client.score.comparing.InGroup.FOLDER;
import static micropolisj.presentation.client.score.comparing.InGroup.groups;
import static micropolisj.presentation.client.score.comparing.InGroup.looking;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The list of the group of friends as one more choice. */
class GroupChoiceTest {

  private final Comparing comparing = new Comparing();

  @BeforeEach
  void english() {
    Locale.setDefault(Locale.US);
  }

  @Test
  void offersTheListOfTheGroupToItsMembersOnly() {
    assertThat(groups(comparing.shown()).options()).doesNotContain("My Group");
  }

  @Test
  void offersTheListOfTheGroupLast() {
    OnlineModel model = comparing.shown();

    model.getGroup().join(CODE);

    assertThat(groups(model).options()).endsWith("My Group");
  }

  @Test
  void asksForTheListOfTheGroupByItsFingerprint() {
    looking(comparing, CODE);

    assertThat(comparing.getReader().last().group().pathPart()).isEqualTo(FOLDER);
  }

  @Test
  void letsTwoProfilesWithTheSameCodeReadTheSameList() {
    Comparing friend = new Comparing();
    looking(comparing, CODE);

    looking(friend, "o123456789abcdefp");

    assertThat(friend.getReader().last().group()).isEqualTo(comparing.getReader().last().group());
  }
}
