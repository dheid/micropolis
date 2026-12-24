package micropolisj.presentation.client.mod;

import tools.jackson.databind.annotation.JsonDeserialize;

/** A member this version of the game does not know: only where it is, its value is skipped. */
@JsonDeserialize(using = UnknownMemberDeserializer.class)
record UnknownMember(int line) {}
