import java.math.BigDecimal
import org.gradle.api.provider.Property

/** The coverage gate of a module, set in its `build.gradle.kts` (#722, #774). */
interface CoverageGate {
  val minimumLineCoverage: Property<BigDecimal>
}
