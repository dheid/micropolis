package micropolisj.presentation.client.newcity;

import java.time.Instant;

/**
 * A city the player played recently: the [path] of its file, its [name] and when the file was last
 * [saved].
 *
 * @param path the path of the city file, to open it again
 * @param name the name of the city, taken from its file
 * @param saved when the file was last written
 */
public record RecentCity(String path, String name, Instant saved) {}
