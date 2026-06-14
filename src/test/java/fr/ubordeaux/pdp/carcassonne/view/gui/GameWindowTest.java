package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Test class for GameWindow and related GUI components.
 *
 * <p>Note: Some tests are limited because JavaFX Application.launch() can only be called once per
 * JVM instance. Full GUI testing would require TestFX framework.
 */
class GameWindowTest {

  private GameConfig testConfig;

  @TempDir Path tempDir;

  @BeforeAll
  @SuppressWarnings("unused")
  static void initToolkit() throws InterruptedException {
    CountDownLatch latch = new CountDownLatch(1);
    try {
      Platform.startup(latch::countDown);
      latch.await(10, TimeUnit.SECONDS);
    } catch (IllegalStateException e) {
      // Toolkit already initialized (e.g. from another test class)
    }
  }

  @BeforeEach
  @SuppressWarnings("unused")
  void setUp() {
    testConfig =
        new GameConfig.Builder()
            .guiMode(true)
            .numberOfPlayers(2)
            .seed(12345)
            .shuffleAlgorithm("fisher-yates")
            .verbose(false)
            .debug(false)
            .build();
  }

  @AfterEach
  @SuppressWarnings("unused")
  void tearDown() {
    testConfig = null;
  }

  @Test
  void testGameWindowCreation() {
    GameWindow window = new GameWindow();
    assertNotNull(window);
  }

  @Test
  void testGameConfigForGui() {
    assertTrue(testConfig.isGuiMode());
    assertEquals(2, testConfig.getNumberOfPlayers());
    assertEquals(12345, testConfig.getSeed());
    assertEquals("fisher-yates", testConfig.getShuffleAlgorithm());
  }

  @Test
  void testGameConfigWithBlitzMode() {
    GameConfig blitzConfig =
        new GameConfig.Builder().guiMode(true).blitzMode(true).blitzTimeMinutes(10).build();

    assertTrue(blitzConfig.isGuiMode());
    assertTrue(blitzConfig.isBlitzMode());
    assertEquals(10, blitzConfig.getBlitzTimeMinutes());
  }

  @Test
  void testGameConfigWithRiverMode() {
    GameConfig riverConfig = new GameConfig.Builder().guiMode(true).riverMode(true).build();

    assertTrue(riverConfig.isGuiMode());
    assertTrue(riverConfig.isRiverMode());
  }

  @Test
  void testKeyboardShortcutManagerCreation() {
    KeyboardShortcutManager manager = new KeyboardShortcutManager();
    assertNotNull(manager);
  }

  @Test
  void testKeyboardShortcutManagerDefaultShortcuts() {
    KeyboardShortcutManager manager = new KeyboardShortcutManager();

    // Test that default shortcuts exist
    assertNotNull(manager.getShortcut("newGame"));
    assertNotNull(manager.getShortcut("loadGame"));
    assertNotNull(manager.getShortcut("saveGame"));
    assertNotNull(manager.getShortcut("configuration"));
    assertNotNull(manager.getShortcut("info"));
    assertNotNull(manager.getShortcut("quit"));
    assertNotNull(manager.getShortcut("undo"));
    assertNotNull(manager.getShortcut("redo"));
    assertNotNull(manager.getShortcut("pause"));
    assertNotNull(manager.getShortcut("hint"));
  }

  @Test
  void testKeyboardShortcutManagerGetAllShortcuts() {
    KeyboardShortcutManager manager = new KeyboardShortcutManager();
    var shortcuts = manager.getAllShortcuts();

    assertNotNull(shortcuts);
    assertTrue(shortcuts.size() >= 10); // At least 10 default shortcuts
  }

  @Test
  void testKeyboardShortcutManagerSetShortcut() {
    KeyboardShortcutManager manager = new KeyboardShortcutManager();

    KeyCodeCombination newShortcut =
        new KeyCodeCombination(KeyCode.F1, KeyCombination.CONTROL_DOWN);
    manager.setShortcut("newGame", newShortcut);

    assertEquals(newShortcut, manager.getShortcut("newGame"));
  }

