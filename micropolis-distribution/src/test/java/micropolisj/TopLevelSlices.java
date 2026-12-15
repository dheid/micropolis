package micropolisj;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.library.dependencies.SliceAssignment;
import com.tngtech.archunit.library.dependencies.SliceIdentifier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * One slice per top-level package of the game for the cycle check. The presentation package only
 * groups modules, so each of its subpackages is a slice of its own.
 */
final class TopLevelSlices implements SliceAssignment {

  private static final Pattern SLICE =
      Pattern.compile("micropolisj\\.(presentation\\.\\w+|\\w+)(\\..*)?");

  @Override
  public SliceIdentifier getIdentifierOf(JavaClass javaClass) {
    Matcher matcher = SLICE.matcher(javaClass.getPackageName());
    return matcher.matches() ? SliceIdentifier.of(matcher.group(1)) : SliceIdentifier.ignore();
  }

  @Override
  public String getDescription() {
    return "top-level packages";
  }
}
