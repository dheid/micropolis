package micropolisj.gameplay.persistence;

import java.io.InputStream;

/** A city file taken apart: the header of a classic edition and the city with its sections. */
record CityFileContent(ClassicHeader header, InputStream city) {}
