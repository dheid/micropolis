package micropolisj.gameplay.replay;

import java.util.List;
import micropolisj.gameplay.move.LoggedMove;
import micropolisj.gameplay.move.PlayerMove;

/** The moves of a record that are still to be made, each with the frame it was made in. */
final class MoveQueue {

  private final List<LoggedMove> moves;
  private final long framesAfter;
  private int next;

  /** The frame of the move taken last. */
  private long lastFrame;

  MoveQueue(RunRecord record) {
    moves = record.moves();
    framesAfter = record.framesAfter();
  }

  boolean hasNext() {
    return next < moves.size();
  }

  long nextFrame() {
    return lastFrame + moves.get(next).framesSince();
  }

  /** The next move, without taking it. */
  PlayerMove peek() {
    return moves.get(next).move();
  }

  PlayerMove take() {
    lastFrame = nextFrame();
    PlayerMove move = moves.get(next).move();
    next++;
    return move;
  }

  /** The frame the record ends with, once all moves are taken. */
  long endFrame() {
    return lastFrame + framesAfter;
  }
}
