package micropolisj.presentation.client.demand;

import java.text.MessageFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import micropolisj.gameplay.DemandView;
import micropolisj.gameplay.view.DemandBrake;

/**
 * What the demand gauge tells about each zone: its level and, as an aid of the modern mode, what
 * holds its demand back and what to do.
 *
 * @param levels the level of each zone, in the order of {@link DemandZone}
 * @param brakes the brake of each zone, in the same order
 */
public record DemandExplanation(List<Integer> levels, List<DemandBrake> brakes) {
  private static final String GUI_BUNDLE = "strings.GuiStrings";

  public DemandExplanation {
    levels = List.copyOf(levels);
    brakes = List.copyOf(brakes);
  }

  /** The levels of a demand, with its brakes only for a modern city. */
  public static DemandExplanation from(DemandView demand, boolean isModern) {
    List<Integer> levels =
        List.of(
            DemandBars.level(DemandZone.RESIDENTIAL, demand.getResValve()),
            DemandBars.level(DemandZone.COMMERCIAL, demand.getComValve()),
            DemandBars.level(DemandZone.INDUSTRIAL, demand.getIndValve()));
    List<DemandBrake> brakes =
        isModern
            ? List.of(demand.getResBrake(), demand.getComBrake(), demand.getIndBrake())
            : List.of(DemandBrake.NONE, DemandBrake.NONE, DemandBrake.NONE);
    return new DemandExplanation(levels, brakes);
  }

  /** Whether there is more to tell than the levels. */
  public boolean isExplaining() {
    return brakes.stream().anyMatch(brake -> brake != DemandBrake.NONE);
  }

  /**
   * The levels as one line, or, when there is something to explain, a line for each zone with its
   * cause and remedy.
   */
  public String text(Locale locale) {
    ResourceBundle texts = ResourceBundle.getBundle(GUI_BUNDLE, locale);
    MessageFormat braked = new MessageFormat(texts.getString("demand.line"), locale);
    return Arrays.stream(DemandZone.values())
        .map(zone -> line(zone, texts, braked))
        .collect(Collectors.joining(isExplaining() ? "\n" : ", "));
  }

  private String line(DemandZone zone, ResourceBundle texts, MessageFormat braked) {
    int index = Arrays.asList(DemandZone.values()).indexOf(zone);
    DemandBrake brake = brakes.get(index);
    String level = texts.getString("menu.zones." + zone.name()) + ": " + levels.get(index);
    return brake == DemandBrake.NONE
        ? level
        : braked.format(new Object[] {level, texts.getString("demand.brake." + brake.name())});
  }
}
