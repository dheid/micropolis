package micropolisj.presentation.client.score;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class CheckedBase32Test {

  private static final String ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ";

  private static final byte[] DATA = {0, 1, 2, 3, 127, -128, -1, 42, 7, 99, -7, 5, 0, 0, 9};

  @Test
  void readsWhatItWrote() {
    assertThat(CheckedBase32.read(CheckedBase32.write(DATA))).hasValue(DATA);
  }

  @Test
  void writesOnlyTheAlphabetOfCrockfordWithoutIloAndU() {
    assertThat(CheckedBase32.write(DATA)).hasSize(25).matches("[" + ALPHABET + "]+");
  }

  @Test
  void refusesEveryWrongCharacterAtEveryPosition() {
    String code = CheckedBase32.write(DATA);
    List<String> wrong = new ArrayList<>();
    for (int position = 0; position < code.length(); position++) {
      for (int index = 0; index < ALPHABET.length(); index++) {
        char symbol = ALPHABET.charAt(index);
        if (symbol != code.charAt(position)) {
          wrong.add(code.substring(0, position) + symbol + code.substring(position + 1));
        }
      }
    }

    assertThat(wrong).hasSize(25 * 31).allMatch(text -> CheckedBase32.read(text).isEmpty());
  }

  @Test
  void refusesEverySwapOfTwoNeighbors() {
    Random random = new Random(1);
    List<String> swapped = new ArrayList<>();
    byte[] data = new byte[15];
    for (int trial = 0; trial < 100; trial++) {
      random.nextBytes(data);
      String code = CheckedBase32.write(data);
      for (int position = 0; position + 1 < code.length(); position++) {
        if (code.charAt(position) != code.charAt(position + 1)) {
          swapped.add(
              code.substring(0, position)
                  + code.charAt(position + 1)
                  + code.charAt(position)
                  + code.substring(position + 2));
        }
      }
    }

    assertThat(swapped).allMatch(text -> CheckedBase32.read(text).isEmpty());
  }

  @Test
  void refusesCharactersOutsideTheAlphabet() {
    assertThat(List.of("", "I", "0U", "00-", "0é"))
        .allMatch(text -> CheckedBase32.read(text).isEmpty());
  }

  @Test
  void refusesASecondSpellingOfTheSameBytes() {
    // one byte takes two characters, of which the lowest two bits are unused
    List<String> spellings = new ArrayList<>();
    for (int number = 0; number < 32 * 32 * 32; number++) {
      spellings.add(
          String.valueOf(
              new char[] {
                ALPHABET.charAt(number / (32 * 32)),
                ALPHABET.charAt(number / 32 % 32),
                ALPHABET.charAt(number % 32)
              }));
    }

    assertThat(spellings.stream().filter(text -> CheckedBase32.read(text).isPresent()))
        .hasSize(256);
  }
}
