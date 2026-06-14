package fr.ubordeaux.pdp.carcassonne.view.gui;

import fr.ubordeaux.pdp.carcassonne.net.NetworkConfig;
import fr.ubordeaux.pdp.carcassonne.net.NetworkService;
import fr.ubordeaux.pdp.carcassonne.net.server.PlayerSession;
import fr.ubordeaux.pdp.carcassonne.net.server.PlayerStats;
import fr.ubordeaux.pdp.carcassonne.net.server.PlayerStatus;
import fr.ubordeaux.pdp.carcassonne.net.server.ServerStateManager;
import fr.ubordeaux.pdp.carcassonne.net.server.ServerStatusState;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Dialog for multiplayer network options (host, join, disconnect, etc.).
 *
 * <p>Themed to match the main menu's dark green/gold/wood palette.
 */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
class MultiplayerDialog extends Stage {

  private static final String C_BG = "#172817";
  private static final String C_CARD = "#1e3a1e";
  private static final String C_GOLD = "#f0e060";
  private static final String C_AMBER = "#d4a843";
  private static final String C_WOOD = "#8b4513";
  private static final String C_TEXT = "#c8d8c0";

  private static final String S_BTN =
      "-fx-background-color:#2d5a27; -fx-text-fill:#f0e060;"
          + " -fx-font-size:14px; -fx-font-weight:bold; -fx-font-family:Serif;"
          + " -fx-cursor:hand;"
          + " -fx-border-color:#d4a843; -fx-border-width:1;"
          + " -fx-border-radius:5; -fx-background-radius:5;";

  private static final String S_BTN_DANGER =
      "-fx-background-color:#5a2727; -fx-text-fill:#f0e060;"
          + " -fx-font-size:14px; -fx-font-weight:bold; -fx-font-family:Serif;"
          + " -fx-cursor:hand;"
          + " -fx-border-color:#d4a843; -fx-border-width:1;"
          + " -fx-border-radius:5; -fx-background-radius:5;";

  private final NetworkService networkService;
  private final Label statusLabel;
  private final Label hostAddressLabel;
  private boolean serverRunning;

  MultiplayerDialog(Stage owner, NetworkService networkService) {
    this.networkService = networkService;
    this.serverRunning = false;

    initModality(Modality.APPLICATION_MODAL);
    if (owner != null) {
      initOwner(owner);
    }
    setTitle("Multiplayer");
    setResizable(false);

    // ── Title ────────────────────────────────────────────
    Label title = new Label("Multiplayer");
    title.setStyle(
        "-fx-font-size:28px; -fx-font-weight:bold; -fx-font-family:Serif;"
            + " -fx-text-fill:"
            + C_GOLD
            + ";");

    Separator sep = new Separator();
    sep.setStyle("-fx-background-color:" + C_WOOD + ";");

    // ── Status ───────────────────────────────────────────
    statusLabel = new Label();
    statusLabel.setStyle("-fx-font-size:13px; -fx-font-weight:bold;");

    hostAddressLabel = new Label();
    hostAddressLabel.setWrapText(true);
    hostAddressLabel.setStyle("-fx-font-size:12px; -fx-text-fill:" + C_GOLD + ";");

    refreshStatus();

    // ── Buttons ──────────────────────────────────────────
    Button hostBtn = mkBtn("Host Game", S_BTN);
    hostBtn.setPrefWidth(160);
    hostBtn.setOnAction(e -> handleHost());

    Button joinBtn = mkBtn("Join Game", S_BTN);
    joinBtn.setPrefWidth(160);
    joinBtn.setOnAction(e -> handleJoin());

    HBox row1 = new HBox(14, hostBtn, joinBtn);
    row1.setAlignment(Pos.CENTER);

    Button stopBtn = mkBtn("Stop Server", S_BTN_DANGER);
    stopBtn.setPrefWidth(160);
    stopBtn.setOnAction(e -> handleStop());

    Button disconnectBtn = mkBtn("Disconnect", S_BTN_DANGER);
    disconnectBtn.setPrefWidth(160);
    disconnectBtn.setOnAction(e -> handleDisconnect());

    HBox row2 = new HBox(14, stopBtn, disconnectBtn);
    row2.setAlignment(Pos.CENTER);

    Button pingBtn = mkBtn("Ping", S_BTN);
    pingBtn.setPrefWidth(100);
    pingBtn.setOnAction(e -> handlePing());

    Button infoBtn = mkBtn("Info", S_BTN);
    infoBtn.setPrefWidth(100);
    infoBtn.setOnAction(e -> handleInfo());

    Button closeBtn = mkBtn("Close", S_BTN);
    closeBtn.setPrefWidth(100);
    closeBtn.setOnAction(e -> close());

    HBox row3 = new HBox(14, pingBtn, infoBtn, closeBtn);
    row3.setAlignment(Pos.CENTER);

    Separator sep2 = new Separator();
    sep2.setStyle("-fx-background-color:" + C_WOOD + "; -fx-opacity:0.55;");

    // ── Layout ───────────────────────────────────────────
    VBox content = new VBox(14, title, sep, statusLabel, hostAddressLabel, row1, sep2, row2, row3);
    content.setAlignment(Pos.CENTER);
    content.setPadding(new Insets(24, 32, 24, 32));
    content.setStyle(
        "-fx-background-color:"
            + C_BG
            + ";"
            + " -fx-border-color:"
            + C_WOOD
            + "; -fx-border-width:2;"
            + " -fx-border-radius:8; -fx-background-radius:8;");

    setScene(new Scene(content));
  }

