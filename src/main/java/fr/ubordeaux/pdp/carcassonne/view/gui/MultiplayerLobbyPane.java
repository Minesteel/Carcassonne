package fr.ubordeaux.pdp.carcassonne.view.gui;

import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.C_BG;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.C_CARD;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.C_GOLD;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.C_MUTED;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.C_WOOD;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.S_BTN_BLUE;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.S_BTN_DANGER;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.S_BTN_SMALL;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.S_CARD;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.S_FOOTER;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.S_SECTION_HDR;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.S_TABLE_CELL;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.S_TABLE_CELL_AWAY;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.S_TABLE_CELL_IDLE;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.S_TABLE_CELL_INGAME;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.S_TABLE_CELL_WAITGAME;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.S_TABLE_HDR;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.lbl;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.mkBtn;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.showError;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.woodSep;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.net.NetworkConfig;
import fr.ubordeaux.pdp.carcassonne.net.NetworkGameListener;
import fr.ubordeaux.pdp.carcassonne.net.NetworkService;
import fr.ubordeaux.pdp.carcassonne.net.server.GameSession;
import fr.ubordeaux.pdp.carcassonne.net.server.PlayerSession;
import fr.ubordeaux.pdp.carcassonne.net.server.PlayerStatus;
import fr.ubordeaux.pdp.carcassonne.net.server.ServerStateManager;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/** Full-screen multiplayer lobby pane. */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
class MultiplayerLobbyPane extends BorderPane {

  /** Callback for launching a network game in the GUI. */
  @FunctionalInterface
  interface NetworkGameStarter {
    void start(GameConfig config, List<String> playerNames, int myIndex, NetworkService service);
  }

  private final NetworkService networkService;
  private final Runnable onBack;
  private final BiConsumer<GameConfig, Integer> onStartGame;
  private final NetworkGameStarter onNetworkGame;

  private final LobbyServerPanel serverPanel;
  private final InvitationPane invitationPane;

  private final GridPane playersGrid;
  private final GridPane gamesGrid;
  private final Label hostAddressLabel;

  private Timeline refreshTimeline;
  private volatile List<String[]> cachedRemotePlayers;
  private volatile boolean queryingPlayers;

  MultiplayerLobbyPane(
      NetworkService networkService,
      Runnable onBack,
      BiConsumer<GameConfig, Integer> onStartGame,
      NetworkGameStarter onNetworkGame) {
    this.networkService = networkService;
    this.onBack = onBack;
    this.onStartGame = onStartGame;
    this.onNetworkGame = onNetworkGame;

    setStyle("-fx-background-color:" + C_BG + ";");

    // Sub-panels
    serverPanel = new LobbyServerPanel();
    serverPanel.getStartBtn().setOnAction(e -> handleStart());
    serverPanel.getStopBtn().setOnAction(e -> handleStop());

    playersGrid = new GridPane();
    gamesGrid = new GridPane();
    hostAddressLabel = new Label();
    hostAddressLabel.setWrapText(true);
    hostAddressLabel.setStyle("-fx-font-size:12px; -fx-text-fill:" + C_GOLD + ";");

    invitationPane =
        new InvitationPane(
            networkService, () -> networkService.serverState(), () -> cachedRemotePlayers);

    // Build layout
    setTop(buildHeader());
    setCenter(buildContent());
    setBottom(buildFooter());

    // Auto-refresh every 2 seconds
    refreshTimeline = new Timeline(new KeyFrame(Duration.seconds(2), e -> refreshAll()));
    refreshTimeline.setCycleCount(Timeline.INDEFINITE);
    refreshTimeline.play();

    refreshAll();
  }

  void stopRefresh() {
    if (refreshTimeline != null) {
      refreshTimeline.stop();
    }
  }

  // ── Layout ────────────────────────────────────────────────────────────────

