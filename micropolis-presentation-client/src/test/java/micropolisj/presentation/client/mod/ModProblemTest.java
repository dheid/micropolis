package micropolisj.presentation.client.mod;

import static java.util.stream.Collectors.toMap;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ModProblemTest {

  private static final String PREFIX = "mod.problem.";

  @ParameterizedTest
  @ValueSource(strings = {"", "bn", "de", "es", "fr", "hi", "ja", "pt-BR", "sv", "zh-CN"})
  void everyLanguageNamesWhatTheEnglishMessageNames(String language) {
    assertThat(argumentsShown(language)).isEqualTo(argumentsShown(""));
  }

  @Test
  void keepsTheApostrophesOfAMessageWithoutArguments() {
    ModProblem problem = ModProblem.error("", ModProblem.NO_LINE, "mod.problem.folder_unreadable");
    assertThat(problem.getMessage(strings("fr"))).contains("qu'il");
  }

  /** For each message, whether it shows its first and its second argument. */
  private static Map<String, String> argumentsShown(String language) {
    ResourceBundle strings = strings(language);
    return strings.keySet().stream()
        .filter(key -> key.startsWith(PREFIX))
        .collect(toMap(Function.identity(), key -> shown(strings, key)));
  }

  private static ResourceBundle strings(String language) {
    return ResourceBundle.getBundle(
        "strings.GuiStrings",
        Locale.forLanguageTag(language),
        ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES));
  }

  private static String shown(ResourceBundle strings, String key) {
    String message =
        ModProblem.error("", ModProblem.NO_LINE, key, "<first>", "<second>").getMessage(strings);
    return message.contains("<first>") + " " + message.contains("<second>");
  }
}
