package micropolisj.testing;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import java.util.List;
import java.util.regex.Pattern;

/** Evaluates architecture rules against the production classes of the game on the class path. */
public final class ProductionClasses {

  /** The shared test tools, which are a JAR here and therefore not recognized as tests. */
  private static final Pattern TEST_TOOLS = Pattern.compile(".*/micropolis-testing[-/].*");

  /** The fakes a module shares with the tests of other modules, packed as test fixtures. */
  private static final Pattern TEST_FIXTURES = Pattern.compile(".*-test-fixtures\\.jar!/.*");

  /**
   * Imported once per test run. Test classes are left out, because they share the packages of the
   * classes they test and may do what production code must not.
   */
  @SuppressWarnings("PMD.LooseCoupling") // ArchUnit's import result has no interface to use
  private static final JavaClasses GAME_CLASSES =
      new ClassFileImporter()
          .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
          .withImportOption(location -> !location.matches(TEST_TOOLS))
          .withImportOption(location -> !location.matches(TEST_FIXTURES))
          .importPackages(GamePackages.GAME);

  private ProductionClasses() {}

  /**
   * Lists every violation of the rule, so that a failing test names all of them at once. A rule
   * that matches no class fails as well, because a mistyped pattern must not pass unnoticed.
   */
  public static List<String> violationsOf(ArchRule rule) {
    return rule.evaluate(GAME_CLASSES).getFailureReport().getDetails();
  }
}