  private VBox buildHeader() {
    Label title = new Label("MULTIPLAYER LOBBY");
    title.setStyle(
        "-fx-font-size:40px; -fx-font-weight:bold; -fx-font-family:Serif;"
            + " -fx-text-fill:"
            + C_GOLD
            + ";");

    Label subtitle = new Label("Host or join a game — manage your server");
    subtitle.setStyle("-fx-font-size:14px; -fx-font-style:italic; -fx-text-fill:" + C_MUTED + ";");

    Separator sep = new Separator();
    sep.setStyle("-fx-background-color:" + C_WOOD + ";");

    VBox box = new VBox(6, title, subtitle, sep);
    box.setAlignment(Pos.CENTER);
    box.setPadding(new Insets(20, 40, 10, 40));
    return box;
  }

  private GridPane buildContent() {
    GridPane grid = new GridPane();
    grid.setHgap(14);
    grid.setPadding(new Insets(10, 28, 10, 28));

    ColumnConstraints c0 = new ColumnConstraints();
    c0.setPercentWidth(35);
    ColumnConstraints c1 = new ColumnConstraints();
    c1.setPercentWidth(65);
    grid.getColumnConstraints().addAll(c0, c1);

    ScrollPane left = serverPanel.getScrollPane();
    GridPane.setVgrow(left, Priority.ALWAYS);

    VBox right = buildRightColumn();
    GridPane.setVgrow(right, Priority.ALWAYS);

    grid.add(left, 0, 0);
    grid.add(right, 1, 0);
    return grid;
  }

  private VBox buildRightColumn() {
    VBox card = new VBox(12);
    card.setPadding(new Insets(18, 16, 18, 16));
    card.setStyle(S_CARD);
    card.setFillWidth(true);

    final Label playersHdr = lbl("Connected Players", S_SECTION_HDR);
    playersGrid.setHgap(14);
    playersGrid.setVgap(4);
    playersGrid.setPadding(new Insets(4));

    ScrollPane playersScroll = new ScrollPane(playersGrid);
    playersScroll.setFitToWidth(true);
    playersScroll.setPrefHeight(180);
    playersScroll.setStyle("-fx-background:" + C_CARD + "; -fx-background-color:" + C_CARD + ";");

    final Separator sep = woodSep();
    final Separator sep1b = woodSep();

    final Label gamesHdr = lbl("Active Games", S_SECTION_HDR);
    gamesGrid.setHgap(14);
    gamesGrid.setVgap(4);
    gamesGrid.setPadding(new Insets(4));

    ScrollPane gamesScroll = new ScrollPane(gamesGrid);
    gamesScroll.setFitToWidth(true);
    gamesScroll.setPrefHeight(100);
    gamesScroll.setStyle("-fx-background:" + C_CARD + "; -fx-background-color:" + C_CARD + ";");

    final Separator sep2 = woodSep();
    final Label joinHdr = lbl("Join a Server", S_SECTION_HDR);

    TextField hostField = new TextField();
    hostField.setPrefWidth(200);
    hostField.setPromptText("192.168.x.x:" + NetworkConfig.TCP_SERVER_PORT);
    hostField.setStyle(
        "-fx-background-color:#f5eacb; -fx-text-fill:#2e1a0e;"
            + " -fx-border-radius:3; -fx-background-radius:3;");

    Button joinBtn = mkBtn("Join", S_BTN_BLUE);
    joinBtn.setOnAction(e -> handleJoin(hostField.getText()));

    Button disconnectBtn = mkBtn("Disconnect", S_BTN_DANGER);
    disconnectBtn.setOnAction(e -> handleDisconnect());

    HBox joinButtons = new HBox(10, joinBtn, disconnectBtn);
    joinButtons.setAlignment(Pos.CENTER_LEFT);

    VBox joinBox = new VBox(8, hostField, joinButtons);
    joinBox.setAlignment(Pos.CENTER_LEFT);

    card.getChildren()
        .addAll(
            playersHdr,
            playersScroll,
            sep,
            invitationPane,
            sep1b,
            gamesHdr,
            gamesScroll,
            sep2,
            joinHdr,
            hostAddressLabel,
            joinBox);

    VBox.setVgrow(playersScroll, Priority.ALWAYS);
    return card;
  }

