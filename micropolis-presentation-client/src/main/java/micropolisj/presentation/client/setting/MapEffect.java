package micropolisj.presentation.client.setting;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * The optional effects of the large and the small map in the modern mode, each with a switch of its
 * own in the settings. The key names the stored preference and the texts of the switch ({@code
 * settings.effect.<key>}). A new effect appends one constant here, one branch in {@code
 * CityMapState.show} and its texts (docs/EXTENDING.md).
 */
@Getter
@RequiredArgsConstructor
public enum MapEffect {
  /** The night look (#1096). */
  NIGHT_LOOK("night_look", GpuUse.IMPROVES, /* animates= */ false),
  /** Shadows under ships, planes and helicopters (#1097); a GPU blurs them. */
  SPRITE_SHADOWS("sprite_shadows", GpuUse.IMPROVES, /* animates= */ false),
  /** Sprites glide between simulation steps (#1099). */
  SMOOTH_SPRITES("smooth_sprites", GpuUse.NOT_USED, /* animates= */ true),
  /** The haze of the pollution (#1100); a GPU draws clouds. */
  SMOG("smog", GpuUse.IMPROVES, /* animates= */ false),
  /** Open water glints and swells (#1104). */
  WATER_SHIMMER("water_shimmer", GpuUse.REQUIRED, /* animates= */ true),
  /** The tilt-shift look (#1101). */
  TILT_SHIFT("tilt_shift", GpuUse.REQUIRED, /* animates= */ false),
  /** Bright pixels bloom (#1102). */
  GLOW("glow", GpuUse.REQUIRED, /* animates= */ false),
  /** A shock wave around an explosion (#1103). */
  SHOCK_WAVES("shock_waves", GpuUse.REQUIRED, /* animates= */ true),
  /** Blended overlay sections of the mini map (#1105). */
  SMOOTH_OVERLAYS("smooth_overlays", GpuUse.NOT_USED, /* animates= */ false),
  /** Fireworks at a new city class (#263). */
  FIREWORKS("fireworks", GpuUse.REQUIRED, /* animates= */ true),
  /** Churning flood water (#440). */
  FLOOD_ANIMATION("flood_animation", GpuUse.REQUIRED, /* animates= */ true),
  /** Small cars on the roads (#1229). */
  DRIVING_CARS("driving_cars", GpuUse.REQUIRED, /* animates= */ true),
  /** Drifting brightness and hue of the ground (#1243). */
  GROUND_VARIATION("ground_variation", GpuUse.REQUIRED, /* animates= */ false),
  /** Wandering borders of land, woods and water (#1246). */
  SOFT_BORDERS("soft_borders", GpuUse.REQUIRED, /* animates= */ false),
  /** Flying sprites grow with their height (#1247). */
  SPRITE_HEIGHT_SCALE("sprite_height_scale", GpuUse.REQUIRED, /* animates= */ false),
  /** Smoke from chimneys (#1211). */
  CHIMNEY_SMOKE("chimney_smoke", GpuUse.REQUIRED, /* animates= */ true),
  /** Trees sway in the wind (#1212). */
  SWAYING_TREES("swaying_trees", GpuUse.REQUIRED, /* animates= */ true),
  /** Fires glow and throw sparks (#1220). */
  FIRE_LIGHT("fire_light", GpuUse.REQUIRED, /* animates= */ true),
  /** The light follows the city time (#1204). */
  DAY_LIGHT("day_light", GpuUse.REQUIRED, /* animates= */ false),
  /** Wakes, trails and dust behind sprites (#1214). */
  SPRITE_TRAILS("sprite_trails", GpuUse.REQUIRED, /* animates= */ true),
  /** Street lamps and floodlights (#1205). */
  NIGHT_LIGHTS("night_lights", GpuUse.REQUIRED, /* animates= */ false),
  /** The lights of the night mirrored in the water (#1245); the ripple stops, the image stays. */
  WATER_MIRROR("water_mirror", GpuUse.REQUIRED, /* animates= */ false),
  /** Flocks of birds and camera flashes in the stadium (#1215). */
  WILDLIFE("wildlife", GpuUse.REQUIRED, /* animates= */ true),
  /** Foam on the water along the shores (#1213); it stands still at half strength. */
  SURF("surf", GpuUse.REQUIRED, /* animates= */ false),
  /** A puff of dust and a small bounce when something is built or bulldozed (#1216). */
  BUILD_FEEDBACK("build_feedback", GpuUse.REQUIRED, /* animates= */ true),
  /** Little sparkles rise when a zone grows, a gray puff when it declines (#1217). */
  GROWTH_SPARKLES("growth_sparkles", GpuUse.REQUIRED, /* animates= */ true),
  /** Tall buildings throw soft shadows onto their neighbors (#1208). */
  BUILDING_SHADOWS("building_shadows", GpuUse.REQUIRED, /* animates= */ false),
  /** The tornado whirls debris, the monster stirs the ground and radioactive tiles glow (#1222). */
  DISASTER_EFFECTS("disaster_effects", GpuUse.REQUIRED, /* animates= */ true),
  /** A soft shade at the foot of buildings and along the shores (#1241). */
  CONTACT_SHADOWS("contact_shadows", GpuUse.REQUIRED, /* animates= */ false),
  /** The tool preview glows and pulses; it stands still at full strength (#1218). */
  PREVIEW_GLOW("preview_glow", GpuUse.REQUIRED, /* animates= */ false),
  /** Water darkens away from the shore and glitters in the sun by day (#1244). */
  WATER_DEPTH("water_depth", GpuUse.REQUIRED, /* animates= */ true),
  /**
   * The view glides when the player zooms or scrolls with the keys (#1219). It follows the input of
   * the player, so it is no effect that runs by itself ({@code animates} is false), and it stops
   * with reduced motion by itself.
   */
  VIEW_GLIDE("view_glide", GpuUse.REQUIRED, /* animates= */ false),
  /** Soft shadows of clouds drift slowly over the map by day (#1207). */
  CLOUD_SHADOWS("cloud_shadows", GpuUse.REQUIRED, /* animates= */ true),
  /** The zoomed-out map is averaged over the pixels it covers instead of shimmering (#1239). */
  CALM_ZOOM_OUT("calm_zoom_out", GpuUse.REQUIRED, /* animates= */ false),
  /** Smoke, fire and the fountain blend from image to image instead of jumping (#1240). */
  BLENDED_ANIMATIONS("blended_animations", GpuUse.REQUIRED, /* animates= */ true),
  /**
   * The windows of a building without power stay dark at night and flicker on when power arrives
   * (#1206). The blackout stays visible with reduced motion, only the flicker is left out, so
   * {@code animates} is false and the map checks the motion itself.
   */
  DARK_WITHOUT_POWER("dark_without_power", GpuUse.REQUIRED, /* animates= */ false),
  /**
   * A shader draws the small map: sharp at every size, lit like the large map, with a glowing frame
   * of the view, a faint shimmer of the water and a pulsing ring around a disaster (#1235). The
   * small map checks the motion itself, so {@code animates} is false: the sharp, lit picture stays
   * while the game is paused.
   */
  GPU_MINI_MAP("gpu_mini_map", GpuUse.REQUIRED, /* animates= */ false),
  /**
   * The air above fires and power plants shimmers: the picture behind it wobbles faintly (#1221).
   */
  HEAT_HAZE("heat_haze", GpuUse.REQUIRED, /* animates= */ true),
  /**
   * The colors of the map follow the mood of the city: a little more vivid and warm when it
   * thrives, paler and cooler in a crisis, with a soft vignette (#1209). The map eases the change
   * itself and shows the new look at once while nothing moves, so {@code animates} is false.
   */
  MOOD_COLORS("mood_colors", GpuUse.REQUIRED, /* animates= */ false),
  /**
   * A thin haze and a few clouds lie over the map when it is zoomed far out (#1210). The clouds
   * drift with the clouds of the cloud shadows and stand still with reduced motion, so {@code
   * animates} is false: the layer stays, only its drift stops.
   */
  HIGH_CLOUDS("high_clouds", GpuUse.REQUIRED, /* animates= */ false);

