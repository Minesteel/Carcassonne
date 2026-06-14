package fr.ubordeaux.pdp.carcassonne.net.server;

import fr.ubordeaux.pdp.carcassonne.net.NetworkConfig;
import fr.ubordeaux.pdp.carcassonne.net.protocol.MessageType;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Handles communication with a single connected TCP client using a simple ASCII protocol. */
public class ClientHandler implements Runnable {

  private final Socket clientSocket;
  private final ServerStateManager stateManager;
  private final Consumer<ClientHandler> onClosed;
  private final BiConsumer<String, ClientHandler> onPlayerRegistered;
  private volatile boolean running;
  private PrintWriter writer;
  private PlayerSession playerSession;

  private final BiConsumer<ClientHandler, String> outboundBroadcaster;

  /** Creates a no-op client handler used for testing. */
  public ClientHandler() {
    this.clientSocket = null;
    this.stateManager = null;
    this.onClosed = null;
    this.onPlayerRegistered = null;
    this.outboundBroadcaster = null;
    this.running = false;
  }

  public ClientHandler(
      Socket clientSocket, ServerStateManager stateManager, Consumer<ClientHandler> onClosed) {
    this(clientSocket, stateManager, onClosed, null, null);
  }

  public ClientHandler(
      Socket clientSocket,
      ServerStateManager stateManager,
      Consumer<ClientHandler> onClosed,
      BiConsumer<String, ClientHandler> onPlayerRegistered) {
    this(clientSocket, stateManager, onClosed, onPlayerRegistered, null);
  }

  /**
   * Creates a fully configured client handler with optional player-registered and broadcast
   * callbacks.
   *
   * @param clientSocket the TCP socket for this client
   * @param stateManager the shared server state manager
   * @param onClosed callback invoked when the connection is closed
   * @param onPlayerRegistered callback invoked when the client completes registration
   * @param outboundBroadcaster callback used to forward moves to other participants
   */
  public ClientHandler(
      Socket clientSocket,
      ServerStateManager stateManager,
      Consumer<ClientHandler> onClosed,
      BiConsumer<String, ClientHandler> onPlayerRegistered,
      BiConsumer<ClientHandler, String> outboundBroadcaster) {
    this.clientSocket = clientSocket;
    this.stateManager = stateManager;
    this.onClosed = onClosed;
    this.onPlayerRegistered = onPlayerRegistered;
    this.outboundBroadcaster = outboundBroadcaster;
    this.running = true;
  }

