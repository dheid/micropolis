package micropolisj.gameplay.replay;

import com.google.common.hash.Hashing;
import java.util.List;
import micropolisj.gameplay.City;
import micropolisj.gameplay.persistence.CityFile;
import micropolisj.gameplay.persistence.CityRecord;
import micropolisj.gameplay.persistence.ClassicHeader;
import micropolisj.gameplay.tool.ToolEffect;
import micropolisj.gameplay.tool.ToolTarget;

/**
 * The form of a city that a {@link micropolisj.gameplay.move.ReloadMove} names by its hash: its
 * city file without what does not change the simulation and no record may carry. These are the
 * goals of the player, the header with a name and the run, which the replay computes itself.
 * Whoever records a run hashes this form of the city it just opened.
 */
public final class ReplayForm {

  private ReplayForm() {}

  /**
   * The SHA-256 of the city in this form, as 64 hex digits, to tell whether two cities are the
   * same.
   */
  public static String sha256Of(City city) {
    return Hashing.sha256().hashBytes(bytesOf(city)).toString();
  }

  /** The city in this form. */
  public static byte[] bytesOf(City city) {
    CityRecord values =
        city.getStorage()
            .capture()
            .withGoals(List.of())
            .withRun(null)
            .withFileHeader(ClassicHeader.NONE);
    ToolTarget target = city.getToolTarget();
    return CityFile.toBytes(
        values,
        city.getHistory(),
        city.getCityMap().getTiles(),
        (x, y) -> ToolEffect.isDozeableAt(target, x, y));
  }
}
