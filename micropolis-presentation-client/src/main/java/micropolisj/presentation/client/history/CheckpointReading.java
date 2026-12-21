package micropolisj.presentation.client.history;

import java.io.DataInput;
import java.io.IOException;
import micropolisj.gameplay.checkpoint.CityCheckpoint;

/** How a format of the timeline file keeps its checkpoints. */
@FunctionalInterface
interface CheckpointReading {

  CityCheckpoint read(DataInput in) throws IOException;
}
