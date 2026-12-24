package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.Objects;
import java.util.stream.IntStream;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.Tiles;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Which voice the building on a tile answers with. */
class BuildingVoiceTest {
  @ParameterizedTest
  @CsvSource({
    "0, voice-land",
    "2, voice-water",
    "21, voice-woods",
    "40, voice-water",
    "44, voice-land",
    "56, voice-fire",
    "66, voice-road",
    "210, voice-power",
    "226, voice-rail",
    "244, voice-home",
    "409, voice-hospital",
    "418, voice-church",
    "427, voice-shop",
    "616, voice-factory",
    "698, voice-seaport",
    "716, voice-airport",
    "750, voice-coal",
    "765, voice-fire-station",
    "774, voice-police",
    "784, voice-stadium",
    "816, voice-nuclear",
    "840, voice-water",
    "1152, voice-museum",
    "1153, voice-water",
    "1156, voice-museum",
    "916, voice-coal",
    "952, voice-nuclear",
    "1024, voice-wind-turbine",
    "1032, voice-solar",
    "1074, voice-museum",
    "1084, voice-stage",
    "1094, voice-water",
    "1104, voice-city-hall",
    "1114, voice-train-station",
    "1120, voice-road"
  })
  void answersInTheVoiceOfWhatStandsThere(int tile, String sound) {
    assertThat(BuildingVoice.onTile(tile).answer().name()).isEqualTo(sound);
  }

  @Test
  void hasAnAnswerForEveryTileWithADescription() {
    assertThat(
            IntStream.range(0, Tiles.count())
                .filter(tile -> TileConstants.getDescriptionNumber(tile) >= 0)
                .mapToObj(tile -> BuildingVoice.onTile(tile).answer().name())
                .distinct())
        .hasSize(BuildingVoice.values().length - 1)
        .allMatch(name -> name.startsWith("voice-"));
  }

  @Test
  void hasTenJokesThatAreAllDifferent() {
    assertThat(
            Arrays.stream(BuildingVoice.values())
                .map(BuildingVoice::joke)
                .filter(Objects::nonNull)
                .map(NamedSound::name))
        .hasSize(10)
        .doesNotHaveDuplicates();
  }
}
