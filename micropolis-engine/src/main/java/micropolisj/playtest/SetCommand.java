package micropolisj.playtest;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Switches an option. */
record SetCommand(
    @JsonProperty(required = true) CityOption option,
    @JsonProperty(required = true) boolean enabled)
    implements Command<SettingChange> {

  @Override
  public SettingChange execute(Playing playing) throws CommandException {
    return playing.options().set(option, enabled);
  }
}
