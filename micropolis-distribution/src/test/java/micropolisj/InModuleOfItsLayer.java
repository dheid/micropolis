package micropolisj;

import static micropolisj.testing.GamePackages.GAME;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A class lives in the Gradle module of its layer: the module {@code micropolis-<layer>-<part>}
 * holds the package {@code micropolisj.<layer>.<part>} and its subpackages. The launcher in {@code
 * micropolisj} itself and the subsystems below the window ({@code micropolisj.subsystem}) belong to
 * the window module, the one module of the Java code of the desktop front end.
 */
final class InModuleOfItsLayer extends ArchCondition<JavaClass> {

  /**
   * The module in the location of a class, either its class directory or its JAR; the Kotlin
   * Multiplatform module adds {@code -jvm} for its JVM target.
   */
  private static final Pattern MODULE =
      Pattern.compile(
          "/micropolis-([a-z-]+?)(?:-jvm)?"
              + "(?:/build/classes/(?:java|kotlin/jvm)/main/|-\\d[^/]*\\.jar!/)");

  private static final String DESKTOP_MODULE = "presentation-window";

  private static final String SUBSYSTEM_PACKAGE = GAME + ".subsystem";

  InModuleOfItsLayer() {
    super("live in the Gradle module of their layer");
  }

  @Override
  public void check(JavaClass type, ConditionEvents events) {
    String location = type.getSource().map(source -> source.getUri().toString()).orElse("");
    Matcher module = MODULE.matcher(location);
    if (module.find()) {
      String name = module.group(1);
      if (!holds(name, type.getPackageName())) {
        String problem = " lives in micropolis-" + name + ", which holds only " + packageOf(name);
        events.add(SimpleConditionEvent.violated(type, type.getName() + problem));
      }
    } else {
      String problem = "No module found for " + type.getName() + " at " + location;
      events.add(SimpleConditionEvent.violated(type, problem));
    }
  }

  private static boolean holds(String module, String packageName) {
    if (GAME.equals(packageName) || isInside(packageName, SUBSYSTEM_PACKAGE)) {
      return DESKTOP_MODULE.equals(module);
    }
    return isInside(packageName, packageOf(module));
  }

  private static boolean isInside(String packageName, String parent) {
    return (packageName + '.').startsWith(parent + '.');
  }

  private static String packageOf(String module) {
    return GAME + '.' + module.replace('-', '.');
  }
}
