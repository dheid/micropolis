package micropolisj.presentation.client.mod;

import java.util.IllformedLocaleException;
import java.util.Locale;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

/**
 * Checks the texts of a manifest. A text with a problem becomes the empty text, which no later
 * check reports again.
 */
@RequiredArgsConstructor
final class TextChecks {

  private final ManifestProblems problems;

  /** The text of a member that must be there; {@code ownerLine} is where its object starts. */
  Located<String> required(String member, @Nullable Located<String> text, int ownerLine) {
    if (text == null || text.value().isBlank()) {
      int line = text == null ? ownerLine : text.line();
      reportMissing(member, line);
      return new Located<>("", line);
    }
    return new Located<>(limited(member, text, ModLimits.MAX_LINE_LENGTH), text.line());
  }

  String optional(String member, @Nullable Located<String> text, String absent) {
    return text == null ? absent : limited(member, text, ModLimits.MAX_LINE_LENGTH);
  }

  /** The required text, which must have the format, or the message says why it has not. */
  String matching(Pattern format, Located<String> text, String messageKey) {
    if (!text.value().isEmpty() && !format.matcher(text.value()).matches()) {
      problems.addError(text.line(), messageKey, text.value());
    }
    return text.value();
  }

  LocalizedText localized(
      String member, @Nullable Located<LocalizedText> text, int ownerLine, int maxLength) {
    if (text == null) {
      reportMissing(member, ownerLine);
      return LocalizedText.ofEnglish("");
    }
    text.value()
        .getTexts()
        .forEach((tag, translation) -> {
          checkLanguage(tag, text.line());
          limited(member, new Located<>(translation, text.line()), maxLength);
        });
    String english = text.value().getTexts().get(LocalizedText.ENGLISH);
    if (english == null) {
      problems.addError(text.line(), "mod.problem.english", member);
    } else if (english.isBlank()) {
      reportMissing(member, text.line());
    }
    return text.value();
  }

  void reportMissing(String member, int line) {
    problems.addError(line, "mod.problem.missing", member);
  }

  private String limited(String member, Located<String> text, int maxLength) {
    if (text.value().length() > maxLength) {
      problems.addError(text.line(), "mod.problem.too_long", member, Integer.toString(maxLength));
      return "";
    }
    return text.value();
  }

  private void checkLanguage(String tag, int line) {
    try {
      new Locale.Builder().setLanguageTag(tag);
    } catch (IllformedLocaleException e) {
      problems.addError(line, "mod.problem.language", tag);
    }
  }
}
