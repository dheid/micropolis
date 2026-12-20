import java.awt.Color;
import java.awt.Desktop;
import java.awt.Dialog;
import java.awt.EventQueue;
import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Window;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.function.BooleanSupplier;
import java.util.prefs.Preferences;
import micropolisj.Micropolis;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.Speed;

/**
 * Runs the game with a sample city, puts it into one state and prints what it costs there. The
 * arguments are the state, the seconds to settle and the seconds to measure. Called by
 * {@code energy.sh}, one JVM per state, so that no state inherits work from another.
 */
public final class EnergyProbe {
  private static final String SAMPLE_CITY = "/cities/haight.cty";
  private static final Duration WINDOW_TIMEOUT = Duration.ofSeconds(90);
  private static final Duration GRACE = Duration.ofSeconds(30);
  private static final double SECONDS_PER_MINUTE = 60;

  private final State state;
  private final Duration settle;
  private final Duration measured;

  private EnergyProbe(State state, Duration settle, Duration measured) {
    this.state = state;
    this.settle = settle;
    this.measured = measured;
  }

  /** A state a player leaves the game in. */
  private enum State {
    SUPER_SLOW(Speed.SUPER_SLOW),
    SLOW(Speed.SLOW),
    NORMAL(Speed.NORMAL),
    FAST(Speed.FAST),
    SUPER_FAST(Speed.SUPER_FAST),
    PAUSED(Speed.PAUSED),
    MINIMIZED(Speed.NORMAL),
    MINIMIZED_NO_PAUSE(Speed.NORMAL),
    BACKGROUND(Speed.NORMAL),
    BACKGROUND_NO_PAUSE(Speed.NORMAL),
    COVERED(Speed.NORMAL),
    COVERED_NO_PAUSE(Speed.NORMAL),
    // without auto budget the yearly budget dialog opens by itself, and stays
    DIALOG(Speed.SUPER_FAST);

    private final Speed speed;

    State(Speed speed) {
      this.speed = speed;
    }
  }

  public static void main(String[] args) throws IOException {
    EnergyProbe probe =
        new EnergyProbe(
            State.valueOf(args[0]),
            Duration.ofSeconds(Long.parseLong(args[1])),
            Duration.ofSeconds(Long.parseLong(args[2])));
    probe.storeSettings(probe.prepareCity());
    Thread.ofPlatform().daemon().start(probe::measure);
    Thread.ofPlatform().daemon().start(probe::giveUp);
    Micropolis.main(new String[0]);
  }

  private Path prepareCity() throws IOException {
    City city = new City(new Random(1));
    try (InputStream source = EnergyProbe.class.getResourceAsStream(SAMPLE_CITY)) {
      city.getStorage().open(source);
    }
    city.getSettings().setSpeed(state.speed);
    if (city.getSettings().getOptions().autoBudget() == (state == State.DIALOG)) {
      city.getSettings().toggleAutoBudget();
    }
    Path file = Files.createTempFile("energy", ".cty");
    file.toFile().deleteOnExit();
    try (OutputStream target = Files.newOutputStream(file)) {
      city.getStorage().save(target);
    }
    return file;
  }

  private void storeSettings(Path city) {
    Preferences settings = Preferences.userRoot().node("/micropolisj/gui");
    settings.putBoolean("resume_last_city", true);
    settings.putInt("recent.cities.count", 1);
    settings.put("recent.city.0", city.toString());
    settings.putBoolean("sound", false);
    settings.putBoolean("autosave", false);
    settings.putBoolean("pause_in_background", !state.name().endsWith("_NO_PAUSE"));
  }

  private void measure() {
    try {
      Frame game = awaitGame();
      pause(Duration.ofSeconds(3));
      // not on the event thread: there, minimizing deadlocks with the AppKit thread of macOS
      enter(game);
      pause(settle);
      report(game);
      System.exit(0);
    } catch (InterruptedException | InvocationTargetException | IOException e) {
      e.printStackTrace();
      System.exit(1);
    }
  }

