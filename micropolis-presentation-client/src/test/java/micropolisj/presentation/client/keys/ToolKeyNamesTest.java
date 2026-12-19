package micropolisj.presentation.client.keys;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ToolKeyNamesTest {
  @ParameterizedTest
  @CsvSource({"BULLDOZER, B", "ROADS, R", "WIRE, P", "RAIL, T", "QUERY, Q"})
  void namesTheHoldKeyOfATool(MicropolisTool tool, String key) {
    assertThat(ToolKeys.keyOf(tool)).contains(key);
  }

  @Test
  void aToolWithoutAKeyHasNone() {
    assertThat(ToolKeys.keyOf(MicropolisTool.RESIDENTIAL)).isEmpty();
  }
}
