package micropolisj.presentation.compose

import androidx.compose.ui.ImageComposeScene

// a scene loads every font of the system, about 20 ms of CPU time, so one has to do for all tests
private val registration: Unit by lazy { ImageComposeScene(1, 1) {}.close() }

/**
 * Lets a test make pictures without a scene: Compose registers its graphics with the first scene of
 * the JVM, and a picture made before fails.
 */
internal fun registerGraphics(): Unit = registration
