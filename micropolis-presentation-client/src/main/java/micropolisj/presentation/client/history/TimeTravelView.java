package micropolisj.presentation.client.history;

import com.google.common.collect.Lists;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import micropolisj.presentation.client.maplook.GraphicsSet;
import micropolisj.presentation.client.text.GuiStrings;

/**
 * What the player sees when going back in time: the moments of every branch, the newest first, and
 * the city as it is now; the maps of the moments are drawn with {@code graphics}.
 */
public record TimeTravelView(
    List<TimeTravelEntry> entries, MomentFacts now, Branch played, GraphicsSet graphics) {

  private static final int LETTERS = 26;
  private static final int WEEKS_PER_MONTH = 4;
  private static final int WEEKS_PER_YEAR = 48;

  /** Whether the branch of the entry can be forgotten, which the one being played cannot. */
  public boolean canDiscard(TimeTravelEntry entry) {
    return !entry.branch().equals(played);
  }

  public TimeTravelView {
    entries = List.copyOf(entries);
  }

  static TimeTravelView showing(CityTimeline timeline, MomentFacts now, GraphicsSet graphics) {
    List<TimeTravelEntry> entries = new ArrayList<>();
    for (Branch branch : timeline.branches()) {
      String name = nameOf(branch, branch.equals(timeline.current()));
      Lists.reverse(branch.moments()).forEach(moment -> entries.add(entry(branch, moment, name)));
    }
    return new TimeTravelView(entries, now, timeline.current(), graphics);
  }

  /** The first moment of a city is rarely kept at the turn of a year. */
  private static String reasonOf(Moment moment) {
    boolean withinTheYear = moment.cityTime() % WEEKS_PER_YEAR >= WEEKS_PER_MONTH;
    return moment.kind() == MomentKind.YEAR && withinTheYear ? "START" : moment.kind().name();
  }

  private static String nameOf(Branch branch, boolean current) {
    String key = current ? "timetravel.branch_current" : "timetravel.branch";
    String letter = String.valueOf((char) ('A' + branch.number() % LETTERS));
    return MessageFormat.format(GuiStrings.STRINGS.getString(key), letter);
  }

  private static TimeTravelEntry entry(Branch branch, Moment moment, String name) {
    return new TimeTravelEntry(
        branch,
        moment,
        name,
        GuiStrings.STRINGS.getString("timetravel.kind." + reasonOf(moment)),
        MomentFacts.reading(
            moment.cityTime(), moment.population(), moment.checkpoint().values().totalFunds()));
  }
}
