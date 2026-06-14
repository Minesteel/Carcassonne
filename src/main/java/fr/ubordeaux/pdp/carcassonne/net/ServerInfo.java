package fr.ubordeaux.pdp.carcassonne.net;

import fr.ubordeaux.pdp.carcassonne.net.protocol.Message;

/**
 * Data class that combines server message information with network details like IP address. Used by
 * NetworkService to pass server discovery results to the view layer (NetworkCLI).
 */
public class ServerInfo {
  private final String name;
  private final String ipAddress;
  private final int port;

  /**
   * Constructs a ServerInfo from a Message and IP address.
   *
   * @param message the network message containing server information
   * @param ipAddress the IP address of the server
   */
  public ServerInfo(Message message, String ipAddress) {
    this.name = message.getName();
    this.ipAddress = ipAddress;
    this.port = message.getPort();
  }

  public String getName() {
    return name;
  }

  public String getIpAddress() {
    return ipAddress;
  }

  public int getPort() {
    return port;
  }
}
