package fr.ubordeaux.pdp.carcassonne.model;

/** Represents the current state of the game session, used for context-aware command validation. */
public enum GameState {
  /**
   * Initial state before game starts. Valid commands: new, load, help, quit, set, shuffle, show.
   * configuration
   */
  INIT,

  /** Active game in progress. Valid commands: show, hint, undo, redo, save, quit, help. */
  IN_GAME,

  /** Game has finished. Valid commands: new, load, quit, help, show score, show history. */
  GAME_OVER
}
