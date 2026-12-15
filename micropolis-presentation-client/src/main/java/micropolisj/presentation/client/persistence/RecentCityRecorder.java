package micropolisj.presentation.client.persistence;

/** Remembers the cities the player opened or saved, so that they show up in the menu. */
public interface RecentCityRecorder {

  void remember(String path);

  void forget(String path);
}
