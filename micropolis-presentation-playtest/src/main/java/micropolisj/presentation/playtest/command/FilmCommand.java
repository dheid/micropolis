package micropolisj.presentation.playtest.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import micropolisj.gameplay.setting.Speed;
import micropolisj.presentation.client.setting.EffectSwitch;
import micropolisj.presentation.playtest.answer.FilmOutcome;
import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.protocol.EffectNameDeserializer;
import org.jspecify.annotations.Nullable;
import tools.jackson.databind.annotation.JsonDeserialize;

/**
 * Advances the city like {@link StepCommand} and films the map meanwhile. Every member but the
 * steps has a default.
 */
public record FilmCommand(
    @JsonProperty(required = true) int steps,
    @Nullable String name,
    @Nullable Integer x,
    @Nullable Integer y,
    @Nullable Integer width,
    @Nullable Integer height,
    @Nullable Integer zoom,
    @JsonDeserialize(contentUsing = EffectNameDeserializer.class)
        @Nullable Set<EffectSwitch> effects,
    @Nullable Integer fps,
    @Nullable Speed speed,
    @Nullable LocalTime time,
    @Nullable ToolCommand tool)
    implements Command<FilmOutcome> {

  // copies the effects in their own order, so that the command stays as it was read
  public FilmCommand {
    effects = effects == null ? null : Collections.unmodifiableSet(inOrder(effects));
  }

  private static Set<EffectSwitch> inOrder(Set<EffectSwitch> effects) {
    return EffectSwitch.all().stream()
        .filter(effects::contains)
        .collect(Collectors.toCollection(LinkedHashSet::new));
  }

  /**
   * The commands that change the city as this one did, when it took {@code taken} steps: a replay
   * carries them out without filming.
   */
  public List<Command<?>> replayed(int taken) {
    List<Command<?>> commands = new ArrayList<>();
    if (tool != null) {
      commands.add(tool);
    }
    commands.add(new StepCommand(taken, Set.of()));
    return commands;
  }

  @Override
  public FilmOutcome execute(Playing playing) throws CommandException {
    return playing.pictures().film(this);
  }
}
