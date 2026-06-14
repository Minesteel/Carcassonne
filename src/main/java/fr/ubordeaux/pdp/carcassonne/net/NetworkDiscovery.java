package fr.ubordeaux.pdp.carcassonne.net;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.ubordeaux.pdp.carcassonne.net.protocol.Message;
import fr.ubordeaux.pdp.carcassonne.net.protocol.MessageType;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Handles LAN discovery by listening for UDP server announcements. */
final class NetworkDiscovery {
  private final ObjectMapper objectMapper = new ObjectMapper();
  private final Map<String, DiscoveryEntry> knownServers = new ConcurrentHashMap<>();

  private Thread listenerThread;
  private volatile boolean listeningForServers;

  /** Runs a bounded discovery pass and returns the currently known non-stale servers. */
  List<ServerInfo> listServers() {
    if (listeningForServers) {
      return collectKnownServers();
    }

    listeningForServers = true;
    listenerThread = new Thread(this::listenForAnnouncements, "network-server-discovery");
    listenerThread.setDaemon(true);
    listenerThread.start();

    try {
      listenerThread.join(11_000);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }

    return collectKnownServers();
  }

  /** Indicates whether a discovery pass is currently running. */
  boolean isListeningForServers() {
    return listeningForServers;
  }

  /** Stops the current discovery loop on a best-effort basis. */
  void stopListening() {
    listeningForServers = false;
  }

  /** Returns discovered servers after evicting stale cache entries. */
  List<ServerInfo> collectKnownServers() {
    long now = System.currentTimeMillis();
    Iterator<Map.Entry<String, DiscoveryEntry>> it = knownServers.entrySet().iterator();
    while (it.hasNext()) {
      Map.Entry<String, DiscoveryEntry> entry = it.next();
      if (now - entry.getValue().lastSeenMs() > NetworkConfig.SERVER_STALE_AFTER_MS) {
        it.remove();
      }
    }

    List<ServerInfo> result = new ArrayList<>();
    for (DiscoveryEntry entry : knownServers.values()) {
      result.add(entry.serverInfo());
    }
    return result;
  }

  /** Exposes the internal discovery cache to package-local tests. */
  Map<String, DiscoveryEntry> knownServers() {
    return knownServers;
  }

  private void listenForAnnouncements() {
    Set<String> seenServers = new HashSet<>();

    try (DatagramSocket socket = new DatagramSocket(null)) {
      socket.setReuseAddress(true);
      socket.setBroadcast(true);
      socket.bind(new InetSocketAddress(NetworkConfig.UDP_BROADCAST_PORT));
      socket.setSoTimeout(1000);

      byte[] buffer = new byte[1024];
      DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
      long startTime = System.currentTimeMillis();
      long listenDuration = 10_000;

      while (System.currentTimeMillis() - startTime < listenDuration && listeningForServers) {
        try {
          socket.receive(packet);
          recordAnnouncement(packet, seenServers);
        } catch (SocketTimeoutException e) {
          // Continue listening.
        }
      }
    } catch (IOException e) {
      // Socket error.
    } finally {
      listeningForServers = false;
    }
  }

  private void recordAnnouncement(DatagramPacket packet, Set<String> seenServers) {
    String json = new String(packet.getData(), 0, packet.getLength());
    String senderIp = packet.getAddress().getHostAddress();

    try {
      Message message = objectMapper.readValue(json, Message.class);
      if (message.getType() != MessageType.SERVER_ANNOUNCE) {
        return;
      }

      String serverKey = message.getName() + ":" + message.getPort() + "@" + senderIp;
      if (seenServers.add(serverKey)) {
        knownServers.put(
            serverKey,
            new DiscoveryEntry(new ServerInfo(message, senderIp), System.currentTimeMillis()));
      }
    } catch (JsonProcessingException e) {
      // Invalid message, skip.
    }
  }

  /** Cache entry pairing a discovered server with its last-seen timestamp. */
  record DiscoveryEntry(ServerInfo serverInfo, long lastSeenMs) {}
}
