package micropolisj.playtest;

import micropolisj.engine.map.MapState;
import org.jspecify.annotations.Nullable;

/** Takes a picture; every member has a default. */
record ScreenshotCommand(
    @Nullable PictureView view,
    @Nullable Integer x,
    @Nullable Integer y,
    @Nullable Integer width,
    @Nullable Integer height,
    @Nullable Integer zoom,
    @Nullable MapState overlay,
    @Nullable String finding)
    implements Command<PictureOutcome> {

  @Override
  public PictureOutcome execute(Playing playing) throws CommandException {
    return playing.pictures().take(this);
  }
}