  @Test
  void testKeyboardShortcutManagerResetToDefaults() {
    KeyboardShortcutManager manager = new KeyboardShortcutManager();

    // Change a shortcut
    KeyCodeCombination customShortcut =
        new KeyCodeCombination(KeyCode.F5, KeyCombination.CONTROL_DOWN);
    manager.setShortcut("newGame", customShortcut);

    // Reset to defaults
    manager.resetToDefaults();

    // Verify it's back to default (Ctrl+N)
    KeyCodeCombination defaultShortcut = manager.getShortcut("newGame");
    assertNotNull(defaultShortcut);
    assertEquals(KeyCode.N, defaultShortcut.getCode());
  }

  @Test
  void testGameBoardPaneCreation() {
    GameBoardPane boardPane = new GameBoardPane();
    assertNotNull(boardPane);
  }

  @Test
  void testConfigurationDialogCreationRequirements() {
    // Configuration dialog requires a Stage, which requires JavaFX to be running
    // We can only verify that the class exists and is loadable
    try {
      Class<?> dialogClass =
          Class.forName("fr.ubordeaux.pdp.carcassonne.view.gui.ConfigurationDialog");
      assertNotNull(dialogClass);
    } catch (ClassNotFoundException e) {
      fail("ConfigurationDialog class should exist");
    }
  }

  @Test
  void testGameConfigWithVerboseAndDebug() {
    GameConfig verboseConfig =
        new GameConfig.Builder().guiMode(true).verbose(true).debug(true).numberOfPlayers(4).build();

    assertTrue(verboseConfig.isVerbose());
    assertTrue(verboseConfig.isDebug());
    assertEquals(4, verboseConfig.getNumberOfPlayers());
  }

  @Test
  void testGameConfigWithSaveFilePath() throws IOException {
    Path saveFile = tempDir.resolve("test.save");
    Files.writeString(saveFile, "# Test save");

    GameConfig config =
        new GameConfig.Builder().guiMode(true).saveFilePath(saveFile.toString()).build();

    assertEquals(saveFile.toString(), config.getSaveFilePath());
  }

  @Test
  void testGameConfigCombinedModes() {
    GameConfig combinedConfig =
        new GameConfig.Builder()
            .guiMode(true)
            .blitzMode(true)
            .blitzTimeMinutes(15)
            .riverMode(true)
            .verbose(true)
            .numberOfPlayers(3)
            .seed(99999)
            .build();

    assertTrue(combinedConfig.isGuiMode());
    assertTrue(combinedConfig.isBlitzMode());
    assertEquals(15, combinedConfig.getBlitzTimeMinutes());
    assertTrue(combinedConfig.isRiverMode());
    assertTrue(combinedConfig.isVerbose());
    assertEquals(3, combinedConfig.getNumberOfPlayers());
    assertEquals(99999, combinedConfig.getSeed());
  }

  @Test
  void testKeyboardShortcutPersistenceFileCreation() throws IOException {
    KeyboardShortcutManager manager = new KeyboardShortcutManager();

    // Set a custom shortcut to trigger save
    KeyCodeCombination customShortcut =
        new KeyCodeCombination(KeyCode.F2, KeyCombination.CONTROL_DOWN);
    manager.setShortcut("hint", customShortcut);

    // Check that the shortcuts config directory structure can be created
    String configPath = System.getProperty("user.home") + "/.carcassonne";
    File configDir = new File(configPath);

    // The directory should exist or be creatable
    assertTrue(configDir.exists() || configDir.mkdirs());
  }

  @Test
  void testKeyboardShortcutDefaultValues() {
    KeyboardShortcutManager manager = new KeyboardShortcutManager();

    // Verify specific default shortcuts
    KeyCodeCombination newGameShortcut = manager.getShortcut("newGame");
    assertEquals(KeyCode.N, newGameShortcut.getCode());
    assertEquals(KeyCombination.ModifierValue.DOWN, newGameShortcut.getControl());

    KeyCodeCombination quitShortcut = manager.getShortcut("quit");
    assertEquals(KeyCode.Q, quitShortcut.getCode());
    assertEquals(KeyCombination.ModifierValue.DOWN, quitShortcut.getControl());

    KeyCodeCombination undoShortcut = manager.getShortcut("undo");
    assertEquals(KeyCode.U, undoShortcut.getCode());
    assertEquals(KeyCombination.ModifierValue.DOWN, undoShortcut.getControl());
  }

