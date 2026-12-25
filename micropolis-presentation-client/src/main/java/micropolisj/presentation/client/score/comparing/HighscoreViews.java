package micropolisj.presentation.client.score.comparing;

import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.listing.HighscoreModel;
import org.jspecify.annotations.Nullable;

/**
 * The two views of the window of the highscores. What is chosen of the board in one stays chosen in
 * the other. Only the thread of the user interface may use it.
 */
@RequiredArgsConstructor
public final class HighscoreViews {

  private final HighscoreModel mine;

  /** The view of the online lists, {@code null} in a game without them. */
  private final @Nullable OnlineModel everyone;

  @Getter private HighscoreTab shown = HighscoreTab.MINE;

  /** The board of the local list that the other view knows of. */
  private Optional<ScoreBoard> handedOver = Optional.empty();

  /** The board of the other view when it came into sight. */
  private @Nullable ScoreBoard entered;

  public void show(HighscoreTab tab) {
    if (tab == shown || everyone == null) {
      return;
    }
    shown = tab;
    if (tab == HighscoreTab.EVERYONE) {
      Optional<ScoreBoard> local = mine.getBoard();
      if (!local.equals(handedOver)) {
        local.ifPresent(everyone::open);
      }
      entered = everyone.getBoard();
      everyone.activate();
    } else {
      everyone.leave();
      if (!everyone.getBoard().equals(entered)) {
        mine.setBoard(everyone.getBoard());
      }
      handedOver = mine.getBoard();
    }
  }

  /** Lets go of what the views hold, as the window closes. */
  public void close() {
    if (everyone != null) {
      everyone.close();
    }
  }
}
