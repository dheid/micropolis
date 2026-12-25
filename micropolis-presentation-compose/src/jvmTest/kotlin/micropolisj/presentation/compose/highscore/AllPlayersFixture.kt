package micropolisj.presentation.compose.highscore

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import java.security.SecureRandom
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Optional
import java.util.Random
import java.util.function.Consumer
import micropolisj.presentation.client.score.LocalScores
import micropolisj.presentation.client.score.RunFacts
import micropolisj.presentation.client.score.ScoreCategory
import micropolisj.presentation.client.score.comparing.OnlineModel
import micropolisj.presentation.client.score.comparing.OnlineSetting
import micropolisj.presentation.client.score.comparing.OnlineSources
import micropolisj.presentation.client.score.online.ListRow
import micropolisj.presentation.client.score.online.ListedName
import micropolisj.presentation.client.score.online.Platform
import micropolisj.presentation.client.score.profile.GroupCode
import micropolisj.presentation.client.score.profile.ScoreProfile
import micropolisj.presentation.client.score.reading.BoardRequest
import micropolisj.presentation.client.score.reading.BoardView
import micropolisj.presentation.client.score.reading.ListProblem
import micropolisj.presentation.client.score.reading.ListReader
import micropolisj.presentation.client.score.reading.OnlineRow
import micropolisj.presentation.client.score.reading.OwnStanding
import micropolisj.presentation.client.score.reading.RowKind
import micropolisj.presentation.client.setting.FakePreferenceStore

internal val NOW: Instant = Instant.parse("2027-01-06T15:30:00Z")

/** Notes what is asked and answers when the test says so. */
internal class FakeLists : ListReader {
  val requests = mutableListOf<BoardRequest>()
  val ends = mutableListOf<String>()
  private var listener: Consumer<BoardView>? = null

  override fun show(request: BoardRequest, listener: Consumer<BoardView>) {
    requests.add(request)
    this.listener = listener
  }

  override fun drop() {
    ends.add("drop")
  }

  override fun close() {
    ends.add("close")
  }

  fun answer(view: BoardView) {
    listener!!.accept(view)
  }
}

/** The online lists as the window has them, with fakes around them. */
internal class AllPlayers(var on: Boolean = true) {
  val lists = FakeLists()
  private val scores =
    LocalScores().also { it.add(result(board(ScoreCategory.AFTER_10_YEARS), OWN_RUN, 500)) }

  private val preferences = FakePreferenceStore()
  val profile = ScoreProfile(preferences, Random(1))

  val model =
    OnlineModel(
      OnlineSources(
        lists,
        object : OnlineSetting {
          override fun isOn() = on

          override fun switchOn() {
            on = true
          }
        },
        preferences,
        profile,
        { Optional.of(scores) },
        Clock.fixed(NOW, ZoneOffset.UTC),
        { GroupCode.create(SecureRandom()) },
      )
    )
}

internal fun listRow(rank: Int, value: Int): ListRow =
  ListRow(
    rank,
    "00000000-0000-4000-8000-${rank.toString().padStart(12, '0')}",
    ListedName(1, 2, 1000 + rank),
    value,
    LocalDate.of(2027, 1, 4),
    Platform.ANDROID,
    "DE",
    "3.12.0",
    RunFacts(12_000, 640, 55, 3000, 0, 7, 2, true, "TRAFFIC", emptySet(), "3.11.0"),
  )

private fun entry(rank: Int, value: Int) = OnlineRow(RowKind.ENTRY, rank, listRow(rank, value))

internal fun gap() = OnlineRow(RowKind.GAP, null, null)

private fun listOf(count: Int, own: OwnStanding?, rows: List<OnlineRow>) =
  BoardView(true, false, null, NOW, NOW, count, rows, own)

/** A list with the own result in the middle. */
internal fun withOwnRow(): BoardView =
  listOf(
    16_240,
    OwnStanding(500, 812, 16_240, 5, 1200, true),
    kotlin.collections.listOf(
      entry(1, 9000),
      entry(2, 8000),
      entry(3, 7000),
      gap(),
      entry(810, 520),
      entry(811, 510),
      OnlineRow(RowKind.OWN, 812, listRow(812, 500)),
      entry(813, 490),
      entry(814, 480),
    ),
  )

/** A list the own result was never sent to. */
internal fun withoutPublication(): BoardView =
  listOf(
    40,
    OwnStanding(500, 30, 41, 74, 11, false),
    kotlin.collections.listOf(
      entry(1, 900),
      gap(),
      entry(29, 511),
      OnlineRow(RowKind.OWN, null, null),
      entry(30, 490),
    ),
  )

internal fun nobody(): BoardView = listOf(0, null, emptyList())

internal fun offline(): BoardView =
  BoardView(
    true,
    false,
    ListProblem.OFFLINE,
    NOW,
    NOW,
    16_240,
    withOwnRow().rows(),
    withOwnRow().own(),
  )

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.showBothViews(
  players: AllPlayers,
  onGroup: () -> Unit = {},
  onClose: () -> Unit = {},
) {
  setContent {
    HighscoreScreen(
      highscores(result(board(ScoreCategory.AFTER_10_YEARS), OWN_RUN, 500)),
      KEEPS,
      online = players.model,
      group = onGroup,
      onClose = onClose,
    )
  }
}

/** Opens the view of all players and lets the list arrive. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.showAllPlayers(players: AllPlayers, list: BoardView? = null) {
  showBothViews(players)
  onNodeWithText("All Players").performClick()
  list?.let { runOnIdle { players.lists.answer(it) } }
  waitForIdle()
}