  @Test
  void testMultipleKeyboardShortcutManagerInstances() {
    KeyboardShortcutManager manager1 = new KeyboardShortcutManager();
    KeyboardShortcutManager manager2 = new KeyboardShortcutManager();

    assertNotNull(manager1);
    assertNotNull(manager2);

    // Both should have the same default shortcuts initially
    assertEquals(
        manager1.getShortcut("newGame").getCode(), manager2.getShortcut("newGame").getCode());
  }

  @Test
  void testGameConfigDefaults() {
    GameConfig defaultConfig = new GameConfig.Builder().build();

    assertFalse(defaultConfig.isGuiMode());
    assertFalse(defaultConfig.isBlitzMode());
    assertFalse(defaultConfig.isRiverMode());
    assertFalse(defaultConfig.isContestMode());
    assertFalse(defaultConfig.isVerbose());
    assertFalse(defaultConfig.isDebug());
    assertEquals(2, defaultConfig.getNumberOfPlayers());
    assertEquals("fisher-yates", defaultConfig.getShuffleAlgorithm());
    assertEquals(-1, defaultConfig.getSeed());
  }

  @Test
  void testGameBoardPaneNotNull() {
    GameBoardPane pane = new GameBoardPane();
    assertNotNull(pane);
    assertNotNull(pane.getChildren());
  }

  // ── MainMenuPane construction ─────────────────────────────

  @Test
  void testMainMenuPaneCreation() {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    MainMenuPane pane = new MainMenuPane(config, (c, n) -> {}, null, () -> {}, l -> {});
    assertNotNull(pane);
  }

  @Test
  void testMainMenuPaneWithBlitzConfig() {
    GameConfig config =
        new GameConfig.Builder().seed(42).blitzMode(true).blitzTimeMinutes(10).build();
    MainMenuPane pane = new MainMenuPane(config, (c, n) -> {}, null, () -> {}, l -> {});
    assertNotNull(pane);
  }

  @Test
  void testMainMenuPaneWithRiverConfig() {
    GameConfig config = new GameConfig.Builder().seed(42).riverMode(true).build();
    MainMenuPane pane = new MainMenuPane(config, (c, n) -> {}, null, () -> {}, l -> {});
    assertNotNull(pane);
  }

  // ── TurnController construction ───────────────────────────

  @Test
  void testTurnControllerCreation() {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameWindow window = new GameWindow();
    TurnController tc = new TurnController(config, window);
    assertNotNull(tc);
  }

  // ── GameSidePanel construction ────────────────────────────

  @Test
  void testGameSidePanelCreation() {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameWindow window = new GameWindow();
    TurnController tc = new TurnController(config, window);
    GameSidePanel panel = new GameSidePanel(tc);
    assertNotNull(panel.getPanel());
  }

  @Test
  void testGameSidePanelInitialState() {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameWindow window = new GameWindow();
    TurnController tc = new TurnController(config, window);
    GameSidePanel panel = new GameSidePanel(tc);
    // updatePlayerInfo with null engine should not throw
    panel.updatePlayerInfo(null, null, null, null);
    assertNotNull(panel.getPanel());
  }

  // ── BoardRenderer drawEmptyGrid ───────────────────────────

  @Test
  void testBoardRendererDrawEmptyGrid() {
    javafx.scene.canvas.Canvas canvas = new javafx.scene.canvas.Canvas(900, 900);
    javafx.scene.layout.Pane pane = new javafx.scene.layout.Pane(canvas);
    BoardCoordinateHelper coords = new BoardCoordinateHelper();
    BoardRenderer renderer = new BoardRenderer(canvas, pane, coords);
    renderer.drawEmptyGrid();
    assertNotNull(renderer);
  }

  // ── GameBoardPane methods ──────────────────────────────────

  @Test
  void testGameBoardPaneRender() {
    GameBoardPane pane = new GameBoardPane();
    // render with no engine should not throw
    pane.render();
    assertNotNull(pane);
  }

