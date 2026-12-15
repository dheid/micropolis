package micropolisj.playtest.command;

import micropolisj.gameplay.Disaster;
import micropolisj.playtest.answer.ActionOutcome;
import micropolisj.playtest.protocol.CommandException;

/** What the player does on the map. */
public interface PlayerActions {

  /** Uses a tool. */
  ActionOutcome tool(ToolCommand command) throws CommandException;

  /** Starts a disaster. */
  ActionOutcome disaster(Disaster disaster) throws CommandException;
}
