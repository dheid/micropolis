package micropolisj.presentation.painter;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Locale;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.budget.BudgetForm;
import micropolisj.presentation.client.evaluation.EvaluationModel;
import micropolisj.presentation.client.graph.GraphBoard;
import micropolisj.presentation.client.maplook.GraphicsSet;
import micropolisj.presentation.client.notification.MessageLog;
import micropolisj.presentation.client.query.ZoneAnswer;
import micropolisj.presentation.client.query.ZoneDistrict;
import micropolisj.presentation.client.query.ZoneQueryBoard;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.text.HousingWording;
import micropolisj.presentation.compose.picture.MapSection;
import micropolisj.presentation.compose.picture.PlaytestPictures;
import micropolisj.presentation.playtest.picture.CityPainter;
import micropolisj.presentation.playtest.picture.PictureRequest;
import micropolisj.presentation.playtest.picture.Tile;
import micropolisj.presentation.playtest.picture.TileArea;

/**
 * Paints pictures with the composables of the game, without a window or a display. The same city
 * gives the same picture on a machine; texts are in the default font of Skia, which the system
 * provides.
 */
public final class ComposeCityPainter implements CityPainter {

  @Override
  public byte[] paint(City city, PictureRequest request) {
    Locale locale = request.locale();
    // the models format numbers and dates with the default locale
    Locale before = Locale.getDefault();
    Locale.setDefault(locale);
    try {
      return draw(city, request, locale);
    } finally {
      Locale.setDefault(before);
    }
  }

  private static byte[] draw(City city, PictureRequest request, Locale locale) {
    return switch (request.view()) {
      case MAP -> map(city, request);
      case MINIMAP ->
          PlaytestPictures.miniMap(
              city.getMapSource(),
              request.overlay(),
              graphicsOf(city),
              city.getSettings().getOptions().mode(),
              city.getSettings().getOptions().has(CityRule.RAILS_COUNT_AS_ROADS));
      case BUDGET -> budget(city, locale);
      case EVALUATION -> evaluation(city, locale);
      case GRAPHS -> graphs(city, locale);
      case ZONE -> zone(city, request, locale);
      case MESSAGES -> messages(city, request, locale);
    };
  }

  private static byte[] map(City city, PictureRequest request) {
    TileArea area = request.area();
    Tile mark = request.mark();
    return PlaytestPictures.map(
        city.getMapSource(),
        new MapSection(area.x(), area.y(), area.width(), area.height(), request.tileSize()),
        mark == null ? null : new CityLocation(mark.x(), mark.y()),
        graphicsOf(city));
  }

  /** The pictures that the window shows the city with. */
  private static GraphicsSet graphicsOf(City city) {
    return city.getSettings().getOptions().mode() == GameMode.MODERN
        ? GraphicsSet.modern()
        : GraphicsSet.classic();
  }

  private static byte[] budget(City city, Locale locale) {
    BudgetForm form =
        BudgetForm.from(city.getBudget(), city.getBudgetNumbers(), city.getSettings());
    return PlaytestPictures.budget(form, locale);
  }

  private static byte[] evaluation(City city, Locale locale) {
    EvaluationModel model =
        EvaluationModel.create(city.getEvaluation(), city.getSettings(), city.getCensus());
    return PlaytestPictures.evaluation(model, city.getCityEvents(), locale);
  }

  private static byte[] graphs(City city, Locale locale) {
    GraphBoard board =
        new GraphBoard(
            city.getHistory(), city.getCityEvents(), GraphBoard.modeOf(city.getSettings()));
    board.setHousingWording(HousingWording.forCity(city::getSettings));
    try {
      return PlaytestPictures.graphs(board, locale);
    } finally {
      board.close();
    }
  }

  private static byte[] zone(City city, PictureRequest request, Locale locale) {
    Tile tile = checkNotNull(request.mark(), "no tile to explain");
    ZoneQueryBoard board = new ZoneQueryBoard();
    GameMode mode = city.getSettings().getOptions().mode();
    board.show(
        ZoneAnswer.forZone(
                tile.x(),
                tile.y(),
                city.getZoneQuery().statusAt(tile.x(), tile.y()),
                GameOptions.defaults())
            .withDistrict(ZoneDistrict.atTile(city.getMapSource(), mode, tile.x(), tile.y())));
    return PlaytestPictures.zone(
        city.getMapSource(), board, new CityLocation(tile.x(), tile.y()), locale, graphicsOf(city));
  }

  private static byte[] messages(City city, PictureRequest request, Locale locale) {
    MessageLog log = new MessageLog(HousingWording.forCity(city::getSettings));
    request.messages().forEach(message -> log.appendCityMessage(message, null));
    return PlaytestPictures.messages(log, locale);
  }
}
