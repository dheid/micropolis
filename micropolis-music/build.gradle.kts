// The music of the game, apart from the client that plays it: with its files in the client, each
// edit of a client class packed more than 400 MB of MP3 again (docs/BUILD.md). It has no code, so
// it needs none of the checks of the other modules, only the formatting of SOURCES.md.
plugins {
  `java-library`
  id("micropolis.formatting")
}

// the player JAR accepts only modules for its Java version
tasks.compileJava { options.release = 21 }

// MP3 files are compressed already
tasks.jar { entryCompression = ZipEntryCompression.STORED }