  /** Ends a probe that hangs, so that the states after it are still measured. */
  private void giveUp() {
    try {
      pause(WINDOW_TIMEOUT.plus(settle).plus(measured).plus(GRACE));
      System.err.println("timed out in " + state);
      Runtime.getRuntime().halt(2);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  private static Frame awaitGame() throws InterruptedException {
    long deadline = System.nanoTime() + WINDOW_TIMEOUT.toNanos();
    while (System.nanoTime() < deadline) {
      for (Window window : Window.getWindows()) {
        if (window instanceof Frame frame && frame.isShowing()) {
          return frame;
        }
      }
      Thread.sleep(200);
    }
    throw new IllegalStateException("no game window");
  }

  private void enter(Frame game) {
    if (Desktop.isDesktopSupported()
        && Desktop.getDesktop().isSupported(Desktop.Action.APP_REQUEST_FOREGROUND)) {
      Desktop.getDesktop().requestForeground(true);
    }
    game.toFront();
    game.requestFocus();
    Rectangle screen =
        GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
    switch (state) {
      case MINIMIZED, MINIMIZED_NO_PAUSE -> game.setExtendedState(Frame.ICONIFIED);
      // a small window in the corner takes the focus and leaves the game visible
      case BACKGROUND, BACKGROUND_NO_PAUSE ->
          showOther(new Rectangle(screen.x, screen.y, 200, 150));
      case COVERED, COVERED_NO_PAUSE -> showOther(screen);
      default -> {
        // the game stays in front
      }
    }
  }

  private static void showOther(Rectangle bounds) {
    Frame other = new Frame("Energy probe");
    other.setBounds(bounds);
    other.setBackground(Color.DARK_GRAY);
    other.setVisible(true);
    other.toFront();
    other.requestFocus();
  }

  /** Whether the game is still in the wanted state, which a user at the machine can change. */
  private BooleanSupplier inState(Frame game) {
    return switch (state) {
      case MINIMIZED, MINIMIZED_NO_PAUSE ->
          () -> (game.getExtendedState() & Frame.ICONIFIED) != 0;
      case BACKGROUND, BACKGROUND_NO_PAUSE, COVERED, COVERED_NO_PAUSE -> () -> !game.isFocused();
      case DIALOG ->
          () ->
              Arrays.stream(Window.getWindows())
                  .anyMatch(window -> window instanceof Dialog && window.isShowing());
      default -> game::isFocused;
    };
  }

  private void report(Frame game)
      throws IOException, InterruptedException, InvocationTargetException {
    BooleanSupplier wanted = inState(game);
    Process top = startTop();
    long energy = packageEnergy();
    Duration cpu = cpuTime();
    long start = System.nanoTime();
    int held = 0;
    for (long second = 0; second < measured.toSeconds(); second++) {
      Thread.sleep(1000);
      boolean[] now = new boolean[1];
      EventQueue.invokeAndWait(() -> now[0] = wanted.getAsBoolean());
      held += now[0] ? 1 : 0;
    }
    double seconds = (System.nanoTime() - start) / 1e9;
    double used = cpuTime().minus(cpu).toNanos() / 1e9;
    long joules = packageEnergy() - energy;
    System.out.printf(
        Locale.ROOT,
        "| %s | %.1f | %.1f | %s | %s | %d %% |%n",
        state,
        used * SECONDS_PER_MINUTE / seconds,
        100 * used / seconds,
        topColumns(top),
        energy < 0 || joules < 0 ? "-" : String.format(Locale.ROOT, "%.1f", joules / 1e6 / seconds),
        100 * held / measured.toSeconds());
  }

  private static Duration cpuTime() {
    return ProcessHandle.current().info().totalCpuDuration().orElseThrow();
  }

  /** The counter of the processor package in microjoules, -1 where it cannot be read. */
  private static long packageEnergy() {
    if (!System.getProperty("os.name").startsWith("Linux")) {
      return -1;
    }
    Path counter = Path.of("/sys/class/powercap/intel-rapl:0/energy_uj");
    try {
      return Files.isReadable(counter) ? Long.parseLong(Files.readString(counter).trim()) : -1;
    } catch (IOException e) {
      return -1;
    }
  }

  /** macOS tells context switches and energy impact of a process only through {@code top}. */
  private Process startTop() throws IOException {
    if (!System.getProperty("os.name").startsWith("Mac")) {
      return null;
    }
    return new ProcessBuilder(
            "top",
            "-l",
            "2",
            "-s",
            Long.toString(measured.toSeconds()),
            "-pid",
            Long.toString(ProcessHandle.current().pid()),
            "-stats",
            "pid,csw,power")
        .start();
  }

  /** Context switches per second and the energy impact over the measured time. */
  private String topColumns(Process top) throws IOException {
    if (top == null) {
      return "- | -";
    }
    String pid = Long.toString(ProcessHandle.current().pid());
    List<String[]> samples =
        new String(top.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
            .lines()
            .map(line -> line.trim().split("\\s+"))
            .filter(words -> words.length >= 3 && words[0].equals(pid))
            .toList();
    if (samples.size() < 2) {
      return "- | -";
    }
    // csw counts up since the start of the process, power is that of the second sample
    long switches = digits(samples.get(1)[1]) - digits(samples.get(0)[1]);
    return String.format(
        Locale.ROOT, "%.0f | %s", (double) switches / measured.toSeconds(), samples.get(1)[2]);
  }

  private static long digits(String value) {
    return Long.parseLong(value.replaceAll("\\D", ""));
  }

  private static void pause(Duration time) throws InterruptedException {
    Thread.sleep(time);
  }
}
