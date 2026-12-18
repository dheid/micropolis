package micropolisj.presentation.client.game;

import java.util.Optional;
import java.util.function.Consumer;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.EarthquakeListener;
import micropolisj.presentation.client.loop.SimulationLoop;
import micropolisj.presentation.client.persistence.CityHost;

/** The city being played: playing another one moves the listeners of the front end to it. */
public final class PlayedCity implements CityHost {
  private final SimulationLoop simulation;
  private final CityListener events;
  private final EarthquakeListener earthquakes;
  private final Consumer<City> shown;
  private final Consumer<Optional<String>> naming;
  private City current;

  /**
   * @param shown shows a city that replaced the one played before
   * @param naming shows the name of the city file
   */
  public PlayedCity(
      City first,
      SimulationLoop simulation,
      CityListener events,
      EarthquakeListener earthquakes,
      Consumer<City> shown,
      Consumer<Optional<String>> naming) {
    current = first;
    this.simulation = simulation;
    this.events = events;
    this.earthquakes = earthquakes;
    this.shown = shown;
    this.naming = naming;
  }

  /** Starts listening to the first city. */
  public void start() {
    listen();
  }

  @Override
  public City city() {
    return current;
  }

  @Override
  public void play(City next) {
    simulation.whilePaused(() -> {
      current.getCityEvents().unsubscribe(events);
      current.getMapEvents().removeEarthquakeListener(earthquakes);
      current = next;
      listen();
      simulation.cancelEarthquake();
      shown.accept(next);
    });
  }

  @Override
  public void named(Optional<String> cityName) {
    naming.accept(cityName);
  }

  private void listen() {
    current.getCityEvents().subscribe(events);
    current.getMapEvents().addEarthquakeListener(earthquakes);
  }
}
