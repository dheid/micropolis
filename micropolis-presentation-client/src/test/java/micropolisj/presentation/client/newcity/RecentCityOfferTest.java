package micropolisj.presentation.client.newcity;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

final class RecentCityOfferTest {
  private static final String KOBE = "/cities/Kobe.cty";
  private static final Instant MONDAY = Instant.parse("2026-12-14T10:00:00Z");

  private static CityFileTimes savedFiles(String... paths) {
    Map<Path, Instant> times =
        Arrays.stream(paths).collect(Collectors.toMap(Path::of, path -> MONDAY));
    return path -> Optional.ofNullable(times.get(path));
  }

  @Test
  void namesACityByItsFile() {
    List<RecentCity> offer = RecentCityOffer.recentCities(List.of(KOBE), savedFiles(KOBE));

    assertThat(offer).extracting(RecentCity::name).containsExactly("Kobe");
  }

  @Test
  void givesTheTimeTheFileWasSaved() {
    List<RecentCity> offer = RecentCityOffer.recentCities(List.of(KOBE), savedFiles(KOBE));

    assertThat(offer).extracting(RecentCity::saved).containsExactly(MONDAY);
  }

  @Test
  void keepsTheOrderOfTheRecentCities() {
    List<RecentCity> offer =
        RecentCityOffer.recentCities(List.of("/b.cty", "/a.cty"), savedFiles("/a.cty", "/b.cty"));

    assertThat(offer).extracting(RecentCity::name).containsExactly("b", "a");
  }

  @Test
  void dropsCitiesWhoseFileIsGone() {
    List<RecentCity> offer =
        RecentCityOffer.recentCities(List.of("/gone.cty", "/here.cty"), savedFiles("/here.cty"));

    assertThat(offer).extracting(RecentCity::name).containsExactly("here");
  }

  @Test
  void offersAtMostFiveCities() {
    List<String> paths = List.of("/1.cty", "/2.cty", "/3.cty", "/4.cty", "/5.cty", "/6.cty");

    List<RecentCity> offer =
        RecentCityOffer.recentCities(paths, savedFiles(paths.toArray(String[]::new)));

    assertThat(offer).hasSize(5);
  }

  @Test
  void keepsThePathToOpen() {
    List<RecentCity> offer = RecentCityOffer.recentCities(List.of(KOBE), savedFiles(KOBE));

    assertThat(offer).extracting(RecentCity::path).containsExactly(KOBE);
  }
}
