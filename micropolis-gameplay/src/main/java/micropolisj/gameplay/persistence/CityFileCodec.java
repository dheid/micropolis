// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.persistence;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.LOMASK;
import static micropolisj.foundation.map.TileConstants.NUMBER_MASK;
import static micropolisj.foundation.map.TileConstants.isAnimated;
import static micropolisj.foundation.map.TileConstants.isCombustible;
import static micropolisj.foundation.map.TileConstants.isConductive;
import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Arrays;
import java.util.Set;
import micropolisj.gameplay.economy.LoanBalance;
import micropolisj.gameplay.economy.TaxYear;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Speed;
import micropolisj.gameplay.statistics.History;

/** The binary layout of city files, documented in docs/SAVE_FORMAT.md. */
public final class CityFileCodec {
  /** The file name extension of city files (docs/SAVE_FORMAT.md). */
  public static final String EXTENSION = "cty";

  /** The bytes of the block of miscellaneous values that {@link #writeRecord} writes. */
  static final int RECORD_LENGTH = 240;

  private static final int HISTORY_LENGTH = 240;
  private static final double PERCENT_SCALE = 65_536.0;
  private static final int ZONE_BIT = 1024;
  private static final int ANIMATION_BIT = 2048;
  private static final int BULLDOZABLE_BIT = 4096;
  private static final int BURNABLE_BIT = 8192;
  private static final int CONDUCTIVE_BIT = 16_384;
  private static final int SYNTHESIZED_BITS =
      ZONE_BIT | ANIMATION_BIT | BULLDOZABLE_BIT | BURNABLE_BIT | CONDUCTIVE_BIT;

  private CityFileCodec() {}

  public static void readHistory(History history, DataInput in) throws IOException {
    for (int[] values : arrays(history)) {
      for (int i = 0; i < HISTORY_LENGTH; i++) {
        values[i] = in.readShort();
      }
    }
  }

  public static void writeHistory(History history, DataOutput out) throws IOException {
    for (int[] values : arrays(history)) {
      for (int i = 0; i < HISTORY_LENGTH; i++) {
        out.writeShort(values[i]);
      }
    }
  }

  private static int[][] arrays(History history) {
    return new int[][] {
      history.getRes(), history.getCom(), history.getInd(),
      history.getCrime(), history.getPollution(), history.getMoney()
    };
  }

  public static CityRecord readRecord(DataInput in) throws IOException {
    skip(in, 2); // [0] ignored, [1] externalMarket
    int resPop = in.readShort(); // [2-4] populations
    int comPop = in.readShort();
    int indPop = in.readShort();
    int resValve = in.readShort(); // [5-7] valves
    int comValve = in.readShort();
    int indValve = in.readShort();
    int cityTime = in.readInt(); // [8-9] city time
    int crimeRamp = in.readShort(); // [10]
    int polluteRamp = in.readShort();
    int landValueAverage = in.readShort(); // [12]
    int crimeAverage = in.readShort();
    int pollutionAverage = in.readShort(); // [14]
    int gameLevel = in.readShort();
    int cityClass = in.readShort(); // [16]
    int cityScore = in.readShort();
    skip(in, 32); // [18-49]
    int totalFunds = in.readInt(); // [50-51]
    boolean autoBulldoze = in.readShort() != 0; // [52]
    boolean autoBudget = in.readShort() != 0;
    boolean autoGo = in.readShort() != 0; // [54]
    skip(in, 1); // userSoundOn, not kept in the file by this edition
    int cityTax = in.readShort(); // [56]
    int speed = in.readShort();
    double policePercent = in.readInt() / PERCENT_SCALE; // [58-59]
    double firePercent = in.readInt() / PERCENT_SCALE; // [60-61]
    double roadPercent = in.readInt() / PERCENT_SCALE; // [62-63]
    skip(in, 56); // [64-119]

    Speed[] speeds = Speed.values();
    return new CityRecord(
        resPop,
        comPop,
        indPop,
        resValve,
        comValve,
        indValve,
        cityTime,
        crimeRamp,
        polluteRamp,
        landValueAverage,
        crimeAverage,
        pollutionAverage,
        gameLevel,
        cityClass,
        cityScore,
        totalFunds,
        autoBulldoze,
        autoBudget,
        autoGo,
        cityTax,
        speed >= 0 && speed < speeds.length ? speeds[speed] : Speed.NORMAL,
        policePercent,
        firePercent,
        roadPercent,
        TaxYear.unbooked(cityTax),
        /* scenario= */ null,
        /* chronicle= */ null,
        // a file without the section of the mode gets the look of the default mode, but keeps the
        // rules of the original, so that its simulation does not change
        GameMode.DEFAULT,
        Set.of(),
        LoanBalance.NONE,
        ClassicHeader.NONE);
  }

