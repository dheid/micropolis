package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.Stream;
import micropolisj.presentation.client.maplook.FlowLines;
import micropolisj.presentation.client.maplook.TrafficFlow;
import micropolisj.presentation.client.maplook.light.CloudDrift;
import micropolisj.presentation.client.maplook.light.PowerOnFlicker;
import micropolisj.presentation.client.maplook.light.WaterMirror;
import micropolisj.presentation.client.maplook.motion.FireLight;
import micropolisj.presentation.client.maplook.motion.RadiationGlow;
import micropolisj.presentation.client.maplook.terrain.FrameBlend;
import micropolisj.presentation.client.maplook.terrain.WaterDepth;
import micropolisj.presentation.client.minimap.MiniMapPulse;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/** Every ambient effect asks for frames on the shared beat. */
class EffectRatesTest {
  static Stream<Integer> rates() {
    return Stream.of(
        FlowLines.FLOW_FRAMES_PER_SECOND,
        TrafficFlow.TRAFFIC_FRAMES_PER_SECOND,
        HeatHaze.HAZE_FRAMES_PER_SECOND,
        MiniMapLook.SHIMMER_FRAMES_PER_SECOND,
        PreviewGlow.FRAMES_PER_SECOND,
        CloudDrift.CLOUD_FRAMES_PER_SECOND,
        PowerOnFlicker.FRAMES_PER_SECOND,
        WaterMirror.MIRROR_FRAMES_PER_SECOND,
        FireLight.GLOW_FRAMES_PER_SECOND,
        RadiationGlow.GLOW_FRAMES_PER_SECOND,
        FrameBlend.BLEND_FRAMES_PER_SECOND,
        WaterDepth.GLITTER_FRAMES_PER_SECOND,
        MiniMapPulse.PULSE_FRAMES_PER_SECOND);
  }

  @ParameterizedTest
  @MethodSource("rates")
  void fitsTheBeat(int framesPerSecond) {
    assertThat(EffectBeat.fits(framesPerSecond)).isTrue();
  }
}
