package micropolisj.presentation.client.mod;

import org.jspecify.annotations.Nullable;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.BeanProperty;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.deser.std.StdDeserializer;

/** Reads the value as Jackson always does and remembers the line of its first token. */
final class LocatedDeserializer extends StdDeserializer<Located<?>> {

  private final @Nullable JavaType valueType;

  /** For Jackson, which asks {@link #createContextual} for the one that knows the type. */
  LocatedDeserializer() {
    this(null);
  }

  private LocatedDeserializer(@Nullable JavaType valueType) {
    super(Located.class);
    this.valueType = valueType;
  }

  @Override
  public ValueDeserializer<?> createContextual(
      DeserializationContext context, @Nullable BeanProperty property) {
    return new LocatedDeserializer(context.getContextualType().containedType(0));
  }

  @Override
  public Located<?> deserialize(JsonParser parser, DeserializationContext context) {
    int line = parser.currentTokenLocation().getLineNr();
    return new Located<>(context.readValue(parser, valueType), line);
  }
}
