package micropolisj.gameplay.replay;

import static com.google.common.base.Preconditions.checkArgument;

import com.google.common.collect.ImmutableList;
import java.util.List;
import micropolisj.gameplay.Disaster;
import micropolisj.gameplay.setting.Speed;
import micropolisj.gameplay.tool.MicropolisTool;

/**
 * The numbers that stand for the kinds of moves and for values without a number of their own. A
 * number is never changed or used again, and a new value is added at the end of its list.
 */
final class MoveCodes {

  /** The layout of the content. */
  static final int FORMAT = 1;

  static final int TOOL = 1;
  static final int UNDO = 2;
  static final int REDO = 3;
  static final int OPTIONS = 4;
  static final int RATES = 5;
  static final int LOAN = 6;
  static final int DISASTER = 7;
  static final int KEYWORD = 8;
  static final int CAPTURE = 9;
  static final int DISASTER_CAPTURE = 10;
  static final int RELOAD = 11;

  /** The length of a SHA-256. */
  static final int HASH_BYTES = 32;

  static final List<MicropolisTool> TOOLS =
      ImmutableList.of(
          MicropolisTool.BULLDOZER,
          MicropolisTool.WIRE,
          MicropolisTool.ROADS,
          MicropolisTool.WIDE_ROADS,
          MicropolisTool.RAIL,
          MicropolisTool.RESIDENTIAL,
          MicropolisTool.COMMERCIAL,
          MicropolisTool.INDUSTRIAL,
          MicropolisTool.FIRE,
          MicropolisTool.POLICE,
          MicropolisTool.STADIUM,
          MicropolisTool.PARK,
          MicropolisTool.SEAPORT,
          MicropolisTool.POWERPLANT,
          MicropolisTool.NUCLEAR,
          MicropolisTool.WIND,
          MicropolisTool.SOLAR,
          MicropolisTool.MUSEUM,
          MicropolisTool.STAGE,
          MicropolisTool.LARGE_PARK,
          MicropolisTool.TRAIN_STATION,
          MicropolisTool.CITY_HALL,
          MicropolisTool.LANDMARK,
          MicropolisTool.AIRPORT,
          MicropolisTool.QUERY,
          MicropolisTool.CHALK,
          MicropolisTool.ERASER);

  static final List<Speed> SPEEDS =
      ImmutableList.of(
          Speed.PAUSED, Speed.SLOW, Speed.NORMAL, Speed.FAST, Speed.SUPER_FAST, Speed.SUPER_SLOW);

  static final List<Disaster> DISASTERS =
      ImmutableList.of(
          Disaster.MONSTER,
          Disaster.FIRE,
          Disaster.FLOOD,
          Disaster.MELTDOWN,
          Disaster.TORNADO,
          Disaster.EARTHQUAKE,
          Disaster.AIR_CRASH);

  private MoveCodes() {}

  static <T> int codeOf(List<T> values, T value) {
    int code = values.indexOf(value);
    checkArgument(code >= 0, "no number for %s", value);
    return code;
  }

  static <T> T valueOf(List<T> values, int code) {
    checkArgument(code >= 0 && code < values.size(), "unknown number: %s", code);
    return values.get(code);
  }
}
