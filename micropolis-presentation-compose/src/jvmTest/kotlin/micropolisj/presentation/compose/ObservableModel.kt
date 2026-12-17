package micropolisj.presentation.compose

/** A model like the Java ones: a value, listeners that subscribe and unsubscribe, an event. */
class ObservableModel(var value: Int) {
  private val listeners: MutableList<() -> Unit> = mutableListOf()

  val listenerCount: Int
    get() = listeners.size

  fun subscribe(listener: () -> Unit) {
    listeners.add(listener)
  }

  fun unsubscribe(listener: () -> Unit) {
    listeners.remove(listener)
  }

  fun change(newValue: Int) {
    value = newValue
    listeners.toList().forEach { it() }
  }
}
