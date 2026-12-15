package micropolisj.presentation.playtest.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import micropolisj.presentation.playtest.answer.CityOption;
import micropolisj.presentation.playtest.answer.SettingChange;
import micropolisj.presentation.playtest.protocol.CommandException;

/** Switches an option. */
public record SetCommand(
    @JsonProperty(required = true) CityOption option,
    @JsonProperty(required = true) boolean enabled)
    implements Command<SettingChange> {

  @Override
  public SettingChange execute(Playing playing) throws CommandException {
    return playing.options().switchOption(option, enabled);
  }
}
