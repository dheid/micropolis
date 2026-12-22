package micropolisj.presentation.playtest;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.City;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.playtest.picture.Film;
import micropolisj.presentation.playtest.picture.FilmRequest;
import micropolisj.presentation.playtest.picture.FilmStudio;

/** A studio that gives one frame of one byte for every animation and remembers what it was told. */
final class FakeStudio implements FilmStudio, Film {

  @Getter(AccessLevel.PACKAGE)
  private final List<FilmRequest> requests = new ArrayList<>();

  @Getter(AccessLevel.PACKAGE)
  private final List<MicropolisTool> tools = new ArrayList<>();

  @Getter(AccessLevel.PACKAGE)
  private boolean closed;

  @Override
  public Film open(City city, FilmRequest request) {
    requests.add(request);
    return this;
  }

  @Override
  public void animated(Consumer<byte[]> frames) {
    frames.accept(new byte[1]);
  }

  @Override
  public void built(MicropolisTool tool, CityRect area) {
    tools.add(tool);
  }

  @Override
  public void close() {
    closed = true;
  }
}
