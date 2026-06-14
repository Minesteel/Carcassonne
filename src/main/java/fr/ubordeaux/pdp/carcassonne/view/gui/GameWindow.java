package fr.ubordeaux.pdp.carcassonne.view.gui;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.config.I18n;
import fr.ubordeaux.pdp.carcassonne.net.NetworkService;
import java.util.Locale;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Translate;
import javafx.stage.Screen;
import javafx.stage.Stage;

/**
 * Main GUI window for the Carcassonne game.
 *
 * <p>Layout:
 *
 * <pre>
 *   +---------------------------------------+
 *   |  Menu bar                             |
 *   +----------+----------------------------+
 *   | Left     |  Board (ScrollPane)        |
 *   |  players |                            |
 *   |  tile    |                            |
 *   |  buttons |                            |
 *   +----------+----------------------------+
 *   |  Status bar                           |
 *   +---------------------------------------+
 * </pre>
 *
 * <p>Delegates turn flow to {@link TurnController}, menu actions to {@link GameMenuBar}, left panel
 * to {@link GameSidePanel}, and zoom/pan to {@link ZoomPanHandler}.
 */
public class GameWindow extends Application {

  private static GameConfig staticConfig;

  private GameConfig config;
  private GameConfig currentConfig;
  private KeyboardShortcutManager shortcutManager;
  private Stage primaryStage;
  private Scene scene;
  private BorderPane gameUi;

  private TurnController turnController;
  private GameMenuBar menuBar;
  private GameSidePanel sidePanel;
  private ZoomPanHandler zoomPan;

  private GameBoardPane boardPane;
  private Label statusLabel;

  // ── Network support ───────────────────────────────────────────────────────
  private NetworkService networkService;
  private boolean networkServerRunning;

  /** Start the GUI with the given configuration (called from Main). */
  public void start(GameConfig config) {
    GameWindow.staticConfig = config;
    launch();
  }

  @Override
  public void start(Stage primaryStage) {
    this.primaryStage = primaryStage;
    this.config = (staticConfig != null) ? staticConfig : new GameConfig.Builder().build();
    this.currentConfig = this.config;
    this.shortcutManager = new KeyboardShortcutManager();
    this.networkService = new NetworkService();
    this.networkService.setOutput(!this.config.isVerbose());
    this.networkServerRunning = false;

    turnController = new TurnController(config, this);
    turnController.setOnGameOver(this::showMainMenu);
    gameUi = buildUi();

    primaryStage.setTitle("Carcassonne");
    primaryStage.setResizable(true);
    primaryStage.setMinWidth(700);
    primaryStage.setMinHeight(500);
    scene =
        new Scene(
            new MainMenuPane(
                config, this::showGame, networkService, this::showLobby, this::switchLanguage));
    primaryStage.setWidth(1120);
    primaryStage.setHeight(740);
    setupKeyboard(scene);
    primaryStage.setScene(scene);
    primaryStage.setOnCloseRequest(
        ev -> {
          ev.consume();
          menuBar.handleQuit();
        });

    // Workaround for Linux/WSL2: maximize does not resize the stage correctly.
    // Manually set stage bounds to the screen's visual bounds on maximize.
    primaryStage
        .maximizedProperty()
        .addListener(
            (obs, wasMax, isMax) -> {
              if (isMax) {
                Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
                primaryStage.setX(bounds.getMinX());
                primaryStage.setY(bounds.getMinY());
                primaryStage.setWidth(bounds.getWidth());
                primaryStage.setHeight(bounds.getHeight());
              }
            });

    primaryStage.show();
  }

  /** Swaps the scene to the main menu, rebuilding it with the last-used config. */
  void showMainMenu() {
    if (turnController.isNetworkMode()) {
      turnController.leaveNetworkGame();
    }
    scene.setRoot(
        new MainMenuPane(
            currentConfig, this::showGame, networkService, this::showLobby, this::switchLanguage));
  }

  /** Swaps the scene to the game UI and starts a new game with the given config. */
  void showGame(GameConfig newConfig, int numPlayers) {
    currentConfig = newConfig;
    scene.setRoot(gameUi);
    turnController.startNewGame(newConfig, numPlayers);
  }

  /** Swaps the scene to the multiplayer lobby. */
  void showLobby() {
    scene.setRoot(
        new MultiplayerLobbyPane(
            networkService, this::showMainMenu, this::showGame, this::showNetworkGame));
  }

  /** Swaps the scene to the game UI and starts a networked game with the given parameters. */
  void showNetworkGame(
      GameConfig netConfig,
      java.util.List<String> playerNames,
      int myIndex,
      NetworkService service) {
    currentConfig = netConfig;
    scene.setRoot(gameUi);
    turnController.startNetworkGame(netConfig, playerNames, myIndex, service);
  }

