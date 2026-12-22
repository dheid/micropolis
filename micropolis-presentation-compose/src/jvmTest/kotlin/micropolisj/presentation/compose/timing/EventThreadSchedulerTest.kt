package micropolisj.presentation.compose.timing

import java.awt.EventQueue
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val PATIENCE_SECONDS = 10L

class EventThreadSchedulerTest {
  @Test
  fun `the action runs through the guard on the event thread`() {
    val thread = CompletableFuture<Boolean>()
    val scheduler = EventThreadScheduler { action ->
      action.run()
      thread.complete(EventQueue.isDispatchThread())
    }

    val task = scheduler.repeat(1) {}
    val onEventThread = thread.get(PATIENCE_SECONDS, TimeUnit.SECONDS)
    task.cancel()

    assertThat(onEventThread).isTrue()
  }
}
