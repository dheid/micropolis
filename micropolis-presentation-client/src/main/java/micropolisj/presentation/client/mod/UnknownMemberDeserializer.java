package micropolisj.presentation.client.mod;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.deser.std.StdDeserializer;

/**
 * Skips the value of an unknown member. A handler for unknown properties would not know the line,
 * because Jackson buffers them until it has all members of a record.
 */
final class UnknownMemberDeserializer extends StdDeserializer<UnknownMember> {

  UnknownMemberDeserializer() {
    super(UnknownMember.class);
  }

  @Override
  public UnknownMember deserialize(JsonParser parser, DeserializationContext context) {
    int line = parser.currentTokenLocation().getLineNr();
    parser.skipChildren();
    return new UnknownMember(line);
  }

  @Override
  public UnknownMember getNullValue(DeserializationContext context) {
    return new UnknownMember(context.getParser().currentTokenLocation().getLineNr());
  }
}
