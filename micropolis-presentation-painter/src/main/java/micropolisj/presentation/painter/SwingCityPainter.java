package micropolisj.presentation.painter;

import com.google.common.util.concurrent.Uninterruptibles;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import micropolisj.gameplay.City;
import micropolisj.presentation.playtest.picture.CityPainter;
import micropolisj.presentation.playtest.picture.PictureRequest;
import micropolisj.subsystem.platform.InterfaceLook;

/**
 * Paints pictures with the components of the game, on their UI thread. The same city gives the same
 * picture on a machine; texts are in the Dialog font of Java, which the system provides.
 */
public final class SwingCityPainter implements CityPainter {

  @Override
  public byte[] paint(City city, PictureRequest request) throws IOException {
    FutureTask<byte[]> picture =
        new FutureTask<>(() -> {
          InterfaceLook.install();
          return png(drawLocalized(city, request));
        });
    // a warning logged while painting can ask for a picture from the UI thread itself
    if (SwingUtilities.isEventDispatchThread()) {
      picture.run();
    } else {
      SwingUtilities.invokeLater(picture);
    }
    try {
      return Uninterruptibles.getUninterruptibly(picture);
    } catch (ExecutionException e) {
      throw new IOException("cannot paint: " + e.getCause(), e);
    }
  }

  // the panels read their texts and formats from the default locale
  private static BufferedImage drawLocalized(City city, PictureRequest request) {
    Locale before = Locale.getDefault();
    Locale.setDefault(request.locale());
    try {
      return draw(city, request);
    } finally {
      Locale.setDefault(before);
    }
  }

  private static BufferedImage draw(City city, PictureRequest request) {
    return switch (request.view()) {
      case MAP -> MapPicture.paint(city.getMapSource(), request);
      case MINIMAP -> PanelPicture.miniMap(city.getMapSource(), request);
      case BUDGET ->
          PanelPicture.budget(city.getBudget(), city.getBudgetNumbers(), city.getSettings());
      case EVALUATION ->
          PanelPicture.evaluation(city.getEvaluation(), city.getSettings(), city.getCityEvents());
      case GRAPHS -> PanelPicture.graphs(city.getHistory(), city.getCityEvents());
      case ZONE -> PanelPicture.zone(city.getMapSource(), city.getZoneQuery(), request);
      case MESSAGES -> PanelPicture.messages(request);
    };
  }

  private static byte[] png(BufferedImage image) throws IOException {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    ImageIO.write(image, "png", bytes);
    return bytes.toByteArray();
  }
}