  private VBox buildFooter() {
    Button newGameBtn = serverPanel.getNewGameBtn();
    newGameBtn.setPrefHeight(44);
    newGameBtn.setMinHeight(44);
    newGameBtn.setOnAction(e -> handleNewGame());
    newGameBtn.setDisable(true);

    Button backBtn = mkBtn("Back to Menu", S_BTN_BLUE);
    backBtn.setPrefHeight(44);
    backBtn.setMinHeight(44);
    backBtn.setOnAction(
        e -> {
          stopRefresh();
          onBack.run();
        });

    HBox btnRow = new HBox(20, newGameBtn, backBtn);
    btnRow.setAlignment(Pos.CENTER);
    btnRow.setMinHeight(50);

    Separator topLine = new Separator();
    topLine.setStyle("-fx-background-color:" + C_WOOD + ";");

    VBox footer = new VBox(8, topLine, btnRow);
    footer.setAlignment(Pos.CENTER);
    footer.setPadding(new Insets(10, 40, 14, 40));
    footer.setMinHeight(70);
    footer.setStyle(S_FOOTER);
    return footer;
  }

  // ── Actions ───────────────────────────────────────────────────────────────

  private void handleStart() {
    int port = serverPanel.getPort();
    try {
      networkService.startServer(port);
      serverPanel.setServerRunning(true);
      if (!networkService.isConnected()) {
        networkService.setPlayerName(serverPanel.getPseudoName());
        networkService.connect("localhost", port);
      }
      registerGameStartListener();
      refreshAll();
    } catch (IOException e) {
      showError("Failed to start server: " + e.getMessage());
    }
  }

  private void handleStop() {
    try {
      if (networkService.isConnected()) {
        networkService.disconnect();
      }
    } catch (IOException e) {
      // Ignore disconnect errors during stop.
    }
    networkService.stopServer();
    serverPanel.setServerRunning(false);
    refreshAll();
  }

  private void handleJoin(String input) {
    if (input == null || input.isBlank()) {
      showError("Enter a host:port address.");
      return;
    }
    String[] parts =
        input.contains(":")
            ? input.split(":", 2)
            : new String[] {input, String.valueOf(NetworkConfig.TCP_SERVER_PORT)};
    String host = parts[0];
    int port;
    try {
      port = Integer.parseInt(parts[1]);
    } catch (NumberFormatException e) {
      showError("Invalid port number.");
      return;
    }
    try {
      networkService.setPlayerName(serverPanel.getPseudoName());
      networkService.connect(host, port);
      registerGameStartListener();
      refreshAll();
    } catch (IOException e) {
      showError("Connection failed: " + e.getMessage());
    }
  }

  private void handleDisconnect() {
    try {
      networkService.disconnect();
    } catch (IOException e) {
      showError("Disconnect failed: " + e.getMessage());
    }
    refreshAll();
  }

  private void handleNewGame() {
    if (!networkService.isConnected()) {
      showError("You must be connected to a server first.\nStart a server or join one.");
      return;
    }
    if (!networkService.serverStatus().serverRunning()) {
      showError("Only the host can start a game.");
      return;
    }
    ServerStateManager state = networkService.serverState();
    if (state == null) {
      showError("Start a server first.");
      return;
    }
    List<PlayerSession> idle =
        state.listPlayers().stream()
            .filter(p -> p.getStatus() == PlayerStatus.IDLE)
            .collect(Collectors.toList());
    if (idle.size() < 2) {
      showError("Need at least 2 idle players to start a game.");
      return;
    }
    GameConfig lobbyConfig =
        new GameConfig.Builder()
            .guiMode(true)
            .pathOfDeck(serverPanel.getDeckPath())
            .shuffleAlgorithm("fisher-yates")
            .riverMode(serverPanel.isRiverMode())
            .blitzMode(serverPanel.isBlitzMode())
            .blitzTimeMinutes(serverPanel.getBlitzMinutes())
            .contestMode(serverPanel.isContestMode())
            .numberOfPlayers(idle.size())
            .build();
    state.setGameConfig(lobbyConfig);

    String playerIds =
        idle.stream().map(PlayerSession::getPlayerId).collect(Collectors.joining(" "));

    Button newGameBtn = serverPanel.getNewGameBtn();
    newGameBtn.setDisable(true);
    Thread t =
        new Thread(
            () -> {
              try {
                String response = networkService.sendStartGame(playerIds);
                if (!response.startsWith("OK")) {
                  Platform.runLater(
                      () -> {
                        showError("Server rejected game start: " + response);
                        newGameBtn.setDisable(false);
                      });
                }
              } catch (IOException e) {
                Platform.runLater(
                    () -> {
                      showError("Failed to start game: " + e.getMessage());
                      newGameBtn.setDisable(false);
                    });
              }
            },
            "start-game-sender");
    t.setDaemon(true);
    t.start();
  }

