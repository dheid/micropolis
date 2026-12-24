package micropolisj.presentation.client.ambience;

import java.util.Optional;
import java.util.Set;
import java.util.random.RandomGenerator;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.foundation.view.SpriteView;

/**
 * What moves through the view or close by: trains, aircraft and the helicopter, and the sirens of
 * the fire engines and the police where they are needed.
 */
@RequiredArgsConstructor
final class Vehicles implements AmbienceSource {
  private static final SingleSound TRAIN = SingleSound.carrying("train-pass", 10);
  private static final SingleSound TRAIN_HORN = SingleSound.carrying("train-horn", 45);
  private static final SingleSound TAKE_OFF = SingleSound.carrying("jet-takeoff", 20);
  private static final SingleSound LANDING = SingleSound.carrying("jet-landing", 45);
  private static final SingleSound FIRE_ENGINE = SingleSound.carrying("siren-fire", 25);
  private static final SingleSound POLICE_CAR = SingleSound.carrying("siren-police", 60);

  private static final double ROTOR_LEVEL = 0.8;
  private static final int SPRITE_UNITS_PER_TILE = 16;

  /** How many tiles beyond the edge of the view a vehicle is still heard. */
  private static final int REACH_TILES = 6;

  /** The first of the images of a plane that takes off. */
  private static final int TAKE_OFF_FRAME = 9;

  /** The average crime of the view, of 250, from which on the police is on its way. */
  private static final float HIGH_CRIME = 100;

  private static final Set<TileGroup> FIRES = Set.of(TileGroup.FIRE);
  private static final Set<TileGroup> ROADS =
      Set.of(TileGroup.QUIET_ROAD, TileGroup.LIGHT_TRAFFIC, TileGroup.DENSE_TRAFFIC);

  private final RandomGenerator random;

  @Override
  public void addTo(AmbienceMix mix, AmbienceMoment moment) {
    for (SpriteView sprite : moment.map().sprites().get()) {
      if (sprite.isVisible() && isInReach(placeOf(sprite), moment.survey().getView())) {
        addSprite(mix, moment, sprite);
      }
    }
    ViewSurvey survey = moment.survey();
    if (survey.share(FIRES) > 0) {
      mix.single(FIRE_ENGINE, () -> survey.anyPlace(moment.map().tiles(), FIRES, random));
    }
    if (survey.average(moment.map().overlays().crime()) >= HIGH_CRIME) {
      mix.single(POLICE_CAR, () -> survey.anyPlace(moment.map().tiles(), ROADS, random));
    }
  }

  private static void addSprite(AmbienceMix mix, AmbienceMoment moment, SpriteView sprite) {
    Optional<CityLocation> place = Optional.of(placeOf(sprite));
    switch (sprite.getKind()) {
      case TRA -> {
        mix.single(TRAIN, () -> place);
        mix.single(TRAIN_HORN, () -> place);
      }
      case AIR -> mix.single(sprite.getFrame() >= TAKE_OFF_FRAME ? TAKE_OFF : LANDING, () -> place);
      case COP -> mix.loop("rotor", ROTOR_LEVEL * moment.zoom().getDistricts());
      default -> {
        // ships have the horn of the city, and the others the sounds of their disaster
      }
    }
  }

  private static CityLocation placeOf(SpriteView sprite) {
    return new CityLocation(
        Math.floorDiv(sprite.getX(), SPRITE_UNITS_PER_TILE),
        Math.floorDiv(sprite.getY(), SPRITE_UNITS_PER_TILE));
  }

  private static boolean isInReach(CityLocation place, CityRect view) {
    return place.getX() >= view.getX() - REACH_TILES
        && place.getY() >= view.getY() - REACH_TILES
        && place.getX() < view.getX() + view.getWidth() + REACH_TILES
        && place.getY() < view.getY() + view.getHeight() + REACH_TILES;
  }
}