  @Test
  void testGameBoardPaneSetEngine() throws IOException {
    GameBoardPane pane = new GameBoardPane();
    GameEngine engine = new GameEngine(new GameConfig.Builder().seed(1).build());
    pane.setEngine(engine);
    assertNotNull(pane);
  }

  @Test
  void testGameBoardPaneWithListener() {
    GameBoardPane pane = new GameBoardPane(null);
    assertNotNull(pane);
  }

  @Test
  void testGameBoardPaneSetPhaseNullEngine() {
    GameBoardPane pane = new GameBoardPane();
    pane.setPhase(fr.ubordeaux.pdp.carcassonne.model.TurnPhase.AWAIT_DRAW, null, null);
    assertNotNull(pane);
  }

  @Test
  void testGameBoardPaneSetPhaseAwaitPlace() {
    GameBoardPane pane = new GameBoardPane();
    pane.setPhase(fr.ubordeaux.pdp.carcassonne.model.TurnPhase.AWAIT_PLACE, null, null);
    assertNotNull(pane);
  }

  @Test
  void testGameBoardPaneSetPhaseAwaitMeeple() {
    GameBoardPane pane = new GameBoardPane();
    pane.setPhase(
        fr.ubordeaux.pdp.carcassonne.model.TurnPhase.AWAIT_MEEPLE,
        null,
        new fr.ubordeaux.pdp.carcassonne.model.Position(0, 0));
    assertNotNull(pane);
  }

  @Test
  void testGameBoardPaneSetHintPosition() {
    GameBoardPane pane = new GameBoardPane();
    pane.setHintPosition(new fr.ubordeaux.pdp.carcassonne.model.Position(1, 1));
    assertNotNull(pane);
  }

  @Test
  void testGameBoardPaneSetHintPositionNull() {
    GameBoardPane pane = new GameBoardPane();
    pane.setHintPosition(null);
    assertNotNull(pane);
  }

  @Test
  void testGameBoardPaneSetInteractionListener() {
    GameBoardPane pane = new GameBoardPane();
    pane.setInteractionListener(null);
    assertNotNull(pane);
  }

  @Test
  void testGameBoardPaneCoordinateMethods() {
    GameBoardPane pane = new GameBoardPane();
    double cx = pane.toCanvasX(0);
    double cy = pane.toCanvasY(0);
    assertTrue(cx > 0);
    assertTrue(cy > 0);
  }

  @Test
  void testGameBoardPaneBoardOriginOnCanvas() {
    GameBoardPane pane = new GameBoardPane();
    double[] origin = pane.boardOriginOnCanvas();
    assertNotNull(origin);
    assertEquals(2, origin.length);
  }

  @Test
  void testGameBoardPaneCanvasDimensions() {
    GameBoardPane pane = new GameBoardPane();
    double w = pane.canvasWidth();
    double h = pane.canvasHeight();
    assertTrue(w > 0);
    assertTrue(h > 0);
  }

  @Test
  void testGameBoardPaneRenderWithEngine() throws IOException {
    GameBoardPane pane = new GameBoardPane();
    GameEngine engine = new GameEngine(new GameConfig.Builder().seed(1).build());
    pane.setEngine(engine);
    pane.render();
    assertNotNull(pane);
  }

  // ── MainMenuPane children ──────────────────────────────────

  @Test
  void testMainMenuPaneHasChildren() {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    MainMenuPane pane = new MainMenuPane(config, (c, n) -> {}, null, () -> {}, l -> {});
    assertNotNull(pane.getChildren());
    assertFalse(pane.getChildren().isEmpty());
  }

  @Test
  void testMainMenuPaneWithContestMode() {
    GameConfig config = new GameConfig.Builder().seed(42).contestMode(true).build();
    MainMenuPane pane = new MainMenuPane(config, (c, n) -> {}, null, () -> {}, l -> {});
    assertNotNull(pane);
  }

  // ── ConfigurationDialog class loadable ──────────────────────

  @Test
  void testGameConfigurationDialogClassLoadable() {
    try {
      Class<?> dialogClass =
          Class.forName("fr.ubordeaux.pdp.carcassonne.view.gui.GameConfigurationDialog");
      assertNotNull(dialogClass);
    } catch (ClassNotFoundException e) {
      fail("GameConfigurationDialog class should exist");
    }
  }
}
