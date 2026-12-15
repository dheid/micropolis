package micropolisj.presentation.window;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.PackageMatchers;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/**
 * Holds for a class that depends on a platform API directly or through other classes of the given
 * packages, so that classes which only wire platform-bound classes count as platform-bound too.
 */
final class PlatformDependency extends ArchCondition<JavaClass> {

  private final DescribedPredicate<JavaClass> platformApi;
  private final DescribedPredicate<JavaClass> intermediaries;

  PlatformDependency(Collection<String> platformPackages, Collection<String> intermediatePackages) {
    super("depend on %s directly or through classes in %s", platformPackages, intermediatePackages);
    this.platformApi = inPackages(platformPackages);
    this.intermediaries = inPackages(intermediatePackages);
  }

  @Override
  public void check(JavaClass item, ConditionEvents events) {
    boolean satisfied = findPlatformDependency(item).isPresent();
    events.add(
        new SimpleConditionEvent(
            item,
            satisfied,
            item.getName() + " uses no platform API, so it belongs in the client"));
  }

  private Optional<JavaClass> findPlatformDependency(JavaClass start) {
    Set<JavaClass> visited = new HashSet<>();
    Deque<JavaClass> pending = new ArrayDeque<>();
    pending.add(start);
    while (!pending.isEmpty()) {
      JavaClass current = pending.remove();
      if (!visited.add(current)) {
        continue;
      }
      for (Dependency dependency : current.getDirectDependenciesFromSelf()) {
        JavaClass target = dependency.getTargetClass().getBaseComponentType();
        if (platformApi.test(target)) {
          return Optional.of(target);
        }
        if (intermediaries.test(target)) {
          pending.add(target);
        }
      }
    }
    return Optional.empty();
  }

  private static DescribedPredicate<JavaClass> inPackages(Collection<String> packages) {
    PackageMatchers matchers = PackageMatchers.of(packages);
    return DescribedPredicate.describe(
        "in " + packages, javaClass -> matchers.test(javaClass.getPackageName()));
  }
}
