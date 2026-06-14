package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;
import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class MainMenuPaneExtendedTest {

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
  void testConstruction() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            MainMenuPane pane =
                new MainMenuPane(config, (gc, count) -> {}, null, () -> {}, l -> {});
            assertNotNull(pane);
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
  void testLblFactory() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            Method lbl = MainMenuPane.class.getDeclaredMethod("lbl", String.class, String.class);
            lbl.setAccessible(true);
            Label label = (Label) lbl.invoke(null, "Test", "-fx-font-size: 14px;");
            assertNotNull(label);
            assertTrue(label.getText().equals("Test"));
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
  void testWoodSepFactory() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            Method woodSep = MainMenuPane.class.getDeclaredMethod("woodSep");
            woodSep.setAccessible(true);
            Object sep = woodSep.invoke(null);
            assertNotNull(sep);
            assertTrue(sep instanceof Separator);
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
  void testHandlePlayDefaultConfig() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    AtomicReference<GameConfig> capturedConfig = new AtomicReference<>();
    AtomicReference<Integer> capturedCount = new AtomicReference<>();

    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            BiConsumer<GameConfig, Integer> onPlay =
                (gc, count) -> {
                  capturedConfig.set(gc);
                  capturedCount.set(count);
                };
            MainMenuPane pane = new MainMenuPane(config, onPlay, null, () -> {}, l -> {});

            Method handlePlay = MainMenuPane.class.getDeclaredMethod("handlePlay");
            handlePlay.setAccessible(true);
            handlePlay.invoke(pane);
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
    assertNotNull(capturedConfig.get());
    assertNotNull(capturedCount.get());
    assertTrue(capturedCount.get() >= 2);
  }

  @Test
  void testRebuildPlayerGrid() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).build();
            MainMenuPane pane =
                new MainMenuPane(config, (gc, count) -> {}, null, () -> {}, l -> {});

            Method rebuild = MainMenuPane.class.getDeclaredMethod("rebuildPlayerGrid", int.class);
            rebuild.setAccessible(true);
            rebuild.invoke(pane, 4);
            // Check aiCheckboxes size
            Field aiField = MainMenuPane.class.getDeclaredField("aiCheckboxes");
            aiField.setAccessible(true);
            java.util.List<?> checkboxes = (java.util.List<?>) aiField.get(pane);
            assertTrue(checkboxes.size() >= 4);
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
  void testConstructionWithBlitzMode() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config =
                new GameConfig.Builder().seed(42).blitzMode(true).blitzTimeMinutes(10).build();
            MainMenuPane pane =
                new MainMenuPane(config, (gc, count) -> {}, null, () -> {}, l -> {});
            assertNotNull(pane);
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
  void testConstructionWithRiverMode() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            GameConfig config = new GameConfig.Builder().seed(42).riverMode(true).build();
            MainMenuPane pane =
                new MainMenuPane(config, (gc, count) -> {}, null, () -> {}, l -> {});
            assertNotNull(pane);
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
