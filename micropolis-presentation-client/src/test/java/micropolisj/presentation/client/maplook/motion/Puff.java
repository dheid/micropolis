package micropolisj.presentation.client.maplook.motion;

/** One particle as the front end gets it. */
record Puff(float x, float y, float size, int argb) {

  int alpha() {
    return argb >>> 24;
  }
}
