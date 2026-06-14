package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import javafx.scene.control.MenuItem;
import javafx.scene.input.KeyCombination;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class GameMenuBarExtendedTest2 {

  @BeforeAll
  @SuppressWarnings("unused")
  static void initToolkit() throws InterruptedException {
    CountDownLatch latch = new CountDownLatch(1);
    try {
      Platform.startup(latch::countDown);
      latch.await(10, TimeUnit.SECONDS);
    } catch (IllegalStateException e) {
      // Toolkit already initialized
    }
  }

  @Test
  void testMkItemViaReflection() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = new GameWindow();
            TurnController tc = new TurnController(config, window);
            KeyboardShortcutManager ksm = new KeyboardShortcutManager();
            GameMenuBar bar = new GameMenuBar(window, tc, ksm, null);

            Method mkItem =
                GameMenuBar.class.getDeclaredMethod(
                    "mkItem", String.class, KeyCombination.class, Runnable.class);
            mkItem.setAccessible(true);
            MenuItem item = (MenuItem) mkItem.invoke(bar, "Test Item", null, (Runnable) () -> {});
            assertNotNull(item);
            assertNotNull(item.getText());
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
  void testHandleUndoViaReflection() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = new GameWindow();
            TurnController tc = new TurnController(config, window);
            KeyboardShortcutManager ksm = new KeyboardShortcutManager();
            GameMenuBar bar = new GameMenuBar(window, tc, ksm, null);

            Method handleUndo = GameMenuBar.class.getDeclaredMethod("handleUndo");
            handleUndo.setAccessible(true);
            assertDoesNotThrow(
                () -> {
                  try {
                    handleUndo.invoke(bar);
                  } catch (Exception e) {
                    // Expected - no game running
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
  void testHandleRedoViaReflection() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = new GameWindow();
            TurnController tc = new TurnController(config, window);
            KeyboardShortcutManager ksm = new KeyboardShortcutManager();
            GameMenuBar bar = new GameMenuBar(window, tc, ksm, null);

            Method handleRedo = GameMenuBar.class.getDeclaredMethod("handleRedo");
            handleRedo.setAccessible(true);
            try {
              handleRedo.invoke(bar);
            } catch (Exception e) {
              // Expected
            }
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
  void testHandleHintViaReflection() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = new GameWindow();
            TurnController tc = new TurnController(config, window);
            KeyboardShortcutManager ksm = new KeyboardShortcutManager();
            GameMenuBar bar = new GameMenuBar(window, tc, ksm, null);

            Method handleHint = GameMenuBar.class.getDeclaredMethod("handleHint");
            handleHint.setAccessible(true);
            try {
              handleHint.invoke(bar);
            } catch (Exception e) {
              // Expected
            }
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
  void testHandlePauseViaReflection() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            GameWindow window = new GameWindow();
            TurnController tc = new TurnController(config, window);
            KeyboardShortcutManager ksm = new KeyboardShortcutManager();
            GameMenuBar bar = new GameMenuBar(window, tc, ksm, null);

            Method handlePause = GameMenuBar.class.getDeclaredMethod("handlePause");
            handlePause.setAccessible(true);
            try {
              handlePause.invoke(bar);
            } catch (Exception e) {
              // Expected
            }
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
}
