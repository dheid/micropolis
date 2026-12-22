package micropolisj.presentation.compose.timing

import java.awt.EventQueue
import java.util.concurrent.Executor
import java.util.function.Consumer
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import micropolisj.foundation.timing.ScheduledTask
import micropolisj.foundation.timing.Scheduler

/** The event thread, which Compose shares with AWT and where the game changes its city. */
private val EVENT_THREAD = Executor { EventQueue.invokeLater(it) }.asCoroutineDispatcher()

/**
 * The [Scheduler] of the running game: repeats work on the event thread at a fixed rate. A tick
 * that comes too late is not caught up, as with the Swing timers before, so that a busy event
 * thread is not flooded. Every tick runs through [guard], so that it can deal with failures.
 */
public class EventThreadScheduler(private val guard: Consumer<Runnable>) : Scheduler {
  private val scope = CoroutineScope(EVENT_THREAD)

  override fun repeat(delayMillis: Int, action: Runnable): ScheduledTask {
    val period = delayMillis.milliseconds
    val job = scope.launch {
      var next = TimeSource.Monotonic.markNow() + period
      while (isActive) {
        delay(-next.elapsedNow())
        guard.accept(action)
        next += period
        if (next.hasPassedNow()) {
          next = TimeSource.Monotonic.markNow() + period
        }
      }
    }
    return ScheduledTask { job.cancel() }
  }
}
