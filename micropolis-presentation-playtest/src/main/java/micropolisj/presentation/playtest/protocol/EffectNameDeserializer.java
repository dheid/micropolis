package micropolisj.presentation.playtest.protocol;

import micropolisj.presentation.client.setting.EffectSwitch;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

/** Reads an effect of the map by the name of its constant. */
public final class EffectNameDeserializer extends ValueDeserializer<EffectSwitch> {
  @Override
  public EffectSwitch deserialize(JsonParser parser, DeserializationContext context) {
    String name = parser.getString();
    for (EffectSwitch effect : EffectSwitch.all()) {
      if (effect.name().equals(name)) {
        return effect;
      }
    }
    return (EffectSwitch)
        context.handleWeirdStringValue(EffectSwitch.class, name, "no effect of the map");
  }
}
