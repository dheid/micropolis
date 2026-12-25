package micropolisj.presentation.client.score.profile;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.stream.Stream;
import micropolisj.presentation.client.score.online.ListedName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PublicNameTest {
  private static final ListedName NAME = new ListedName(0, 0, 4821);

  @Test
  void showsTheWordsAndTheNumber() {
    assertThat(PublicName.text(NAME, Locale.ROOT)).isEqualTo("Sunny Lighthouse 4821");
  }

  @ParameterizedTest
  @CsvSource({
    "de, Sonniger Leuchtturm 4821",
    "fr, Phare ensoleillé 4821",
    "es, Faro soleado 4821",
    "pt-BR, Farol ensolarado 4821",
    "sv, Solig fyr 4821",
    "hi, धूप भरा प्रकाशस्तंभ 4821",
    "bn, রৌদ্রোজ্জ্বল বাতিঘর ৪৮২১",
    "ja, 晴れやかな灯台4821",
    "zh-CN, 晴朗的灯塔4821"
  })
  void showsTheSameNumbersInEveryLanguage(String language, String text) {
    assertThat(PublicName.text(NAME, Locale.forLanguageTag(language))).isEqualTo(text);
  }

  @ParameterizedTest
  @CsvSource({"64, 0", "0, 64", "999, 999"})
  void showsTheNeutralNameForWordsItDoesNotKnow(int adjective, int noun) {
    assertThat(PublicName.text(new ListedName(adjective, noun, 4821), Locale.ROOT))
        .isEqualTo("Mayor");
  }

  @ParameterizedTest
  @CsvSource({"und, Mayor", "de, Bürgermeister"})
  void showsTheNeutralNameWithoutAName(String language, String neutral) {
    assertThat(PublicName.text(null, Locale.forLanguageTag(language))).isEqualTo(neutral);
  }

  @Test
  void rollsOnlyWordsItKnows() {
    Random random = new Random(1);

    List<ListedName> rolled = Stream.generate(() -> PublicName.roll(random)).limit(500).toList();

    assertThat(rolled).allMatch(name -> name.adjective() < 64 && name.noun() < 64);
  }

  @Test
  void rollsDifferentNames() {
    Random random = new Random(1);

    List<ListedName> rolled = Stream.generate(() -> PublicName.roll(random)).limit(20).toList();

    assertThat(rolled).doesNotHaveDuplicates();
  }
}
