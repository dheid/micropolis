package micropolisj.presentation.compose.tutorial

import java.util.Random
import micropolisj.gameplay.City
import micropolisj.gameplay.setting.GameMode
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.client.tutorial.Lesson
import micropolisj.presentation.client.tutorial.LessonAccounts
import micropolisj.presentation.client.tutorial.LessonCity
import micropolisj.presentation.client.tutorial.LessonStep
import micropolisj.presentation.client.tutorial.StepCondition
import micropolisj.presentation.client.tutorial.Tutorial

/** A tutorial in a modern city, with a lesson of three steps that the test completes itself. */
internal class LessonFixture(private val tool: MicropolisTool? = MicropolisTool.ROADS) {
  private val city = City(Random(1)).also { it.settings.setMode(GameMode.MODERN) }
  private val done = mutableSetOf<Int>()
  val tutorial: Tutorial = Tutorial()

  /** Starts the lesson. */
  fun start(): LessonFixture {
    tutorial.start(
      Lesson("lesson", (1..3).map { step(it) }),
      LessonCity(
        city.cityMap,
        city.zoneQuery,
        city.population,
        { city.budget.totalFunds },
        { city.simulation.time().cityTime },
        { city.settings.options },
        city.cityEvents,
        city.mapSource.overlays(),
        LessonAccounts(city.budgetNumbers, city.budget, city.budget.loan),
      ),
    )
    return this
  }

  /** The player does what the step of that number asks for. */
  fun complete(number: Int) {
    done.add(number)
    tutorial.cityChanged()
  }

  private fun step(number: Int) =
    LessonStep("step$number", tool, StepCondition { number in done }, emptyList())
}
