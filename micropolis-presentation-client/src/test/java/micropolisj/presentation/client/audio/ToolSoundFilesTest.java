package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ToolSoundFilesTest {

  @ParameterizedTest
  @EnumSource(MicropolisTool.class)
  void shipsAFileForEveryTool(MicropolisTool tool) {
    assertThat(ToolSoundFiles.find(tool, SoundSet.classic())).isPresent();
  }

  @Test
  void playsTheSoundOfTheOriginalForTheCoalPowerPlant() {
    assertThat(
            ToolSoundFiles.find(MicropolisTool.POWERPLANT, SoundSet.classic())
                .orElseThrow()
                .getPath())
        .endsWith("/sounds/tool-coal.wav");
  }

  @Test
  void playsTheSoundOfTheOriginalForRoads() {
    assertThat(
            ToolSoundFiles.find(MicropolisTool.ROADS, SoundSet.classic()).orElseThrow().getPath())
        .endsWith("/sounds/tool-road.wav");
  }
}