  /** The night look is a fixed tint of the whole city, so it is off until the player wants it. */
  private static final Set<MapEffect> OFF_BY_DEFAULT = EnumSet.of(NIGHT_LOOK);

  /**
   * The night look and the change of the time of day change how the whole city looks, so no quality
   * preset decides on them.
   */
  private static final Set<MapEffect> NO_PRESET = EnumSet.of(NIGHT_LOOK, DAY_LIGHT);

  private final String key;
  private final GpuUse gpuUse;
  private final boolean animates;

  /** The effects that are on until the player switches them off. */
  public static Set<MapEffect> onByDefault() {
    return Arrays.stream(values())
        .filter(MapEffect::isOnByDefault)
        .collect(Collectors.toUnmodifiableSet());
  }

  /**
   * Whether the effect is on until the player switches it off: every effect in the modern mode,
   * except the ones named in {@link #OFF_BY_DEFAULT}. A new constant is on without further code.
   */
  public boolean isOnByDefault() {
    return !OFF_BY_DEFAULT.contains(this);
  }

  /**
   * Whether a quality preset decides on the effect: every effect that is on by default, but the
   * ones that change the look of the whole city, which stay as the player set them.
   */
  public boolean isPreset() {
    return isOnByDefault() && !NO_PRESET.contains(this);
  }

  /** The key of the text that names the switch of the effect. */
  public String textKey() {
    return "settings.effect." + key;
  }
}
