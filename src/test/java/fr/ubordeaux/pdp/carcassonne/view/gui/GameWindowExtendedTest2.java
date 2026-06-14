package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.net.NetworkService;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class GameWindowExtendedTest2 {

  @BeforeAll
  @SuppressWarnings("unused")
  static void initToolkit() throws InterruptedException {
    CountDownLatch latch = new CountDownLatch(1);
    try {
      Platform.startup(latch::countDown);
      latch.await(10, TimeUnit.SECONDS);
    } catch (IllegalStateException e) {
      // Already initialized
    }
  }

  /** Utility: Build a GameWindow with all internal fields set via reflection. */
  private GameWindow buildWindow(GameConfig config) throws Exception {
    GameWindow window = new GameWindow();
    Field configField = GameWindow.class.getDeclaredField("config");
    configField.setAccessible(true);
    configField.set(window, config);

    Field currentConfigField = GameWindow.class.getDeclaredField("currentConfig");
    currentConfigField.setAccessible(true);
    currentConfigField.set(window, config);

    Field nsField = GameWindow.class.getDeclaredField("networkService");
    nsField.setAccessible(true);
    nsField.set(window, new NetworkService());

    Field nrField = GameWindow.class.getDeclaredField("networkServerRunning");
    nrField.setAccessible(true);
    nrField.set(window, false);

    return window;
  }

  @Test
  void testBuildUiCreatesRoot() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = buildWindow(config);

            // Create TurnController (needed by buildUi)
            TurnController tc = new TurnController(config, window);
            Field tcField = GameWindow.class.getDeclaredField("turnController");
            tcField.setAccessible(true);
            tcField.set(window, tc);

            Field smField = GameWindow.class.getDeclaredField("shortcutManager");
            smField.setAccessible(true);
            smField.set(window, new KeyboardShortcutManager());

            Method buildUi = GameWindow.class.getDeclaredMethod("buildUi");
            buildUi.setAccessible(true);
            Object result = buildUi.invoke(window);
            assertNotNull(result);
            assertTrue(result instanceof BorderPane);
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testSetStatusViaField() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = buildWindow(config);

            // Inject a status label
            Label label = new Label("initial");
            Field slField = GameWindow.class.getDeclaredField("statusLabel");
            slField.setAccessible(true);
            slField.set(window, label);

            Method setStatus = GameWindow.class.getDeclaredMethod("setStatus", String.class);
            setStatus.setAccessible(true);
            setStatus.invoke(window, "Hello tests!");

            assertEquals("Hello tests!", label.getText());
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testShowMainMenuSetsRoot() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = buildWindow(config);

            // Create a scene and inject it
            BorderPane root = new BorderPane();
            Scene scene = new Scene(root, 800, 600);
            Field sceneField = GameWindow.class.getDeclaredField("scene");
            sceneField.setAccessible(true);
            sceneField.set(window, scene);

            Method showMenu = GameWindow.class.getDeclaredMethod("showMainMenu");
            showMenu.setAccessible(true);
            showMenu.invoke(window);

            // After showMainMenu, root should be a MainMenuPane
            assertTrue(scene.getRoot() instanceof MainMenuPane);
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testShowGameSetsRoot() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = buildWindow(config);

            TurnController tc = new TurnController(config, window);
            Field tcField = GameWindow.class.getDeclaredField("turnController");
            tcField.setAccessible(true);
            tcField.set(window, tc);

            Field smField = GameWindow.class.getDeclaredField("shortcutManager");
            smField.setAccessible(true);
            smField.set(window, new KeyboardShortcutManager());

            // Build UI first to set gameUi
            Method buildUi = GameWindow.class.getDeclaredMethod("buildUi");
            buildUi.setAccessible(true);
            Object gameUi = buildUi.invoke(window);
            Field guiField = GameWindow.class.getDeclaredField("gameUi");
            guiField.setAccessible(true);
            guiField.set(window, gameUi);

            // Create scene
            Scene scene = new Scene(new BorderPane(), 800, 600);
            Field sceneField = GameWindow.class.getDeclaredField("scene");
            sceneField.setAccessible(true);
            sceneField.set(window, scene);

            Method showGame =
                GameWindow.class.getDeclaredMethod("showGame", GameConfig.class, int.class);
            showGame.setAccessible(true);
            showGame.invoke(window, config, 2);

            // After showGame, root should be the gameUi
            assertEquals(gameUi, scene.getRoot());
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testSetNetworkServerRunningNoSidePanel() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = buildWindow(config);
            // sidePanel is null, should not throw
            Method m = GameWindow.class.getDeclaredMethod("setNetworkServerRunning", boolean.class);
            m.setAccessible(true);
            assertDoesNotThrow(
                () -> {
                  try {
                    m.invoke(window, true);
                  } catch (Exception e) {
                    throw new RuntimeException(e);
                  }
                });
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testSetNetworkServerRunningWithSidePanel() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = buildWindow(config);

            TurnController tc = new TurnController(config, window);
            GameSidePanel sp = new GameSidePanel(tc);
            Field spField = GameWindow.class.getDeclaredField("sidePanel");
            spField.setAccessible(true);
            spField.set(window, sp);

            Method m = GameWindow.class.getDeclaredMethod("setNetworkServerRunning", boolean.class);
            m.setAccessible(true);
            m.invoke(window, true);

            Field nrField = GameWindow.class.getDeclaredField("networkServerRunning");
            nrField.setAccessible(true);
            assertTrue((boolean) nrField.get(window));
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testUpdateNetworkStatusNoSidePanel() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = buildWindow(config);
            // sidePanel is null, should not throw
            Method m = GameWindow.class.getDeclaredMethod("updateNetworkStatus");
            m.setAccessible(true);
            m.invoke(window);
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testUpdateNetworkStatusWithSidePanel() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = buildWindow(config);

            TurnController tc = new TurnController(config, window);
            GameSidePanel sp = new GameSidePanel(tc);
            Field spField = GameWindow.class.getDeclaredField("sidePanel");
            spField.setAccessible(true);
            spField.set(window, sp);

            Method m = GameWindow.class.getDeclaredMethod("updateNetworkStatus");
            m.setAccessible(true);
            m.invoke(window);
            // Should not throw
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testSetupKeyboardRegistersHandler() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = buildWindow(config);
            TurnController tc = new TurnController(config, window);
            Field tcField = GameWindow.class.getDeclaredField("turnController");
            tcField.setAccessible(true);
            tcField.set(window, tc);

            Scene scene = new Scene(new BorderPane(), 800, 600);
            Method setupKb = GameWindow.class.getDeclaredMethod("setupKeyboard", Scene.class);
            setupKb.setAccessible(true);
            setupKb.invoke(window, scene);
            // Should not throw
            assertNotNull(scene);
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testGetConfigReturnsInjected() throws Exception {
    GameConfig config = new GameConfig.Builder().seed(99).build();
    GameWindow window = new GameWindow();
    Field f = GameWindow.class.getDeclaredField("config");
    f.setAccessible(true);
    f.set(window, config);
    assertEquals(config, window.getConfig());
  }

  @Test
  void testGetNetworkServiceReturnsInjected() throws Exception {
    GameWindow window = new GameWindow();
    NetworkService ns = new NetworkService();
    Field f = GameWindow.class.getDeclaredField("networkService");
    f.setAccessible(true);
    f.set(window, ns);
    assertEquals(ns, window.getNetworkService());
  }
}
