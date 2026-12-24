package micropolisj.presentation.client.mod;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.junit.jupiter.api.Test;

class ModManifestReaderTest {

  private static final ModId WATER = new ModId("water-pack");

  @Test
  void readsTheMembersEveryManifestHas() {
    assertThat(ManifestText.read(ManifestText.VALID).getValue())
        .contains(
            new ModManifest(
                1,
                new ModId("night-city"),
                LocalizedText.ofEnglish("Night City"),
                "1.2.0",
                List.of("Ada"),
                "CC-BY-4.0",
                LocalizedText.ofEnglish("Darker pictures"),
                "",
                "*",
                List.of(),
                List.of(),
                List.of()));
  }

  @Test
  void findsNoProblemInAValidManifest() {
    assertThat(ManifestText.read(ManifestText.VALID).getProblems()).isEmpty();
  }

  @Test
  void readsTheHomepage() {
    assertThat(added("\"homepage\": \"https://example.org\"", ModManifest::homepage))
        .isEqualTo("https://example.org");
  }

  @Test
  void readsTheVersionsOfTheGame() {
    assertThat(added("\"gameVersion\": \">=3.11 <4\"", ModManifest::gameVersion))
        .isEqualTo(">=3.11 <4");
  }

  @Test
  void readsADependencyWithItsVersions() {
    assertThat(
            added(
                "\"dependencies\": [{\"id\": \"water-pack\", \"version\": \">=2\"}]",
                ModManifest::dependencies))
        .containsExactly(new ModRelation(WATER, ">=2"));
  }

  @Test
  void aConflictWithoutVersionsMeansAllOfThem() {
    assertThat(added("\"conflicts\": [{\"id\": \"water-pack\"}]", ModManifest::conflicts))
        .containsExactly(new ModRelation(WATER, ModManifest.ANY_VERSION));
  }

  @Test
  void readsTheModsToLoadBefore() {
    assertThat(added("\"loadAfter\": [\"water-pack\"]", ModManifest::loadAfter))
        .containsExactly(WATER);
  }

  @Test
  void readsANameInSeveralLanguages() {
    String json =
        ManifestText.replacing(
            "\"Night City\"", "{\"en\": \"Night City\", \"de\": \"Stadt bei Nacht\"}");
    assertThat(ManifestText.read(json).getValue().orElseThrow().name())
        .isEqualTo(LocalizedText.byLanguage(Map.of("en", "Night City", "de", "Stadt bei Nacht")));
  }

  @Test
  void aManifestWithAnUnknownMemberIsStillValid() {
    assertThat(ManifestText.read(ManifestText.with("\"settings\": {\"a\": [1]}")).getValue())
        .isPresent();
  }

  private static <T> T added(String members, Function<ModManifest, T> member) {
    return member.apply(ManifestText.read(ManifestText.with(members)).getValue().orElseThrow());
  }
}
