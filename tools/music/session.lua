-- Creates an Ardour session without its window: one MIDI track with a FluidSynth plugin per part, and the mix.
-- ardour9-lua session.lua <new folder> <soundfont> <number of parts>; session.py adds the notes afterwards.

local folder, soundfont, parts = arg[1], arg[2], tonumber(arg[3])

io.stdout:setvbuf("no")
AudioEngine:set_backend("None (Dummy)", "", "")
local session = create_session(folder, "session", 48000)
local midi_in = ARDOUR.ChanCount(ARDOUR.DataType("midi"), 1)
local stereo_out = ARDOUR.ChanCount(ARDOUR.DataType("audio"), 2)

-- Adds a plugin to a track or bus; the parameters are numbered as in the plugin.
local function add_plugin(route, position, uri, parameters)
  local plugin = ARDOUR.LuaAPI.new_plugin(session, uri, ARDOUR.PluginType.LV2, "")
  route:add_processor_by_index(plugin, position, nil, true)
  for number, value in pairs(parameters) do
    ARDOUR.LuaAPI.set_plugin_insert_param(plugin:to_insert(), number, value)
  end
  return plugin:to_insert()
end

for part = 1, parts do
  -- RouteGroup() is needed, with nil the interpreter crashes
  local track = session:new_midi_track(midi_in, stereo_out, true, ARDOUR.PluginInfo(), nil, ARDOUR.RouteGroup(), 1,
    "part" .. part, ARDOUR.PresentationInfo.max_order, ARDOUR.TrackMode.Normal, true):front()
  -- gain -10 dB; the synthesizer's own reverb and chorus are off, because all parts share the reverb of the mix
  local synth = add_plugin(track, 0, "urn:ardour:a-fluidsynth", {[0] = -10.0, [1] = 0, [6] = 0})
  assert(ARDOUR.LuaAPI.set_plugin_insert_property(synth, "urn:ardour:a-fluidsynth:sf2file", soundfont),
    "cannot load the soundfont")
end

-- A little less at 70 Hz, a little more air from 5 kHz, and one room for all instruments
add_plugin(session:master_out(), 0, "urn:ardour:a-eq", {[0] = 70.0, [1] = -1.5, [5] = 280.0, [14] = 5000.0, [15] = 3.0})
add_plugin(session:master_out(), 1, "urn:ardour:a-reverb", {[0] = 0.2, [1] = 0.72})

sleep(6) -- the plugins have to take over the soundfont before the session is saved
session:save_state("")
quit()
