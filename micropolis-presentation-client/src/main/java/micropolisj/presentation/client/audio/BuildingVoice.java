package micropolisj.presentation.client.audio;

import java.util.List;
import micropolisj.foundation.audio.SoundFamily;
import micropolisj.foundation.map.TileConstants;
import org.jspecify.annotations.Nullable;

/**
 * The kinds of places that answer a query, each with the sound of its usual answer and, for some,
 * one of a joke.
 */
enum BuildingVoice {
  LAND("land", "cow"),
  /** Water, parks and fountains: where the duck lives. */
  WATER("water", "duck-sneeze"),
  WOODS("woods", null),
  FIRE("fire", null),
  ROAD("road", null),
  POWER("power", null),
  RAIL("rail", null),
  HOME("home", "shower-song"),
  SHOP("shop", "spring"),
  FACTORY("factory", "hiccup"),
  SEAPORT("seaport", null),
  AIRPORT("airport", null),
  COAL("coal", null),
  FIRE_STATION("fire-station", "cat"),
  POLICE("police", "snoring"),
  STADIUM("stadium", null),
  /** The power plant and the land it leaves radioactive. */
  NUCLEAR("nuclear", "squeaky-toy"),
  HOSPITAL("hospital", null),
  CHURCH("church", "bell-bonk"),
  WIND_TURBINE("wind-turbine", null),
  SOLAR("solar", null),
  MUSEUM("museum", null),
  STAGE("stage", null),
  CITY_HALL("city-hall", "toy-trumpet"),
  TRAIN_STATION("train-station", null),
  /** No place: a bird over it. */
  BIRD("bird", null);

  /** By the number of the name of a tile in the query, {@code zone.N} of the status messages. */
  private static final List<BuildingVoice> BY_DESCRIPTION =
      List.of(
          LAND,
          WATER,
          WOODS,
          LAND,
          WATER,
          NUCLEAR,
          FIRE,
          ROAD,
          POWER,
          RAIL,
          HOME,
          SHOP,
          FACTORY,
          SEAPORT,
          AIRPORT,
          COAL,
          FIRE_STATION,
          POLICE,
          STADIUM,
          NUCLEAR,
          ROAD,
          AIRPORT,
          WATER,
          LAND,
          STADIUM,
          LAND,
          NUCLEAR,
          LAND,
          HOSPITAL,
          CHURCH,
          WATER,
          COAL,
          WIND_TURBINE,
          SOLAR,
          MUSEUM,
          STAGE,
          WATER,
          CITY_HALL,
          TRAIN_STATION,
          ROAD,
          MUSEUM,
          WATER,
          MUSEUM,
          MUSEUM,
          MUSEUM);

  // the query names these only with a rule of the modern mode, so their tiles are told apart here
  private static final int NINE_TILE_REACH = 4;
  private static final int PARK_TILES = 4;
  private static final int FIRST_COAL_SMOKE = 916;
  private static final int LAST_COAL_SMOKE = 931;

  private final String answerName;
  private final @Nullable String jokeName;

  BuildingVoice(String answerName, @Nullable String jokeName) {
    this.answerName = "voice-" + answerName;
    this.jokeName = jokeName == null ? null : "joke-" + jokeName;
  }

  /** The voice of what stands on the tile with that number. */
  static BuildingVoice onTile(int tile) {
    if (Math.abs(tile - TileConstants.HOSPITAL) <= NINE_TILE_REACH) {
      return HOSPITAL;
    }
    if (Math.abs(tile - TileConstants.CHURCH) <= NINE_TILE_REACH) {
      return CHURCH;
    }
    if (tile >= TileConstants.WOODS2 && tile < TileConstants.WOODS2 + PARK_TILES) {
      return WATER;
    }
    if (tile >= FIRST_COAL_SMOKE && tile <= LAST_COAL_SMOKE) {
      return COAL;
    }
    int description = TileConstants.getDescriptionNumber(tile);
    return description >= 0 && description < BY_DESCRIPTION.size()
        ? BY_DESCRIPTION.get(description)
        : LAND;
  }

  NamedSound answer() {
    return new NamedSound(answerName, SoundFamily.BUILDING);
  }

  @Nullable NamedSound joke() {
    return jokeName == null ? null : new NamedSound(jokeName, SoundFamily.BUILDING);
  }
}
