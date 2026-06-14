package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class GameConfigurationDialogTest {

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

  private GameConfigurationDialog createOnFxThread(GameConfig config) throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<GameConfigurationDialog> ref = new AtomicReference<>();
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            ref.set(new GameConfigurationDialog(null, config));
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
    return ref.get();
  }

  @Test
  void testConstructWithDefaultConfig() throws Exception {
    GameConfig config = new GameConfig.Builder().build();
    GameConfigurationDialog dialog = createOnFxThread(config);
    assertNotNull(dialog);
  }

  @Test
  void testConstructWithBlitzMode() throws Exception {
    GameConfig config = new GameConfig.Builder().blitzMode(true).blitzTimeMinutes(10).build();
    GameConfigurationDialog dialog = createOnFxThread(config);
    assertNotNull(dialog);
  }

  @Test
  void testConstructWithRiverMode() throws Exception {
    GameConfig config = new GameConfig.Builder().riverMode(true).build();
    GameConfigurationDialog dialog = createOnFxThread(config);
    assertNotNull(dialog);
  }

  @Test
  void testConstructWithCustomSeed() throws Exception {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameConfigurationDialog dialog = createOnFxThread(config);
    assertNotNull(dialog);
  }

  @Test
  void testConstructWithDebugVerbose() throws Exception {
    GameConfig config = new GameConfig.Builder().debug(true).verbose(true).build();
    GameConfigurationDialog dialog = createOnFxThread(config);
    assertNotNull(dialog);
  }

  @Test
  void testConstructWithContestMode() throws Exception {
    GameConfig config = new GameConfig.Builder().contestMode(true).build();
    GameConfigurationDialog dialog = createOnFxThread(config);
    assertNotNull(dialog);
  }
}
