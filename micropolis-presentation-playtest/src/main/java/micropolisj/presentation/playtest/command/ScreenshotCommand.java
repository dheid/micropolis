package micropolisj.presentation.playtest.command;

import java.util.Locale;
import micropolisj.foundation.map.MapState;
import micropolisj.presentation.playtest.answer.PictureOutcome;
import micropolisj.presentation.playtest.picture.PictureView;
import micropolisj.presentation.playtest.protocol.CommandException;
import org.jspecify.annotations.Nullable;

/** Takes a picture; every member has a default. */
public record ScreenshotCommand(
    @Nullable PictureView view,
    @Nullable Integer x,
    @Nullable Integer y,
    @Nullable Integer width,
    @Nullable Integer height,
    @Nullable Integer zoom,
    @Nullable MapState overlay,
    @Nullable String finding,
    @Nullable Locale locale)
    implements Command<PictureOutcome> {

  @Override
  public PictureOutcome execute(Playing playing) throws CommandException {
    return playing.pictures().take(this);
  }
}
