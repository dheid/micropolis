// The city simulation. It needs nothing but the Java base module, so it runs without a display.
module micropolis.engine {
  requires static lombok;
  requires static org.jspecify;

  exports micropolisj.engine;
}
