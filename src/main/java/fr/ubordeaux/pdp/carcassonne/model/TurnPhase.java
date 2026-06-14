package fr.ubordeaux.pdp.carcassonne.model;

/**
 * Represents the current phase within a player's turn. This tracks the mandatory sequence: draw →.
 * place → meeple.
 */
public enum TurnPhase {

  /**
   * Player must draw a tile before anything else. Valid commands: draw, show, board, hint (no tile.
   * yet), help, save, quit
   */
  AWAIT_DRAW,

  /**
   * Player has drawn a tile and must now place it on the board. Valid commands: place, rotate,.
   * hint, show, board, help, save, quit
   */
  AWAIT_PLACE,

  /**
   * Tile has been placed; player must decide whether to place a meeple. Valid commands: meeple.
   * (pass or segment), show, board, help, save, quit
   */
  AWAIT_MEEPLE
}