  @Override
  public void run() {
    if (clientSocket == null) {
      close();
      return;
    }

    try {
      clientSocket.setSoTimeout(NetworkConfig.CLIENT_IDLE_TIMEOUT_MS);
      try (BufferedReader reader =
              new BufferedReader(
                  new InputStreamReader(clientSocket.getInputStream(), StandardCharsets.US_ASCII));
          PrintWriter socketWriter =
              new PrintWriter(clientSocket.getOutputStream(), true, StandardCharsets.US_ASCII)) {
        this.writer = socketWriter;

        while (running) {
          String line;
          try {
            line = reader.readLine();
          } catch (SocketTimeoutException e) {
            continue; // keep listening — game may be idle
          }
          if (line == null) {
            break;
          }

          String trimmed = line.trim();
          if (trimmed.isEmpty()) {
            continue;
          }

          // Update activity timestamp (inactivity timeout is enforced by socket SO_TIMEOUT)
          if (playerSession != null) {
            playerSession.touch();
          }

          String upper = trimmed.toUpperCase(Locale.ROOT);
          if (upper.equals(MessageType.PING.command())) {
            socketWriter.println(MessageType.PONG.command());
            continue;
          }

          if (upper.equals(MessageType.QUIT.command())) {
            socketWriter.println(MessageType.BYE.command());
            break;
          }

          if (upper.equals(MessageType.LEAVE_GAME.command())) {
            if (stateManager != null && playerSession != null) {
              stateManager.handlePlayerLeave(playerSession.getPlayerId());
            }
            socketWriter.println(MessageType.OK.command() + " LEFT");
            continue;
          }

          if (upper.startsWith(MessageType.GREETING.command())) {
            String name =
                trimmed.length() > MessageType.GREETING.command().length()
                    ? trimmed.substring(MessageType.GREETING.command().length()).trim()
                    : "";
            if (stateManager == null) {
              socketWriter.println(MessageType.ERROR.command() + " NO_SERVER_STATE");
              continue;
            }
            if (name.isBlank()) {
              name = "Player";
            }
            playerSession = stateManager.registerPlayer(name);
            if (onPlayerRegistered != null) {
              onPlayerRegistered.accept(playerSession.getPlayerId(), this);
            }
            socketWriter.println(
                MessageType.WELCOME.command() + " ID=" + playerSession.getPlayerId());
            continue;
          }

          if (upper.equals(MessageType.PLAYERS.command())) {
            if (stateManager == null) {
              socketWriter.println(MessageType.ERROR.command() + " NO_SERVER_STATE");
              continue;
            }
            List<PlayerSession> players = stateManager.listPlayers();
            socketWriter.println(MessageType.PLAYERS.command() + " COUNT=" + players.size());
            for (PlayerSession p : players) {
              socketWriter.println(
                  "PLAYER ID="
                      + p.getPlayerId()
                      + " NAME="
                      + safe(p.getPlayerName())
                      + " STATUS="
                      + p.getStatus());
            }
            socketWriter.println(MessageType.END.command());
            continue;
          }

          if (upper.startsWith(MessageType.PLAYERS.command() + " ")) {
            if (stateManager == null) {
              socketWriter.println(MessageType.ERROR.command() + " NO_SERVER_STATE");
              continue;
            }
            String targetArg = trimmed.substring(MessageType.PLAYERS.command().length() + 1).trim();
            Optional<PlayerSession> opt = stateManager.resolvePlayer(targetArg);
            if (opt.isEmpty()) {
              socketWriter.println(
                  MessageType.ERROR.command() + " PLAYER_NOT_FOUND " + safe(targetArg));
              continue;
            }
            PlayerSession p = opt.get();
            PlayerStats stats = stateManager.scoreboardView().get(p.getPlayerId());
            socketWriter.println(
                "PLAYER_INFO ID="
                    + p.getPlayerId()
                    + " NAME="
                    + safe(p.getPlayerName())
                    + " STATUS="
                    + p.getStatus()
                    + " WINS="
                    + (stats != null ? stats.getWins() : 0)
                    + " LOSSES="
                    + (stats != null ? stats.getLosses() : 0)
                    + " GAMES="
                    + (stats != null ? stats.getGamesPlayed() : 0));
            continue;
          }

          if (upper.equals(MessageType.SCOREBOARD.command())) {
            if (stateManager == null) {
              socketWriter.println(MessageType.ERROR.command() + " NO_SERVER_STATE");
              continue;
            }
            List<PlayerStats> rows = stateManager.listScoreboard();
            socketWriter.println(MessageType.SCOREBOARD.command() + " COUNT=" + rows.size());
            for (PlayerStats s : rows) {
              socketWriter.println(
                  "SCORE ID="
                      + s.getPlayerId()
                      + " NAME="
                      + safe(s.getPlayerName())
                      + " W="
                      + s.getWins()
                      + " L="
                      + s.getLosses()
                      + " G="
                      + s.getGamesPlayed());
            }
            socketWriter.println(MessageType.END.command());
            continue;
          }

          if (upper.startsWith(MessageType.INVITATION.command())) {
            if (stateManager == null) {
              socketWriter.println(MessageType.ERROR.command() + " NO_SERVER_STATE");
              continue;
            }
            if (playerSession == null) {
              socketWriter.println(
                  MessageType.ERROR.command()
                      + " NOT_REGISTERED Use "
                      + MessageType.GREETING.command()
                      + " <name>");
              continue;
            }
            String argsPart =
                trimmed.length() > MessageType.INVITATION.command().length()
                    ? trimmed.substring(MessageType.INVITATION.command().length()).trim()
                    : "";
            if (argsPart.isBlank()) {
              socketWriter.println(
                  MessageType.ERROR.command()
                      + " USAGE "
                      + MessageType.INVITATION.command()
                      + " PLAYER_ID");
              continue;
            }
            String targetArg = argsPart.split("\\s+")[0];
            // Resolve by ID or name
            Optional<PlayerSession> targetOpt = stateManager.resolvePlayer(targetArg);
            if (targetOpt.isEmpty()) {
              socketWriter.println(
                  MessageType.ERROR.command() + " PLAYER_NOT_FOUND " + safe(targetArg));
              continue;
            }
            String targetPlayerId = targetOpt.get().getPlayerId();
            try {
              stateManager.sendInvitation(playerSession.getPlayerId(), targetPlayerId);
              // Notification already sent via playerNotifier
              socketWriter.println(
                  MessageType.OK.command() + " " + MessageType.INVITATION_SENT.command());
            } catch (Exception e) {
              socketWriter.println(MessageType.ERROR.command() + " " + safe(e.getMessage()));
            }
            continue;
          }

          if (upper.equals(MessageType.ACCEPT.command())) {
            if (stateManager == null) {
              socketWriter.println(MessageType.ERROR.command() + " NO_SERVER_STATE");
              continue;
            }
            if (playerSession == null) {
              socketWriter.println(MessageType.ERROR.command() + " NOT_REGISTERED");
              continue;
            }
            try {
              Invitation accepted = stateManager.acceptInvitation(playerSession.getPlayerId());
              // Both players are now IDLE — create the game (broadcasts GAME_START internally)
              List<String> playerIds =
                  List.of(accepted.getFromPlayerId(), accepted.getToPlayerId());
              stateManager.createGame(playerIds);
              socketWriter.println(MessageType.OK.command() + " ACCEPTED");
            } catch (Exception e) {
              socketWriter.println(MessageType.ERROR.command() + " " + safe(e.getMessage()));
            }
            continue;
          }

          if (upper.equals(MessageType.DECLINE.command())) {
            if (stateManager == null) {
              socketWriter.println(MessageType.ERROR.command() + " NO_SERVER_STATE");
              continue;
            }
            if (playerSession == null) {
              socketWriter.println(MessageType.ERROR.command() + " NOT_REGISTERED");
              continue;
            }
            try {
              stateManager.declineInvitation(playerSession.getPlayerId());
              socketWriter.println(MessageType.OK.command() + " DECLINED");
            } catch (Exception e) {
              socketWriter.println(MessageType.ERROR.command() + " " + safe(e.getMessage()));
            }
            continue;
          }

          if (upper.equals(MessageType.CANCEL.command())) {
            if (stateManager == null) {
              socketWriter.println(MessageType.ERROR.command() + " NO_SERVER_STATE");
              continue;
            }
            if (playerSession == null) {
              socketWriter.println(MessageType.ERROR.command() + " NOT_REGISTERED");
              continue;
            }
            try {
              stateManager.cancelInvitation(playerSession.getPlayerId());
              socketWriter.println(MessageType.OK.command() + " CANCELLED");
            } catch (Exception e) {
              socketWriter.println(MessageType.ERROR.command() + " " + safe(e.getMessage()));
            }
            continue;
          }

          if (upper.equals(MessageType.AWAY.command())) {
            if (stateManager == null) {
              socketWriter.println(MessageType.ERROR.command() + " NO_SERVER_STATE");
              continue;
            }
            if (playerSession == null) {
              socketWriter.println(MessageType.ERROR.command() + " NOT_REGISTERED");
              continue;
            }
            try {
              stateManager.setPlayerAway(playerSession.getPlayerId());
              socketWriter.println(
                  MessageType.OK.command() + " STATUS=" + MessageType.AWAY.command());
            } catch (Exception e) {
              socketWriter.println(MessageType.ERROR.command() + " " + safe(e.getMessage()));
            }
            continue;
          }

          if (upper.equals(MessageType.BACK.command())) {
            if (stateManager == null) {
              socketWriter.println(MessageType.ERROR.command() + " NO_SERVER_STATE");
              continue;
            }
            if (playerSession == null) {
              socketWriter.println(MessageType.ERROR.command() + " NOT_REGISTERED");
              continue;
            }
            try {
              stateManager.setPlayerBack(playerSession.getPlayerId());
              socketWriter.println(MessageType.OK.command() + " STATUS=IDLE");
            } catch (Exception e) {
              socketWriter.println(MessageType.ERROR.command() + " " + safe(e.getMessage()));
            }
            continue;
          }

          if (upper.startsWith(MessageType.START_GAME.command())) {
            if (stateManager == null) {
              socketWriter.println(MessageType.ERROR.command() + " NO_SERVER_STATE");
              continue;
            }
            String argsPart =
                trimmed.length() > MessageType.START_GAME.command().length()
                    ? trimmed.substring(MessageType.START_GAME.command().length()).trim()
                    : "";
            if (argsPart.isBlank()) {
              socketWriter.println(
                  MessageType.ERROR.command()
                      + " USAGE "
                      + MessageType.START_GAME.command()
                      + " PLAYER_ID [PLAYER_ID...]");
              continue;
            }
            List<String> playerIds = List.of(argsPart.split("\\s+"));
            try {
              GameSession game = stateManager.createGame(playerIds);
              socketWriter.println(MessageType.OK.command() + " GAME_ID=" + game.getGameId());
            } catch (Exception e) {
              socketWriter.println(MessageType.ERROR.command() + " " + safe(e.getMessage()));
            }
            continue;
          }

          if (upper.startsWith(MessageType.MOVE.command())) {
            if (stateManager == null) {
              socketWriter.println(MessageType.ERROR.command() + " NO_SERVER_STATE");
              continue;
            }
            if (playerSession == null) {
              socketWriter.println(
                  MessageType.ERROR.command()
                      + " NOT_REGISTERED Use "
                      + MessageType.GREETING.command()
                      + " <name>");
              continue;
            }
            String commandLine =
                trimmed.length() > MessageType.MOVE.command().length()
                    ? trimmed.substring(MessageType.MOVE.command().length()).trim()
                    : "";
            if (commandLine.isBlank()) {
              socketWriter.println(
                  MessageType.ERROR.command()
                      + " USAGE "
                      + MessageType.MOVE.command()
                      + " <command>");
              continue;
            }

            // In this scaffold, route move to player's current game if any.
            String gameId = playerSession.getCurrentGameId();
            if (gameId == null) {
              socketWriter.println(MessageType.ERROR.command() + " NOT_IN_GAME");
              continue;
            }

            try {
              // Authoritative validation/execution using GameEngine-backed session.
              stateManager.executeMove(gameId, playerSession.getPlayerId(), commandLine);
              socketWriter.println(MessageType.OK.command());

              // Attach output for the move so clients can keep playing (tile, phase hints, etc.).
              GameSession session = stateManager.gamesView().get(gameId);
              List<String> outLines = session != null ? session.drainOutputLines() : List.of();
              for (String l : outLines) {
                socketWriter.println(MessageType.OUT.command() + " " + safe(l));
              }
              socketWriter.println(MessageType.END.command());

              // Broadcast to other participants (server routes it to the right sockets).
              if (outboundBroadcaster != null) {
                outboundBroadcaster.accept(
                    this, MessageType.OPPONENT_MOVE.command() + " " + commandLine);
                for (String l : outLines) {
                  outboundBroadcaster.accept(this, MessageType.OUT.command() + " " + safe(l));
                }
                outboundBroadcaster.accept(this, MessageType.END.command());
              }
            } catch (Exception e) {
              socketWriter.println(MessageType.ERROR.command() + " " + safe(e.getMessage()));
            }
            continue;
          }

          socketWriter.println(MessageType.ERROR.command() + " UNKNOWN_COMMAND");
        }
      }
    } catch (SocketTimeoutException e) {
      // 1 minute inactivity timeout reached.
    } catch (IOException e) {
      // Socket closed or I/O error.
    } finally {
      close();
    }
  }

  private static String safe(String value) {
    if (value == null) {
      return "";
    }
    return value.replace("\n", " ").replace("\r", " ");
  }

  /** Notify the connected client that the server is stopping. */
  public void shutdownByServer() {
    running = false;
    if (writer != null) {
      writer.println(MessageType.BYE.command());
    }
    close();
  }

  /** Closes the client socket and notifies the close callback. */
  public void close() {
    running = false;
    if (stateManager != null && playerSession != null) {
      try {
        stateManager.unregisterPlayer(playerSession.getPlayerId());
      } catch (Exception e) {
        // Ignore unregister failures.
      }
      playerSession = null;
    }
    if (clientSocket != null && !clientSocket.isClosed()) {
      try {
        clientSocket.close();
      } catch (IOException e) {
        // Ignore close errors during shutdown.
      }
    }
    if (onClosed != null) {
      onClosed.accept(this);
    }
  }

  public boolean isRunning() {
    return running;
  }

  public String getPlayerId() {
    return playerSession != null ? playerSession.getPlayerId() : null;
  }

  /** Sends one ASCII line to the client (best-effort). */
  public void sendLine(String line) {
    if (writer != null && line != null) {
      writer.println(line);
    }
  }
}
