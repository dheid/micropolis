package micropolisj.presentation.compose.rules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import micropolisj.gameplay.setting.CityRule
import micropolisj.presentation.client.rules.RuleGroup
import micropolisj.presentation.client.rules.RuleSection
import micropolisj.presentation.client.rules.RuleTexts
import micropolisj.presentation.client.rules.RulesModel
import micropolisj.presentation.client.rules.RulesView
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.focus.buttonFocusRing
import micropolisj.presentation.compose.formatGuiText
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.settings.FilterField
import micropolisj.presentation.compose.settings.ScrollingList
import micropolisj.presentation.compose.settings.SectionList
import micropolisj.presentation.compose.settings.SwitchRow
import micropolisj.presentation.compose.settings.startDivider
import micropolisj.presentation.compose.sound.clicking
import micropolisj.presentation.compose.theme.MicropolisTheme

// the dialog keeps one size whatever group is chosen or searched: the search over the whole width,
// the list of the groups beside the rules, and a list of the rules with room for eight of them
private val GROUP_LIST_WIDTH = 200.dp
private val RULES_WIDTH = 700.dp
private val LIST_HEIGHT = 400.dp
private val BUTTON_HEIGHT = 32.dp
private val BUTTON_PADDING = PaddingValues(horizontal = 12.dp, vertical = 4.dp)

/**
 * The rules of the modern mode: a search over all of them at the top, the [RuleGroup]s in a list at
 * the left and the rules of the chosen group, or the hits of the search, at the right, each a
 * switch with a hint. It edits a copy of [rules]; nothing leaves it until the player chooses Save,
 * which hands the edited rules to [onSave] and then calls [onCancel] to close the dialog, as Cancel
 * and Escape do. Escape first clears the search. The dialog keeps its size, so that it does not
 * jump while the player moves between the groups or types.
 */
@Composable
public fun RulesContent(
  rules: Set<CityRule>,
  onSave: (Set<CityRule>) -> Unit,
  onCancel: () -> Unit,
) {
  val locale = LocalGuiLocale.current
  val model = remember {
    RulesModel(rules, RuleTexts { formatGuiText(locale, it, emptyArray()) }, locale)
  }
  var view by remember { mutableStateOf(model.view()) }
  val change = { edit: RulesModel.() -> Unit ->
    model.edit()
    view = model.view()
  }
  // the labels are read outside the lambdas, so that these capture them: the Compose compiler
  // would otherwise keep a lambda without captures in a static field (ArchitectureTest)
  val cancel = guiText("settings.cancel")
  val save = guiText("settings.save")
  val allRulesOff = guiText("rules.all_rules_off")
  val allRulesOn = guiText("rules.all_rules_on")
  // Escape first clears the search, then it closes the dialog
  val escape = {
    if (view.searching()) {
      change { setQuery("") }
    } else {
      onCancel()
    }
  }
  CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
    DialogButtons(
      primary =
        DialogAction(save) {
          onSave(model.rules())
          onCancel()
        },
      cancel = DialogAction(cancel, onCancel),
      onEscape = escape,
      secondary =
        listOf(
          DialogAction(allRulesOff) { change { turnAllOff() } },
          DialogAction(allRulesOn) { change { turnAllOn() } },
        ),
    ) {
      Column(Modifier.width(GROUP_LIST_WIDTH + RULES_WIDTH)) {
        FilterField(
          view.query(),
          placeholder = guiText("rules.search"),
          clear = guiText("rules.search_clear"),
          label = null,
        ) {
          change { setQuery(it) }
        }
        Row(Modifier.padding(top = MicropolisTheme.spacing.m)) {
          GroupList(view, change)
          RuleList(view, change)
        }
      }
    }
  }
}

/** The groups at the left; none is marked while the search shows the hits of all of them. */
@Composable
private fun GroupList(view: RulesView, change: (RulesModel.() -> Unit) -> Unit) {
  val groups = RuleGroup.entries
  Box(Modifier.width(GROUP_LIST_WIDTH)) {
    SectionList(
      guiText("rules.groups"),
      groups.map { guiText(it.textKey) },
      if (view.searching()) null else view.chosenGroup().ordinal,
    ) {
      change { chooseGroup(groups[it]) }
    }
  }
}

/** The heading with the buttons for all shown rules, and the list of the rules. */
@Composable
private fun RuleList(view: RulesView, change: (RulesModel.() -> Unit) -> Unit) {
  Column(
    Modifier.width(RULES_WIDTH).startDivider().padding(start = MicropolisTheme.spacing.l),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
  ) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
      Text(
        if (view.searching()) guiText("rules.found", view.shownCount())
        else guiText(view.chosenGroup().textKey),
        Modifier.weight(1f).semantics { heading() },
        style = MicropolisTheme.type.heading,
      )
      val off = guiText("rules.all_off")
      val on = guiText("rules.all_on")
      SmallButton(off) { change { turnShownOff() } }
      Spacer(Modifier.width(MicropolisTheme.spacing.s))
      SmallButton(on) { change { turnShownOn() } }
    }
    ScrollingList(Modifier.height(LIST_HEIGHT), "rules") {
      view.sections().forEach { section -> Section(section, view, change) }
    }
  }
}

/** The rules of a section; the name of the group stands above them while the search shows hits. */
@Composable
private fun Section(
  section: RuleSection,
  view: RulesView,
  change: (RulesModel.() -> Unit) -> Unit,
) {
  if (view.searching()) {
    Text(
      guiText(section.group().textKey),
      Modifier.padding(top = MicropolisTheme.spacing.s).semantics { heading() },
      style = MicropolisTheme.type.label,
      fontWeight = FontWeight.SemiBold,
      color = MaterialTheme.colorScheme.primary,
    )
  }
  section.rules().forEach { rule ->
    SwitchRow(RuleTexts.titleKey(rule), view.on().contains(rule), RuleTexts.hintKey(rule)) {
      change { switchRule(rule, it) }
    }
  }
}

@Composable
private fun SmallButton(label: String, onClick: () -> Unit) {
  OutlinedButton(
    clicking(onClick),
    Modifier.buttonFocusRing().height(BUTTON_HEIGHT),
    shape = MicropolisTheme.shapes.button,
    colors =
      ButtonDefaults.outlinedButtonColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        contentColor = MaterialTheme.colorScheme.onSurface,
      ),
    contentPadding = BUTTON_PADDING,
  ) {
    Text(label, style = MicropolisTheme.type.label)
  }
}
