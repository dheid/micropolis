// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.census;

import java.util.List;
import java.util.function.Predicate;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.event.MicropolisMessage;
import org.jspecify.annotations.Nullable;

/** A piece of advice the player can get, each in its own week of a cycle of 64 weeks. */
record Advice(int week, MicropolisMessage message, Predicate<Situation> condition) {

  private static final int CYCLE = 64;

  private static final List<Advice> ALL =
      List.of(
          new Advice(
              1,
              MicropolisMessage.NEED_RES,
              s -> s.zoneCount() / 4 >= s.census().get(CensusCounter.RESIDENTIAL_ZONE)),
          new Advice(
              5,
              MicropolisMessage.NEED_COM,
              s -> s.zoneCount() / 8 >= s.census().get(CensusCounter.COMMERCIAL_ZONE)),
          new Advice(
              10,
              MicropolisMessage.NEED_IND,
              s -> s.zoneCount() / 8 >= s.census().get(CensusCounter.INDUSTRIAL_ZONE)),
          new Advice(
              14,
              MicropolisMessage.NEED_ROADS,
              s -> s.zoneCount() > 10 && s.zoneCount() * 2 > s.connectionCount()),
          new Advice(
              18,
              MicropolisMessage.NEED_RAILS,
              s ->
                  !s.lacksStations()
                      && s.zoneCount() > 50
                      && s.zoneCount() > s.census().get(CensusCounter.RAIL)),
          // once in the cycle of 64 weeks, so at most once a year
          new Advice(19, MicropolisMessage.NEED_STATIONS, Situation::lacksStations),
          new Advice(
              22,
              MicropolisMessage.NEED_POWER,
              s ->
                  s.zoneCount() > 10
                      && s.hasNo(
                          CensusCounter.NUCLEAR_PLANT,
                          CensusCounter.COAL_PLANT,
                          CensusCounter.WIND_PLANT,
                          CensusCounter.SOLAR_PLANT)),
          new Advice(26, MicropolisMessage.NEED_STADIUM, s -> s.demand().isResCap()),
          new Advice(28, MicropolisMessage.NEED_SEAPORT, s -> s.demand().isIndCap()),
          new Advice(30, MicropolisMessage.NEED_AIRPORT, s -> s.demand().isComCap()),
          new Advice(32, MicropolisMessage.BLACKOUTS, Situation::isBlackout),
          modern(33, MicropolisMessage.POWER_RESERVE_LOW, Situation::isPowerReserveLow),
          new Advice(35, MicropolisMessage.HIGH_POLLUTION, Situation::isPolluted),
          modern(36, MicropolisMessage.POLLUTION_RISING, Situation::isPollutionRising),
          new Advice(42, MicropolisMessage.HIGH_CRIME, Situation::isCrimeRidden),
          modern(43, MicropolisMessage.CRIME_RISING, Situation::isCrimeRising),
          new Advice(
              45,
              MicropolisMessage.NEED_FIRESTATION,
              s -> s.city().totalPop() > 60 && s.hasNo(CensusCounter.FIRE_STATION)),
          new Advice(
              48,
              MicropolisMessage.NEED_POLICE,
              s -> s.city().totalPop() > 60 && s.hasNo(CensusCounter.POLICE_STATION)),
          new Advice(51, MicropolisMessage.HIGH_TAXES, Situation::isOvertaxed),
          modern(52, MicropolisMessage.FUNDS_RUNNING_LOW, Situation::isFundsRunningLow),
          new Advice(
              54,
              MicropolisMessage.ROADS_NEED_FUNDING,
              s -> s.budget().getRoadEffect() < 20 && s.census().get(CensusCounter.ROAD) > 30),
          new Advice(
              57,
              MicropolisMessage.FIRE_NEED_FUNDING,
              s -> s.budget().getFireEffect() < 700 && s.city().totalPop() > 20),
          new Advice(
              60,
              MicropolisMessage.POLICE_NEED_FUNDING,
              s -> s.budget().getPoliceEffect() < 700 && s.city().totalPop() > 20),
          new Advice(63, MicropolisMessage.HIGH_TRAFFIC, Situation::isCongested));

  /** Advice the original does not give, so only the modern mode gets it. */
  private static Advice modern(
      int week, MicropolisMessage message, Predicate<Situation> condition) {
    return new Advice(
        week, message, situation -> situation.isModern() && condition.test(situation));
  }

  static @Nullable Advice ofCityTime(int cityTime) {
    for (Advice advice : ALL) {
      if (advice.week == cityTime % CYCLE) {
        return advice;
      }
    }
    return null;
  }

  boolean applies(Situation situation) {
    return condition.test(situation);
  }
}