  public static void writeRecord(CityRecord city, DataOutput out) throws IOException {
    zeros(out, 2);
    out.writeShort(city.resPop());
    out.writeShort(city.comPop());
    out.writeShort(city.indPop());
    out.writeShort(city.resValve());
    out.writeShort(city.comValve());
    out.writeShort(city.indValve());
    out.writeInt(city.cityTime()); // [8]
    out.writeShort(city.crimeRamp());
    out.writeShort(city.polluteRamp());
    out.writeShort(city.landValueAverage()); // [12]
    out.writeShort(city.crimeAverage());
    out.writeShort(city.pollutionAverage());
    out.writeShort(city.gameLevel());
    out.writeShort(city.cityClass()); // [16]
    out.writeShort(city.cityScore());
    zeros(out, 32); // [18-49]
    out.writeInt(city.totalFunds()); // [50]
    out.writeShort(city.autoBulldoze() ? 1 : 0);
    out.writeShort(city.autoBudget() ? 1 : 0);
    out.writeShort(city.autoGo() ? 1 : 0); // [54]
    out.writeShort(1); // userSoundOn
    out.writeShort(city.cityTax());
    out.writeShort(Arrays.asList(Speed.values()).indexOf(city.simSpeed()));
    out.writeInt((int) (city.policePercent() * PERCENT_SCALE)); // [58]
    out.writeInt((int) (city.firePercent() * PERCENT_SCALE));
    out.writeInt((int) (city.roadPercent() * PERCENT_SCALE));
    zeros(out, 56); // [64-119]
  }

  /** Reads the tiles, which are stored by columns, without the bits of the classic game. */
  public static void readMap(char[][] map, DataInput in) throws IOException {
    for (int x = 0; x < map[0].length; x++) {
      for (char[] row : map) {
        row[x] = (char) (in.readShort() & ~SYNTHESIZED_BITS);
      }
    }
  }

  /** Writes the tiles with the bits that the classic game expects. */
  public static void writeMap(char[][] map, Dozeable dozeable, DataOutput out) throws IOException {
    for (int x = 0; x < map[0].length; x++) {
      for (int y = 0; y < map.length; y++) {
        int tile = map[y][x];
        // the layout has no room for a number above LOMASK, which would leak into the flag bits
        boolean fits = (tile & NUMBER_MASK) <= LOMASK;
        out.writeShort(withClassicBits(fits ? tile : DIRT, fits && dozeable.test(x, y)));
      }
    }
  }

  private static int withClassicBits(int tile, boolean dozeable) {
    int number = tile & LOMASK;
    return tile
        | (isConductive(number) ? CONDUCTIVE_BIT : 0)
        | (isCombustible(number) ? BURNABLE_BIT : 0)
        | (dozeable ? BULLDOZABLE_BIT : 0)
        | (isAnimated(number) ? ANIMATION_BIT : 0)
        | (isZoneCenter(number) ? ZONE_BIT : 0);
  }

  private static void skip(DataInput in, int shorts) throws IOException {
    for (int i = 0; i < shorts; i++) {
      in.readShort();
    }
  }

  private static void zeros(DataOutput out, int shorts) throws IOException {
    for (int i = 0; i < shorts; i++) {
      out.writeShort(0);
    }
  }
}
