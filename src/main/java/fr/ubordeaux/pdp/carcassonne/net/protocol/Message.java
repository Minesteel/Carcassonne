package fr.ubordeaux.pdp.carcassonne.net.protocol;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Class representing a message in the Carcassonne game network protocol.
 *
 * <p>This class is used to encapsulate the data for different types of messages exchanged between
 * clients and servers, such as server announcements, greetings, invitations, acceptances, and
 * declines. Each message contains a type (defined by MessageType enum), a name (which can represent
 * a server or player), and a port number for TCP connections.
 */
public class Message {
  @JsonProperty("type")
  private MessageType type;

  @JsonProperty("name")
  private String name;

  @JsonProperty("port")
  private int port;

  /** Default constructor for JSON deserialization. */
  public Message() {}

  /**
   * Principal constructor for creating a message with type, name, and port.
   *
   * @param type the message type
   * @param name the server or player name
   * @param port the TCP port number
   */
  @JsonCreator
  public Message(
      @JsonProperty("type") MessageType type,
      @JsonProperty("name") String name,
      @JsonProperty("port") int port) {
    this.type = type;
    this.name = name;
    this.port = port;
  }

  /**
   * Gets the message type.
   *
   * @return the MessageType value
   */
  public MessageType getType() {
    return type;
  }

  /**
   * Gets the message name.
   *
   * @return the server or player name
   */
  public String getName() {
    return name;
  }

  /**
   * Gets the message port number.
   *
   * @return the port number
   */
  public int getPort() {
    return port;
  }

  /**
   * Sets the message type.
   *
   * @param type the MessageType to set
   */
  public void setType(MessageType type) {
    this.type = type;
  }

  /**
   * Sets the message name.
   *
   * @param name the server or player name to set
   */
  public void setName(String name) {
    this.name = name;
  }

  /**
   * Sets the message port number.
   *
   * @param port the port number to set
   */
  public void setPort(int port) {
    this.port = port;
  }

  @Override
  public String toString() {
    return "Message{" + "type=" + type + ", name='" + name + '\'' + ", port=" + port + '}';
  }
}
