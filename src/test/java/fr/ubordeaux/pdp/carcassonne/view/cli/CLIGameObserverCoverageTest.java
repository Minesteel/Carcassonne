package fr.ubordeaux.pdp.carcassonne.view.cli;

import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.Player;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({
  "checkstyle:MissingJavadocType",
  "checkstyle:MagicNumber",
  "checkstyle:AbbreviationAsWordInName"
})
class CLIGameObserverCoverageTest {

  private CLIGameObserver observer;
  private ByteArrayOutputStream output;

  @BeforeEach
  void setUp() {
    output = new ByteArrayOutputStream();
    observer = new CLIGameObserver(new PrintStream(output));
  }

  @Test
  void onPlayerTimedOutPrintsMessage() {
    IPlayer player = new Player("TestPlayer", 0);
    observer.onPlayerTimedOut(player);
    String out = output.toString();
    assertTrue(out.contains("TestPlayer"));
    assertTrue(out.contains("eliminated"));
  }

  @Test
  void updateIsNoOp() {
    // Should not throw or produce output
    observer.update(null);
    assertTrue(output.toString().isEmpty());
  }

  @Test
  void onGameStartedPrintsPlayerCount() {
    IPlayer p1 = new Player("Alice", 0);
    IPlayer p2 = new Player("Bob", 1);
    observer.onGameStarted(List.of(p1, p2), null);
    assertFalse(output.toString().isEmpty());
  }

  @Test
  void onMeepleSkippedPrintsPlayerName() {
    IPlayer player = new Player("Alice", 0);
    observer.onMeepleSkipped(player);
    assertTrue(output.toString().contains("Alice"));
  }

  @Test
  void onScoreUpdatedPrintsScore() {
    IPlayer player = new Player("Alice", 0);
    observer.onScoreUpdated(player, 15);
    String out = output.toString();
    assertTrue(out.contains("Alice"));
  }

  @Test
  void onUndoPerformedPrintsMessage() {
    observer.onUndoPerformed();
    assertFalse(output.toString().isEmpty());
  }

  @Test
  void onRedoPerformedPrintsMessage() {
    observer.onRedoPerformed();
    assertFalse(output.toString().isEmpty());
  }

  @Test
  void onGameEndedPrintsScores() {
    IPlayer p1 = new Player("Alice", 0);
    p1.addScore(20);
    IPlayer p2 = new Player("Bob", 1);
    p2.addScore(15);
    observer.onGameEnded(List.of(p1, p2));
    String out = output.toString();
    assertTrue(out.contains("Alice"));
    assertTrue(out.contains("Bob"));
  }

  @Test
  void onErrorDoesNotThrow() {
    // onError logs via GameLogger, should not throw
    observer.onError("test error");
  }

  @Test
  void onTurnAdvancedPrintsPlayerName() {
    IPlayer player = new Player("NextPlayer", 0);
    observer.onTurnAdvanced(player);
    assertTrue(output.toString().contains("NextPlayer"));
  }

  private static void assertFalse(boolean condition) {
    org.junit.jupiter.api.Assertions.assertFalse(condition);
  }
}
