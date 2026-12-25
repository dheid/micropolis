package micropolisj.presentation.client.score.comparing;

import static micropolisj.presentation.client.score.comparing.InGroup.CODE;
import static micropolisj.presentation.client.score.comparing.InGroup.EVERYONE;
import static micropolisj.presentation.client.score.comparing.InGroup.FOLDER;
import static micropolisj.presentation.client.score.comparing.InGroup.groups;
import static micropolisj.presentation.client.score.comparing.InGroup.looking;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Locale;
import micropolisj.presentation.client.score.reading.BoardRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The chosen list after the player left the group whose list they looked at. */
class GroupLeftChoiceTest {

  private final Comparing comparing = new Comparing();

  private OnlineModel model;

  @BeforeEach
  void leave() {
    Locale.setDefault(Locale.US);
    model = looking(comparing, CODE);
    model.getGroup().leave();
  }

  private String lastAsked() {
    return comparing.getReader().last().group().pathPart();
  }

  @Test
  void fallsBackToEverybodyOnLeaving() {
    OnlineChoice groups = groups(model);

    assertThat(groups.options().get(groups.chosen())).isEqualTo("Everybody");
  }

  @Test
  void asksForTheListOfEverybodyAfterLeaving() {
    assertThat(comparing.getReader().getRequests())
        .extracting(BoardRequest::group)
        .extracting("pathPart")
        .containsExactly(EVERYONE, FOLDER, EVERYONE);
  }

  @Test
  void asksNoMoreForTheListOfTheGroup() {
    model.leave();

    model.activate();

    List<BoardRequest> requests = comparing.getReader().getRequests();
    assertThat(requests.getLast().group().pathPart()).isEqualTo(EVERYONE);
  }

  @Test
  void doesNotComeBackToTheGroupByItself() {
    model.getGroup().join(CODE);

    assertThat(lastAsked()).isEqualTo(EVERYONE);
  }
}
