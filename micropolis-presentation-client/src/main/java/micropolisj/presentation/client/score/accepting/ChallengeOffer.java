package micropolisj.presentation.client.score.accepting;

import java.text.MessageFormat;
import java.util.Locale;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.newcity.FixedMap;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.challenge.ChallengeCode;
import micropolisj.presentation.client.score.listing.HighscoreLabels;
import micropolisj.presentation.client.score.standing.StandingTexts;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.client.text.MenuKeySuffix;

/**
 * Challenges as one "new city" window takes them up. The words about a challenge come from the
 * bundles of the game, never from the text that was entered.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public final class ChallengeOffer {

  private final ChallengeCities cities;

  /** Founds the city of the challenge, which takes a moment and may run off the UI thread. */
  public AcceptedChallenge accept(ChallengeCode code) {
    return new AcceptedChallenge(new FixedMap(cities.map(code), code.level()), sentence(code));
  }

  private static String sentence(ChallengeCode code) {
    ScoreBoard board =
        new ScoreBoard(code.category(), "", code.mode(), code.level(), /* aided= */ false);
    String key =
        code.category().isRace()
            ? "highscore.challenge.sentence.time"
            : "highscore.challenge.sentence.points";
    String mode = code.mode().name().toLowerCase(Locale.ROOT);
    return MessageFormat.format(
        GuiStrings.STRINGS.getString(key),
        HighscoreLabels.category(board),
        GuiStrings.STRINGS.getString("menu.options.mode." + mode),
        MenuKeySuffix.removedFrom(GuiStrings.STRINGS.getString("menu.difficulty." + code.level())),
        StandingTexts.value(code.target(), code.category()));
  }
}
