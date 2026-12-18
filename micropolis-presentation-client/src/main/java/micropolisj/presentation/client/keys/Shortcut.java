package micropolisj.presentation.client.keys;

import com.google.common.base.Splitter;
import java.util.List;

/**
 * A key with the modifiers held down, named as in the resource bundle (an AWT key name without
 * {@code VK_}, for example {@code ctrl shift S} or {@code NUMPAD0}). A front end turns the key
 * presses of its toolkit into shortcuts and the other way round.
 */
public record Shortcut(String key, boolean control, boolean shift, boolean alt) {

  private static final Splitter WORDS = Splitter.on(' ').omitEmptyStrings();
  private static final Splitter LIST = Splitter.on(',').trimResults().omitEmptyStrings();

  /** A key without modifiers. */
  public static Shortcut withoutModifiers(String key) {
    return new Shortcut(key, /* control= */ false, /* shift= */ false, /* alt= */ false);
  }

  /**
   * Reads {@code ctrl shift S}: the modifiers {@code ctrl}, {@code shift} and {@code alt}, then the
   * key.
   */
  public static Shortcut parse(String text) {
    List<String> words = WORDS.splitToList(text.strip());
    boolean control = false;
    boolean shift = false;
    boolean alt = false;
    for (String word : words.subList(0, words.size() - 1)) {
      switch (word) {
        case "ctrl", "control" -> control = true;
        case "shift" -> shift = true;
        case "alt" -> alt = true;
        default -> throw new IllegalArgumentException("Unknown modifier in shortcut: " + text);
      }
    }
    return new Shortcut(words.get(words.size() - 1), control, shift, alt);
  }

  /** Reads a comma separated list of shortcuts. */
  public static List<Shortcut> parseAll(String list) {
    return LIST.splitToStream(list).map(Shortcut::parse).toList();
  }

  /** Whether no modifier is held. */
  public boolean isPlain() {
    return !control && !shift && !alt;
  }
}
