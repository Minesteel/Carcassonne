package fr.ubordeaux.pdp.carcassonne.net.server;

/** Status of a connected player from the server perspective. */
public enum PlayerStatus {
  IDLE,
  AWAY,
  WAIT_GAME,
  IN_GAME
}