  private void handleHost() {
    try {
      networkService.startServer();
      serverRunning = true;
      refreshStatus();
    } catch (IOException e) {
      new Alert(Alert.AlertType.ERROR, "Failed to start server: " + e.getMessage(), ButtonType.OK)
          .showAndWait();
    }
  }

  private void handleJoin() {
    TextInputDialog dlg = new TextInputDialog("");
    dlg.setTitle("Join Server");
    dlg.setHeaderText("Enter server address");
    dlg.setContentText("Host:Port (example: localhost:" + NetworkConfig.TCP_SERVER_PORT + ")");
    dlg.showAndWait()
        .ifPresent(
            input -> {
              String[] parts =
                  input.contains(":") ? input.split(":") : new String[] {input, "12345"};
              String host = parts[0];
              int port = parts.length > 1 ? Integer.parseInt(parts[1]) : 12345;
              try {
                networkService.connect(host, port);
                refreshStatus();
              } catch (IOException | NumberFormatException e) {
                new Alert(
                        Alert.AlertType.ERROR,
                        "Failed to connect to " + host + ":" + port + ": " + e.getMessage(),
                        ButtonType.OK)
                    .showAndWait();
              }
            });
  }

  private void handleStop() {
    try {
      if (networkService.isConnected()) {
        networkService.disconnect();
      }
      networkService.stopServer();
      serverRunning = false;
      refreshStatus();
    } catch (IOException e) {
      new Alert(Alert.AlertType.ERROR, "Failed to stop server: " + e.getMessage(), ButtonType.OK)
          .showAndWait();
    }
  }

  private void handleDisconnect() {
    try {
      networkService.disconnect();
      refreshStatus();
    } catch (IOException e) {
      new Alert(Alert.AlertType.ERROR, "Failed to disconnect: " + e.getMessage(), ButtonType.OK)
          .showAndWait();
    }
  }

  private void handlePing() {
    try {
      if (!networkService.isConnected()) {
        new Alert(Alert.AlertType.WARNING, "Not connected to a server.", ButtonType.OK)
            .showAndWait();
        return;
      }
      String response = networkService.ping();
      new Alert(Alert.AlertType.INFORMATION, "Ping: " + response, ButtonType.OK).showAndWait();
    } catch (IOException e) {
      new Alert(Alert.AlertType.ERROR, "Ping failed: " + e.getMessage(), ButtonType.OK)
          .showAndWait();
    }
  }

