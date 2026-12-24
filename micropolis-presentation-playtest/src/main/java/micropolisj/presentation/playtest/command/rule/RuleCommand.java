package micropolisj.presentation.playtest.command.rule;

import com.fasterxml.jackson.annotation.JsonProperty;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.presentation.playtest.answer.rule.RuleChange;
import micropolisj.presentation.playtest.command.Command;
import micropolisj.presentation.playtest.command.Playing;
import micropolisj.presentation.playtest.protocol.CommandException;

/** Switches one rule of the modern mode on or off. */
public record RuleCommand(
    @JsonProperty(required = true) CityRule rule, @JsonProperty(required = true) boolean enabled)
    implements Command<RuleChange> {

  @Override
  public RuleChange execute(Playing playing) throws CommandException {
    return playing.options().switchRule(rule, enabled);
  }
}
