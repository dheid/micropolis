package micropolisj.presentation.client.score.recording;

import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import org.jspecify.annotations.Nullable;

/** Notes how many moves the log held when a disaster began. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class LogSizeAtDisaster implements CityListener {
  private final MoveRecorder recorder;

  @Getter(AccessLevel.PACKAGE)
  private final List<Integer> sizes = new ArrayList<>();

  @Override
  public void disasterStarting() {
    sizes.add(recorder.getLog().map(log -> log.getMoves().size()).orElse(0));
  }

  @Override
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    // only disasters count
  }

  @Override
  public void citySound(Sound sound, CityLocation loc) {
    // only disasters count
  }

  @Override
  public void fundsChanged() {
    // only disasters count
  }

  @Override
  public void optionsChanged() {
    // only disasters count
  }
}
