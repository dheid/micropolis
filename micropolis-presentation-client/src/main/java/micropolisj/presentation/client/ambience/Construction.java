package micropolisj.presentation.client.ambience;

import java.lang.ref.WeakReference;
import java.util.Optional;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.foundation.map.TileView;
import micropolisj.presentation.client.maplook.motion.ZoneChange;
import micropolisj.presentation.client.maplook.motion.ZoneLevels;
import org.jspecify.annotations.Nullable;

/**
 * Builders where a zone in view has just grown. It compares the tiles with those of the last
 * moment, as far as they were in view then, and holds on to no city.
 */
final class Construction implements AmbienceSource {
  private static final SingleSound HAMMERING = SingleSound.carrying("hammering", 15);
  private static final SingleSound SAW = SingleSound.closeUp("saw", 30);
  private static final SingleSound CRANE = SingleSound.carrying("crane", 45);

  private static final int NOWHERE = -1;

  /** How many looks at the view the builders are heard after a zone has grown, half a minute. */
  private static final int LOOKS_AT_A_SITE = 30_000 / Ambience.LOOK_MILLIS;

  private WeakReference<@Nullable TileView> lastTiles = new WeakReference<>(null);
  private CityRect lastView = new CityRect();
  private char[] remembered = new char[0];

  /** Where a zone has grown in view. */
  private Optional<CityLocation> site = Optional.empty();

  private int looksLeft;

  @Override
  public void addTo(AmbienceMix mix, AmbienceMoment moment) {
    followSite(moment.map().tiles(), moment.survey().getView());
    if (site.isPresent()) {
      Optional<CityLocation> place = site;
      mix.single(HAMMERING, () -> place);
      mix.single(SAW, () -> place);
      mix.single(CRANE, () -> place);
    }
  }

  /** Finds a new site, or gives up the last one when the builders are done or it left the view. */
  private void followSite(TileView tiles, CityRect view) {
    forgetOtherCity(tiles);
    looksLeft--;
    if (looksLeft <= 0) {
      site = Optional.empty();
    }
    int grown = findGrownZone(tiles, view);
    if (grown != NOWHERE) {
      site = Optional.of(new CityLocation(grown % tiles.getWidth(), grown / tiles.getWidth()));
      looksLeft = LOOKS_AT_A_SITE;
    }
    site = site.filter(place -> contains(view, place.getX(), place.getY()));
    lastView = view;
  }

  /** The place of a zone that grew since the last look, counted row by row. */
  private int findGrownZone(TileView tiles, CityRect view) {
    int grown = NOWHERE;
    int columns = tiles.getWidth();
    for (int y = view.getY(); y < view.getY() + view.getHeight(); y++) {
      for (int x = view.getX(); x < view.getX() + view.getWidth(); x++) {
        int place = y * columns + x;
        char now = tiles.getTile(x, y);
        char before = remembered[place];
        remembered[place] = now;
        if (now != before
            && contains(lastView, x, y)
            && ZoneLevels.changeBetween(before, now) == ZoneChange.GREW) {
          grown = place;
        }
      }
    }
    return grown;
  }

  private void forgetOtherCity(TileView tiles) {
    if (!lastTiles.refersTo(tiles)) {
      lastTiles = new WeakReference<>(tiles);
      site = Optional.empty();
      // of bare earth, from which nothing can grow
      remembered = new char[tiles.getWidth() * tiles.getHeight()];
    }
  }

  private static boolean contains(CityRect area, int x, int y) {
    return x >= area.getX()
        && y >= area.getY()
        && x < area.getX() + area.getWidth()
        && y < area.getY() + area.getHeight();
  }
}
