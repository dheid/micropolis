package micropolisj.presentation.window;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import lombok.Getter;
import lombok.Setter;
import micropolisj.gameplay.CityStorage;
import micropolisj.presentation.client.persistence.Autosave;
import micropolisj.presentation.client.persistence.AutosaveFolder;
import micropolisj.presentation.client.persistence.MutableClock;
import micropolisj.presentation.client.setting.UserSettings;

/** The autosaves of a {@link GameFixture}, written to a folder the test chooses. */
@Getter
final class AutosaveFixture {
  private final List<Runnable> writes = new ArrayList<>();
  @Setter private Path directory = Path.of("target", "no-autosaves");
  private final MutableClock clock = new MutableClock();
  private final Autosave autosave;

  AutosaveFixture(Supplier<CityStorage> city, UserSettings settings) {
    autosave =
        new Autosave(
            () -> new AutosaveFolder(directory),
            clock,
            writes::add,
            city,
            () -> settings.getOptions().autosave());
  }
}