  // ── Refresh ───────────────────────────────────────────────────────────────

  private void refreshAll() {
    Platform.runLater(
        () -> {
          serverPanel.refreshStatus(networkService.serverStatus(), networkService.isConnected());
          hostAddressLabel.setText(buildHostAddressText());
          refreshPlayersTable();
          serverPanel.refreshScoreboard(networkService.serverState());
          refreshGamesTable();
        });
  }

  private String buildHostAddressText() {
    String address = networkService.preferredLocalIpv4Address();
    if (address == null || address.isBlank()) {
      return "Local address: unavailable";
    }

    if (networkService.serverStatus().serverRunning()) {
      int port = networkService.serverStatus().listeningPort();
      return "Open from another terminal: localhost:" + port;
    }

    return "Local address: " + address;
  }

  @SuppressWarnings("checkstyle:Indentation")
  private void refreshPlayersTable() {
    playersGrid.getChildren().clear();
    playersGrid.add(lbl("ID", S_TABLE_HDR), 0, 0);
    playersGrid.add(lbl("Name", S_TABLE_HDR), 1, 0);
    playersGrid.add(lbl("Status", S_TABLE_HDR), 2, 0);
    playersGrid.add(lbl("Game", S_TABLE_HDR), 3, 0);
    playersGrid.add(lbl("Action", S_TABLE_HDR), 4, 0);

    String myId = networkService.getMyPlayerId();

    if (networkService.serverStatus().serverRunning()) {
      ServerStateManager state = networkService.serverState();
      List<PlayerSession> players = state.listPlayers();
      if (players.isEmpty()) {
        playersGrid.add(lbl("Waiting for players to connect...", S_TABLE_CELL), 0, 1, 5, 1);
        return;
      }
      int row = 1;
      for (PlayerSession p : players) {
        playersGrid.add(lbl(p.getPlayerId(), S_TABLE_CELL), 0, row);
        playersGrid.add(lbl(p.getPlayerName(), S_TABLE_CELL), 1, row);
        String statusStyle =
            switch (p.getStatus()) {
              case IDLE -> S_TABLE_CELL_IDLE;
              case AWAY -> S_TABLE_CELL_AWAY;
              case WAIT_GAME -> S_TABLE_CELL_WAITGAME;
              default -> S_TABLE_CELL_INGAME;
            };
        playersGrid.add(lbl(p.getStatus().name(), statusStyle), 2, row);
        String gameId = p.getCurrentGameId() != null ? "#" + p.getCurrentGameId() : "-";
        playersGrid.add(lbl(gameId, S_TABLE_CELL), 3, row);
        if (!p.getPlayerId().equals(myId) && p.getStatus() == PlayerStatus.IDLE) {
          Button inviteBtn = mkBtn("Invite", S_BTN_SMALL);
          String pid = p.getPlayerId();
          inviteBtn.setOnAction(e -> invitationPane.handleInvitePlayer(pid));
          playersGrid.add(inviteBtn, 4, row);
        }
        row++;
      }
    } else if (networkService.isConnected()) {
      List<String[]> cached = cachedRemotePlayers;
      if (cached != null && !cached.isEmpty()) {
        int row = 1;
        for (String[] p : cached) {
          playersGrid.add(lbl(p[0], S_TABLE_CELL), 0, row);
          playersGrid.add(lbl(p[1], S_TABLE_CELL), 1, row);
          String ss =
              switch (p[2].toUpperCase(Locale.ROOT)) {
                case "IDLE" -> S_TABLE_CELL_IDLE;
                case "AWAY" -> S_TABLE_CELL_AWAY;
                case "WAIT_GAME" -> S_TABLE_CELL_WAITGAME;
                default -> S_TABLE_CELL_INGAME;
              };
          playersGrid.add(lbl(p[2], ss), 2, row);
          playersGrid.add(lbl("-", S_TABLE_CELL), 3, row);
          if (!p[0].equals(myId) && "IDLE".equalsIgnoreCase(p[2])) {
            Button inviteBtn = mkBtn("Invite", S_BTN_SMALL);
            String pid = p[0];
            inviteBtn.setOnAction(e -> invitationPane.handleInvitePlayer(pid));
            playersGrid.add(inviteBtn, 4, row);
          }
          row++;
        }
      } else {
        playersGrid.add(lbl("Querying server...", S_TABLE_CELL), 0, 1, 5, 1);
      }
      triggerRemotePlayersRefresh();
    } else {
      playersGrid.add(lbl("(not connected)", S_TABLE_CELL), 0, 1, 5, 1);
    }
  }

