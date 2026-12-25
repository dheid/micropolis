package micropolisj.presentation.mcp;

import java.io.BufferedReader;
import java.io.PrintWriter;

/** The stdin/stdout pair of one {@code Playtest} process. */
record Channel(PrintWriter stdin, BufferedReader stdout) {}
