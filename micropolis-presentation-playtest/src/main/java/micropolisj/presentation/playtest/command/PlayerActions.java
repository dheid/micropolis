package micropolisj.presentation.playtest.command;

import micropolisj.gameplay.Disaster;
import micropolisj.presentation.playtest.answer.ActionOutcome;
import micropolisj.presentation.playtest.protocol.CommandException;

/** What the player does on the map. */
public interface PlayerActions {

  /** Uses a tool. */
  ActionOutcome tool(ToolCommand command) throws CommandException;

  /** Starts a disaster. */
  ActionOutcome disaster(Disaster disaster) throws CommandException;
}
