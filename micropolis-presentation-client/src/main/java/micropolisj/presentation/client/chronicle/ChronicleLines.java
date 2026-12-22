package micropolisj.presentation.client.chronicle;

import java.text.MessageFormat;
import java.util.List;
import micropolisj.gameplay.statistics.ChronicleEntry;
import micropolisj.gameplay.statistics.ChronicleEvent;
import micropolisj.presentation.client.text.GameFormats;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.client.text.HousingWording;
import micropolisj.presentation.client.text.LocalizedNumbers;

/** The lines of a chronicle, newest first, in the language of the game. */
public final class ChronicleLines {

  private ChronicleLines() {}

  /** A line for each of the entries, which come oldest first. */
  public static List<ChronicleLine> newestFirst(
      List<ChronicleEntry> entries, HousingWording housing) {
    return entries.reversed().stream().map(entry -> lineOf(entry, housing)).toList();
  }

  private static ChronicleLine lineOf(ChronicleEntry entry, HousingWording housing) {
    ChronicleEvent event = entry.event();
    return new ChronicleLine(
        GameFormats.date(entry.cityTime()),
        GuiStrings.STRINGS.getString(housing.keyFor("chronicle." + event.name())),
        detailOf(event));
  }

  private static String detailOf(ChronicleEvent event) {
    if (event.getCitizens() == 0) {
      return "";
    }
    return MessageFormat.format(
        GuiStrings.STRINGS.getString("chronicle.citizens"),
        LocalizedNumbers.number(event.getCitizens()));
  }
}
