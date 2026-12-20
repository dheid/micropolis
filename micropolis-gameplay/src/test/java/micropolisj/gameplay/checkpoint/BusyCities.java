package micropolisj.gameplay.checkpoint;

import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.tool.MicropolisTool;

/** Cities in which every kind of state is in use. */
final class BusyCities {

  private BusyCities() {}

  /** A town with traffic by rail, ships, planes and a helicopter, struck by roaming disasters. */
  static City town() {
    City city = TownFixture.town(7);
    TownFixture.buildOk(city, MicropolisTool.AIRPORT, 70, 50);
    TownFixture.buildOk(city, MicropolisTool.SEAPORT, 30, 60);
    TownFixture.buildOk(city, MicropolisTool.POLICE, 45, 30);
    TownFixture.buildOk(city, MicropolisTool.FIRE, 50, 30);
    for (int x = 20; x < 60; x++) {
      TownFixture.buildOk(city, MicropolisTool.RAIL, x, 36);
    }
    return city;
  }

  static void strike(City city) {
    city.getDisasters().monster();
    city.getDisasters().tornado();
    city.getDisasters().fire();
    city.getDisasters().flood();
  }
}
