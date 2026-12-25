package micropolisj.presentation.playtest.verify;

import static java.nio.charset.StandardCharsets.US_ASCII;

import java.io.IOException;
import java.io.InputStream;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.security.PrivateKey;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.function.UnaryOperator;
import micropolisj.presentation.client.score.online.ListKeys;
import micropolisj.presentation.playtest.protocol.CommandException;
import org.jspecify.annotations.Nullable;
import tools.jackson.core.JacksonException;

/**
 * Entry point of the building of the online lists: takes in the verdicts and requests for removal
 * and writes the changed lists, signed, and the new file of all entries. It opens no connection.
 * {@code docs/HIGHSCORES.md} describes the files, the arguments and the exit codes.
 */
public final class BuildLists {

  private static final Logger LOG = System.getLogger(BuildLists.class.getName());

  /** Everything is written. */
  private static final int DONE = 0;

  /** The arguments, a folder, the key or the entries cannot be used; nothing is written. */
  private static final int FAILED = 1;

  private static final String KEY_VARIABLE = "MICROPOLIS_SCORE_KEY";

  /** A key file is some hundred bytes. */
  private static final int MAX_KEY_BYTES = 4096;

  private BuildLists() {}

  public static void main(String[] args) {
    System.setProperty("java.awt.headless", "true");
    Locale.setDefault(Locale.US);
    System.exit(run(args, System::getenv, Clock.systemUTC()));
  }

  static int run(String[] args, UnaryOperator<@Nullable String> environment, Clock clock) {
    try {
      build(BuildOptions.parse(args), key(environment), clock.instant());
      return DONE;
    } catch (NoSuchFileException e) {
      LOG.log(Level.ERROR, "No such file or folder: " + e.getFile());
      return FAILED;
    } catch (JacksonException | IllegalArgumentException e) {
      // the message could repeat the content, which names players
      LOG.log(Level.ERROR, "The file of all entries or the key is damaged");
      return FAILED;
    } catch (CommandException | IOException e) {
      LOG.log(Level.ERROR, "The lists cannot be built: " + e.getMessage());
      return FAILED;
    }
  }

  private static void build(BuildOptions options, PrivateKey key, Instant now) throws IOException {
    CheckerState state = options.state();
    BuildOutput output = options.output();
    LocalDate today = LocalDate.ofInstant(now, ZoneOffset.UTC);
    Intake intake = new Intake(state, today);
    intake.take(options.arrivals());
    Publication publication =
        Publication.between(
            state.published(),
            new ListBuilder().build(intake.entries(), intake.statuses()),
            now.truncatedTo(ChronoUnit.SECONDS),
            key);
    List<String> done = intake.done();
    output.write(
        publication,
        done,
        new CheckerState(intake.entries(), intake.statuses(), publication.maybePublished()),
        new CheckerState(intake.entries(), intake.statuses(), publication.published()));
    LOG.log(
        Level.INFO,
        "Lists written: "
            + publication.files().size()
            + ", removed: "
            + publication.removed().size()
            + ", finished: "
            + done.size());
  }

  private static PrivateKey key(UnaryOperator<@Nullable String> environment)
      throws CommandException, IOException {
    String file = environment.apply(KEY_VARIABLE);
    if (file == null) {
      throw new CommandException("name the file of the private key in " + KEY_VARIABLE);
    }
    try (InputStream in = Files.newInputStream(Path.of(file))) {
      return ListKeys.privateKey(new String(in.readNBytes(MAX_KEY_BYTES), US_ASCII));
    }
  }
}