  private BorderPane buildUi() {
    final BorderPane root = new BorderPane();

    sidePanel = new GameSidePanel(turnController);
    turnController.setSidePanel(sidePanel);

    boardPane = new GameBoardPane(turnController);
    turnController.setBoardPane(boardPane);

    Scale boardScale = new Scale(1, 1, 0, 0);
    Translate boardTranslate = new Translate(0, 0);
    Group boardGroup = new Group(boardPane);
    boardGroup.getTransforms().addAll(boardTranslate, boardScale);
    boardGroup.setManaged(false);

    Pane viewContainer = new Pane(boardGroup);
    viewContainer.setStyle("-fx-background-color:#2d4a2d;");
    Rectangle clip = new Rectangle();
    viewContainer.setClip(clip);
    viewContainer
        .layoutBoundsProperty()
        .addListener(
            (obs, o, n) -> {
              clip.setWidth(n.getWidth());
              clip.setHeight(n.getHeight());
            });

    zoomPan = new ZoomPanHandler(boardPane, viewContainer, boardGroup, boardScale, boardTranslate);
    turnController.setZoomPan(zoomPan);

    menuBar = new GameMenuBar(this, turnController, shortcutManager, primaryStage);

    root.setTop(menuBar.build());
    root.setLeft(sidePanel.getPanel());
    root.setCenter(viewContainer);

    statusLabel = new Label(I18n.t("gui.status.welcome"));
    statusLabel.setMaxWidth(Double.MAX_VALUE);
    statusLabel.setPadding(new Insets(5, 10, 5, 10));
    statusLabel.setStyle(
        "-fx-background-color:#0e1a0e;" + " -fx-text-fill:#ccffcc; -fx-font-size:13px;");
    root.setBottom(statusLabel);
    return root;
  }

  @SuppressWarnings("checkstyle:Indentation")
  private void setupKeyboard(Scene scene) {
    scene.addEventFilter(
        javafx.scene.input.KeyEvent.KEY_PRESSED,
        e -> {
          switch (e.getCode()) {
            case D -> turnController.handleDraw();
            case R -> {
              if (!e.isControlDown()) {
                turnController.handleRotateClockwise();
              }
            }
            case SPACE -> {
              turnController.handleSkipMeeple();
              e.consume();
            }
            default -> { }
          }
        });
  }

  /**
   * Sets the text of the bottom status bar.
   *
   * @param msg the message to display
   */
  void setStatus(String msg) {
    statusLabel.setText(msg);
  }

  /** Returns the primary stage. */
  Stage getStage() {
    return primaryStage;
  }

  /**
   * Adds a node to the game UI as a floating overlay (for drag visuals).
   *
   * @param node the node to overlay
   */
  void addOverlay(Node node) {
    if (gameUi != null && !gameUi.getChildren().contains(node)) {
      gameUi.getChildren().add(node);
    }
  }

  /**
   * Removes a floating overlay node from the game UI.
   *
   * @param node the node to remove
   */
  void removeOverlay(Node node) {
    if (gameUi != null) {
      gameUi.getChildren().remove(node);
    }
  }

  /**
   * Displays an error alert with the given message.
   *
   * @param msg the error message
   */
  void showError(String msg) {
    new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
  }

  /**
   * Returns the game configuration.
   *
   * @return the config
   */
  GameConfig getConfig() {
    return config;
  }

  /**
   * Returns the network service for handling network operations.
   *
   * @return the network service
   */
  NetworkService getNetworkService() {
    return networkService;
  }

  /**
   * Sets the network server running state and updates the side panel accordingly.
   *
   * @param running true if server is running, false otherwise
   */
  void setNetworkServerRunning(boolean running) {
    this.networkServerRunning = running;
    if (sidePanel != null) {
      sidePanel.updateNetworkStatus(networkServerRunning, networkService.isConnected());
    }
  }

  /** Updates the side panel network status when client connection changes. */
  void updateNetworkStatus() {
    if (sidePanel != null) {
      sidePanel.updateNetworkStatus(networkServerRunning, networkService.isConnected());
    }
  }

  /**
   * Switches the active language at runtime and refreshes all UI labels.
   *
   * @param locale the new locale to activate
   */
  void switchLanguage(Locale locale) {
    I18n.setLocale(locale);
    if (gameUi != null && scene.getRoot() == gameUi) {
      gameUi.setTop(menuBar.build());
      sidePanel.refreshLabels();
      turnController.refresh();
    } else {
      showMainMenu();
    }
  }
}
