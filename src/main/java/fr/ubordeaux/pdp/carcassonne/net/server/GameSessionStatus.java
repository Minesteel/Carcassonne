package fr.ubordeaux.pdp.carcassonne.net.server;

/** Lifecycle state of a server-side game session. */
public enum GameSessionStatus {
  WAITING,
  IN_PROGRESS,
  FINISHED,
  CANCELLED
}
