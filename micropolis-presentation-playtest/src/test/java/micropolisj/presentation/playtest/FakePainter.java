package micropolisj.presentation.playtest;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import micropolisj.gameplay.City;
import micropolisj.presentation.playtest.picture.CityPainter;
import micropolisj.presentation.playtest.picture.PictureRequest;

/** Remembers what it was asked to paint. */
final class FakePainter implements CityPainter {

  @Getter(AccessLevel.PACKAGE)
  private final List<PictureRequest> requests = new ArrayList<>();

  /** Whether painting fails. */
  @Setter(AccessLevel.PACKAGE)
  private boolean broken;

  @Override
  public byte[] paint(City city, PictureRequest request) throws IOException {
    if (broken) {
      throw new IOException("out of paint");
    }
    requests.add(request);
    return "picture".getBytes(UTF_8);
  }
}
