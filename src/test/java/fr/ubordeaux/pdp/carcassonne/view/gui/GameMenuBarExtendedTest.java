package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import javafx.application.Platform;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.layout.HBox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class GameMenuBarExtendedTest {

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

  private static GameMenuBar make() {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameWindow window = new GameWindow();
    TurnController tc = new TurnController(config, window);
    return new GameMenuBar(window, tc, new KeyboardShortcutManager(), null);
  }

  private static List<Menu> allMenus(HBox bar) {
    return bar.getChildren().stream()
        .filter(n -> n instanceof MenuBar)
        .flatMap(n -> ((MenuBar) n).getMenus().stream())
        .collect(Collectors.toList());
  }

  @Test
  void testBuildReturnsMenuBarWithMenus() {
    GameMenuBar gmb = make();
    HBox bar = gmb.build();
    assertNotNull(bar);
    assertTrue(allMenus(bar).size() >= 2);
  }

  @Test
  void testMenuBarContainsFileMenu() {
    GameMenuBar gmb = make();
    HBox bar = gmb.build();
    assertNotNull(allMenus(bar).get(0).getText());
  }

  @Test
  void testMenuItemCount() {
    GameMenuBar gmb = make();
    HBox bar = gmb.build();
    for (Menu menu : allMenus(bar)) {
      assertTrue(!menu.getItems().isEmpty());
    }
  }
}
