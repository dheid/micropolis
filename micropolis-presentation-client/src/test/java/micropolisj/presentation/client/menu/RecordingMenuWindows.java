package micropolisj.presentation.client.menu;

import micropolisj.presentation.client.game.MenuWindows;

/** Records which windows the menu items open. */
final class RecordingMenuWindows extends RecordingHelpWindows implements MenuWindows {

  @Override
  public void newCity() {
    getOpened().add("new");
  }

  @Override
  public void budget() {
    getOpened().add("budget");
  }

  @Override
  public void goals() {
    getOpened().add("goals");
  }

  @Override
  public void highscores() {
    getOpened().add("highscores");
  }

  @Override
  public void settings() {
    getOpened().add("settings");
  }

  @Override
  public void rules() {
    getOpened().add("rules");
  }

  @Override
  public void exit() {
    getOpened().add("exit");
  }
}
