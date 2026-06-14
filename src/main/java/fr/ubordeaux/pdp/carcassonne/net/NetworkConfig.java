package fr.ubordeaux.pdp.carcassonne.net;

/**
 * This class holds network configuration constants such as ports and timeouts. Used to centralize
 * network-related settings for easy maintenance.
 */
public class NetworkConfig {
  /** Default host for the join command. */
  public static final String DEFAULT_JOIN_HOST = "localhost";

  /** Default port for the join command. */
  public static final int DEFAULT_JOIN_PORT = 12345;

  /** Port for UDP server discovery. */
  public static final int UDP_BROADCAST_PORT = 12346;

  /** Port for TCP game connections. */
  public static final int TCP_SERVER_PORT = 12345;

  /** Interval for UDP server announcements (10 sec). */
  public static final int BROADCAST_INTERVAL_MS = 10000;

  /** Remove discovered server from list if silent for 30 sec. */
  public static final int SERVER_STALE_AFTER_MS = 30000;

  /** Timeout for TCP connections (30 sec). */
  public static final int CONNECTION_TIMEOUT_MS = 30000;

  /** Inactivity timeout for TCP client-server sessions (1 min). */
  public static final int CLIENT_IDLE_TIMEOUT_MS = 60000;
}
