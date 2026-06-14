package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class GameMenuBarTest {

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

  private TurnController makeTurnController() {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameWindow window = new GameWindow();
    return new TurnController(config, window);
  }

  @Test
  void testConstructionWithNullStage() {
    GameMenuBar bar =
        new GameMenuBar(
            new GameWindow(), makeTurnController(), new KeyboardShortcutManager(), null);
    assertNotNull(bar);
  }

  @Test
  void testBuildReturnsMenuBar() {
    GameMenuBar bar =
        new GameMenuBar(
            new GameWindow(), makeTurnController(), new KeyboardShortcutManager(), null);
    assertNotNull(bar.build());
  }

  @Test
  void testBuildMenuBarHasMenus() {
    GameMenuBar bar =
        new GameMenuBar(
            new GameWindow(), makeTurnController(), new KeyboardShortcutManager(), null);
    javafx.scene.layout.HBox menuBar = bar.build();
    long totalMenus =
        menuBar.getChildren().stream()
            .filter(n -> n instanceof javafx.scene.control.MenuBar)
            .mapToLong(n -> ((javafx.scene.control.MenuBar) n).getMenus().size())
            .sum();
    assertNotNull(menuBar);
    assertTrue(totalMenus >= 2);
  }

  private static void assertTrue(boolean condition) {
    org.junit.jupiter.api.Assertions.assertTrue(condition);
  }
}
