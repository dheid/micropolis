import java.io.IOException;
import java.io.InputStream;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.util.EnumSet;
import java.util.Random;
import java.util.Set;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;

/**
 * Plays a sample city without a window and prints the CPU time of one simulation step of the
 * engine, the best of some rounds, each with a fresh copy of the city. It measures the city twice:
 * with the classic rules and with all modern rules, because a sample city stores no mode and so
 * plays with every rule off, which would hide the cost of the modern rules. Thread CPU time,
 * because the wall clock also counts what else the machine does; see docs/PERFORMANCE.md.
 *
 * <pre>java -cp build/libs/micropolis-VERSION.jar tools/StepProbe.java
 *     [city [steps [rounds]]]</pre>
 */
public class StepProbe {
  private static final String SAMPLE_CITY = "haight";
  private static final int STEPS = 16_000;
  private static final int ROUNDS = 5;
  private static final double NANOS_PER_MICRO = 1000;
  private static final Setup CLASSIC = new Setup("classic rules", GameMode.CLASSIC, Set.of());
  private static final Setup MODERN =
      new Setup("all modern rules", GameMode.MODERN, EnumSet.allOf(CityRule.class));

  public static void main(String[] args) throws IOException {
    String name = args.length > 0 ? args[0] : SAMPLE_CITY;
    int steps = args.length > 1 ? Integer.parseInt(args[1]) : STEPS;
    int rounds = args.length > 2 ? Integer.parseInt(args[2]) : ROUNDS;
    ThreadMXBean threads = ManagementFactory.getThreadMXBean();
    measure(name, steps, rounds, CLASSIC, threads);
    measure(name, steps, rounds, MODERN, threads);
  }

  private static void measure(
      String name, int steps, int rounds, Setup setup, ThreadMXBean threads) throws IOException {
    double best = Double.MAX_VALUE;
    for (int round = 0; round < rounds; round++) {
      double micros = microsPerStep(load(name, setup), steps, threads);
      best = Math.min(best, micros);
      System.out.printf("%s, round %d: %.2f µs per step%n", setup.label(), round + 1, micros);
    }
    System.out.printf(
        "%s, %d steps, best with %s: %.2f µs per step%n",
        name, steps, setup.label(), best);
  }

  // only the steps are timed, not the loading of the city or the rules
  private static double microsPerStep(City city, int steps, ThreadMXBean threads) {
    long start = threads.getCurrentThreadCpuTime();
    for (int step = 0; step < steps; step++) {
      city.getSimulation().step().animate();
    }
    return (threads.getCurrentThreadCpuTime() - start) / NANOS_PER_MICRO / steps;
  }

  // the same seed for every round, so that all of them play the same city
  private static City load(String name, Setup setup) throws IOException {
    City city = new City(new Random(1));
    try (InputStream source = StepProbe.class.getResourceAsStream("/cities/" + name + ".cty")) {
      if (source == null) {
        throw new IOException("No sample city " + name);
      }
      city.getStorage().open(source);
    }
    setup.applyTo(city.getSettings());
    return city;
  }

  /** The game mode and the modern rules that one measurement plays the city with. */
  private record Setup(String label, GameMode mode, Set<CityRule> rules) {
    void applyTo(CitySettings settings) {
      settings.setMode(mode);
      for (CityRule rule : CityRule.values()) {
        settings.switchRule(rule, rules.contains(rule));
      }
    }
  }
}
