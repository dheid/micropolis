import java.io.IOException;
import java.io.InputStream;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.util.Random;
import micropolisj.gameplay.City;

/**
 * Plays a sample city without a window and prints the CPU time of one simulation step of the
 * engine, the best of some rounds, each with a fresh copy of the city. Thread CPU time, because
 * the wall clock also counts what else the machine does; see docs/PERFORMANCE.md.
 *
 * <pre>java -cp build/libs/micropolis-VERSION.jar tools/StepProbe.java [city [steps [rounds]]]</pre>
 */
public class StepProbe {
  private static final String SAMPLE_CITY = "haight";
  private static final int STEPS = 20_000;
  private static final int ROUNDS = 10;
  private static final double NANOS_PER_MICRO = 1000;

  public static void main(String[] args) throws IOException {
    String name = args.length > 0 ? args[0] : SAMPLE_CITY;
    int steps = args.length > 1 ? Integer.parseInt(args[1]) : STEPS;
    int rounds = args.length > 2 ? Integer.parseInt(args[2]) : ROUNDS;
    ThreadMXBean threads = ManagementFactory.getThreadMXBean();
    double best = Double.MAX_VALUE;
    for (int round = 0; round < rounds; round++) {
      City city = load(name);
      long start = threads.getCurrentThreadCpuTime();
      for (int step = 0; step < steps; step++) {
        city.getSimulation().step().animate();
      }
      double micros = (threads.getCurrentThreadCpuTime() - start) / NANOS_PER_MICRO / steps;
      best = Math.min(best, micros);
      System.out.printf("round %d: %.2f µs per step%n", round + 1, micros);
    }
    System.out.printf("%s, %d steps: best %.2f µs per step%n", name, steps, best);
  }

  // the same seed for every round, so that all of them play the same city
  private static City load(String name) throws IOException {
    City city = new City(new Random(1));
    try (InputStream source = StepProbe.class.getResourceAsStream("/cities/" + name + ".cty")) {
      if (source == null) {
        throw new IOException("No sample city " + name);
      }
      city.getStorage().open(source);
    }
    return city;
  }
}