  private void handleInfo() {
    if (!serverRunning) {
      new Alert(
              Alert.AlertType.INFORMATION,
              "Start a server first to view status/players/scoreboard.",
              ButtonType.OK)
          .showAndWait();
      return;
    }

    ServerStatusState status = networkService.serverStatus();
    final ServerStateManager state = networkService.serverState();

    StringBuilder sb = new StringBuilder();
    sb.append("Server status\n");
    sb.append("- running: ").append(status.serverRunning()).append("\n");
    sb.append("- tcpPort: ").append(status.listeningPort()).append("\n");
    sb.append("- clients: ").append(status.connectedClients()).append("\n");
    sb.append("- games: ").append(status.activeGames()).append("\n\n");

    if (state != null) {
      List<PlayerSession> players = state.listPlayers();
      sb.append("Players (id | name | status)\n");
      if (players.isEmpty()) {
        sb.append("(none)\n");
      } else {
        for (PlayerSession p : players) {
          sb.append(p.getPlayerId())
              .append(" | ")
              .append(p.getPlayerName())
              .append(" | ")
              .append(p.getStatus())
              .append("\n");
        }
      }
      sb.append("\n");

      List<PlayerStats> stats = state.listScoreboard();
      sb.append("Scoreboard (id | name | W L G)\n");
      if (stats.isEmpty()) {
        sb.append("(none)\n");
      } else {
        for (PlayerStats s : stats) {
          sb.append(s.getPlayerId())
              .append(" | ")
              .append(s.getPlayerName())
              .append(" | ")
              .append(s.getWins())
              .append(" ")
              .append(s.getLosses())
              .append(" ")
              .append(s.getGamesPlayed())
              .append("\n");
        }
      }
    }

    Alert alert = new Alert(Alert.AlertType.INFORMATION, sb.toString(), ButtonType.OK);
    alert.setTitle("Server Info");
    alert.setHeaderText(null);
    alert.getDialogPane().setMinHeight(420);
    alert.getDialogPane().setMinWidth(520);
    alert.showAndWait();

    // Offer to start a game from the same place.
    if (state != null) {
      ButtonType startGame = new ButtonType("Start game");
      Alert ask =
          new Alert(
              Alert.AlertType.CONFIRMATION,
              "Start a new game with idle players?",
              startGame,
              ButtonType.CANCEL);
      ask.setTitle("New Game");
      ask.setHeaderText(null);
      ask.showAndWait()
          .ifPresent(
              bt -> {
                if (bt == startGame) {
                  handleStartGame(state);
                }
              });
    }
  }

  private void handleStartGame(ServerStateManager state) {
    List<PlayerSession> idle =
        state.listPlayers().stream()
            .filter(p -> p.getStatus() == PlayerStatus.IDLE)
            .collect(Collectors.toList());
    if (idle.isEmpty()) {
      new Alert(Alert.AlertType.WARNING, "No idle players available.", ButtonType.OK).showAndWait();
      return;
    }

    String defaultIds =
        idle.stream().limit(2).map(PlayerSession::getPlayerId).collect(Collectors.joining(" "));
    TextInputDialog dlg = new TextInputDialog(defaultIds);
    dlg.setTitle("New Game");
    dlg.setHeaderText("Enter player IDs (space-separated)");
    dlg.setContentText("PLAYER_ID ...");
    dlg.showAndWait()
        .ifPresent(
            idsLine -> {
              String trimmed = idsLine == null ? "" : idsLine.trim();
              if (trimmed.isBlank()) {
                return;
              }
              List<String> playerIds = List.of(trimmed.split("\\s+"));
              try {
                String gameId = state.createGame(playerIds).getGameId();
                new Alert(
                        Alert.AlertType.INFORMATION,
                        "Game created: " + gameId + "\nPlayers: " + String.join(", ", playerIds),
                        ButtonType.OK)
                    .showAndWait();
              } catch (Exception e) {
                new Alert(
                        Alert.AlertType.ERROR,
                        "Failed to create game: " + e.getMessage(),
                        ButtonType.OK)
                    .showAndWait();
              }
            });
  }

  private void refreshStatus() {
    boolean connected = networkService.isConnected();
    String text;
    String color;
    if (serverRunning && connected) {
      text = "Status: Server + Connected";
      color = "#88ff88";
    } else if (serverRunning) {
      text = "Status: Server Running";
      color = "#88cc88";
    } else if (connected) {
      text = "Status: Connected";
      color = "#88cc88";
    } else {
      text = "Status: Offline";
      color = "#ff8877";
    }
    statusLabel.setText(text);
    statusLabel.setStyle("-fx-font-size:13px; -fx-font-weight:bold; -fx-text-fill:" + color + ";");
    hostAddressLabel.setText(buildHostAddressText());
  }

  private String buildHostAddressText() {
    String address = networkService.preferredLocalIpv4Address();
    if (address == null || address.isBlank()) {
      return "Local address: unavailable";
    }

    if (serverRunning) {
      int port = networkService.serverStatus().listeningPort();
      return "Open from another terminal: localhost:" + port;
    }

    return "Local address: " + address;
  }

  private static Button mkBtn(String text, String style) {
    Button btn = new Button(text);
    btn.setStyle(style);
    return btn;
  }
}