  private void triggerRemotePlayersRefresh() {
    if (queryingPlayers) {
      return;
    }
    queryingPlayers = true;
    Thread t =
        new Thread(
            () -> {
              try {
                List<String[]> players = networkService.requestPlayers();
                cachedRemotePlayers = players;
              } catch (IOException e) {
                // ignore query failure
              } finally {
                queryingPlayers = false;
              }
            },
            "players-query");
    t.setDaemon(true);
    t.start();
  }

  private void refreshGamesTable() {
    gamesGrid.getChildren().clear();
    gamesGrid.add(lbl("Game", S_TABLE_HDR), 0, 0);
    gamesGrid.add(lbl("Players", S_TABLE_HDR), 1, 0);
    gamesGrid.add(lbl("Status", S_TABLE_HDR), 2, 0);

    ServerStateManager state = networkService.serverState();
    if (state == null) {
      return;
    }
    List<GameSession> games = state.listGames();
    if (games.isEmpty()) {
      gamesGrid.add(lbl("No active games", S_TABLE_CELL), 0, 1, 3, 1);
      return;
    }
    int row = 1;
    for (GameSession g : games) {
      gamesGrid.add(lbl("#" + g.getGameId(), S_TABLE_CELL), 0, row);
      gamesGrid.add(lbl(String.join(", ", g.getPlayerIds()), S_TABLE_CELL), 1, row);
      gamesGrid.add(lbl(g.getStatus().name(), S_TABLE_CELL), 2, row);
      row++;
    }
  }

  // ── Game start listener ───────────────────────────────────────────────────

  private void registerGameStartListener() {
    networkService.setGameListener(
        new NetworkGameListener() {
          @Override
          public void onGameStart(
              String gameId,
              int seed,
              String deckPath,
              String shuffleAlgo,
              List<String> playerNames,
              int myPlayerIndex,
              boolean riverMode,
              boolean blitzMode,
              int blitzTimeMinutes,
              boolean contestMode) {
            GameConfig netConfig =
                new GameConfig.Builder()
                    .seed(seed)
                    .pathOfDeck(deckPath)
                    .shuffleAlgorithm(shuffleAlgo)
                    .riverMode(riverMode)
                    .blitzMode(blitzMode)
                    .blitzTimeMinutes(blitzTimeMinutes)
                    .contestMode(contestMode)
                    .numberOfPlayers(playerNames.size())
                    .guiMode(true)
                    .build();
            Platform.runLater(
                () -> {
                  stopRefresh();
                  onNetworkGame.start(netConfig, playerNames, myPlayerIndex, networkService);
                });
          }

          @Override
          public void onOpponentMove(String command) {}

          @Override
          public void onGameOver() {}

          @Override
          public void onInvitationReceived(String fromName, String fromId, long expiresSec) {
            Platform.runLater(
                () -> invitationPane.onInvitationReceived(fromName, fromId, expiresSec));
          }

          @Override
          public void onInvitationAccepted() {
            Platform.runLater(() -> invitationPane.onInvitationAccepted());
          }

          @Override
          public void onInvitationDeclined(String byName) {
            Platform.runLater(() -> invitationPane.onInvitationDeclined(byName));
          }

          @Override
          public void onInvitationCancelled(String byName) {
            Platform.runLater(() -> invitationPane.onInvitationCancelled(byName));
          }

          @Override
          public void onInvitationExpired() {
            Platform.runLater(() -> invitationPane.onInvitationExpired());
          }
        });
  }
}
