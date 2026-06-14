package fr.ubordeaux.pdp.carcassonne.net.server;

/** Immutable snapshot used by `server status` command output. */
public record ServerStatusState(
    boolean serverRunning, int listeningPort, int connectedClients, int activeGames) {}
