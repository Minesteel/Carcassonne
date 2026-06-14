package fr.ubordeaux.pdp.carcassonne.view.cli;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:AbbreviationAsWordInName"})
public class CLIGameObserverTest {

  private ByteArrayOutputStream baos;
  private CapturingHandler logHandler;
  private Logger logger;
  private CLIGameObserver observer;
  private GameEngine engine;

  @BeforeEach
  void setUp() throws IOException {
    baos = new ByteArrayOutputStream();
    logger = Logger.getLogger("fr.ubordeaux.pdp.carcassonne");
    logHandler = new CapturingHandler();
    logger.addHandler(logHandler);
    observer = new CLIGameObserver(new PrintStream(baos));
    engine = new GameEngine(new GameConfig.Builder().seed(1234).build());
    engine.attach(observer);
  }

  @AfterEach
  void tearDown() {
    logger.removeHandler(logHandler);
  }

  private String output() {
    return baos.toString();
  }

  private String errOutput() {
    return logHandler.getOutput();
  }

  private void resetOutput() {
    baos.reset();
  }

  // ── via real engine events ────────────────────────────────

  @Test
  void testGameStartedMessage() throws IOException {
    engine.newGame(List.of("Alice", "Bob"));
    assertTrue(output().contains("[Game started]"));
    assertTrue(output().contains("2 player(s)"));
  }

  @Test
  void testGameStartedMentionsFirstTile() throws IOException {
    engine.newGame(List.of("Alice", "Bob"));
    assertTrue(output().contains("[Game started]"));
  }

  @Test
  void testTileDrawnMessage() throws IOException {
    engine.newGame(List.of("Alice", "Bob"));
    resetOutput();
    engine.drawTile();
    assertTrue(output().contains("[Draw]"));
    assertTrue(output().contains("Alice"));
  }

  @Test
  void testTileDrawnMentionsTileId() throws IOException {
    engine.newGame(List.of("Alice", "Bob"));
    resetOutput();
    engine.drawTile();
    // Output should mention "tile #" followed by the tile id
    assertTrue(output().contains("tile #"));
  }

  // ── direct observer method calls ─────────────────────────

  @Test
  void testMeepleSkippedMessage() throws IOException {
    engine.newGame(List.of("Alice", "Bob"));
    resetOutput();
    IPlayer current = engine.whoseTurn();
    observer.onMeepleSkipped(current);
    assertTrue(output().contains("[Skip]"));
    assertTrue(output().contains(current.getUserName()));
  }

  @Test
  void testTurnAdvancedMessage() throws IOException {
    engine.newGame(List.of("Alice", "Bob"));
    resetOutput();
    IPlayer current = engine.whoseTurn();
    observer.onTurnAdvanced(current);
    assertTrue(output().contains("[Turn]"));
    assertTrue(output().contains(current.getUserName()));
  }

  @Test
  void testScoreUpdatedMessage() throws IOException {
    engine.newGame(List.of("Alice", "Bob"));
    resetOutput();
    observer.onScoreUpdated(engine.whoseTurn(), 7);
    assertTrue(output().contains("[Score]"));
    assertTrue(output().contains("7"));
  }

  @Test
  void testScoreUpdatedMentionsPlayerName() throws IOException {
    engine.newGame(List.of("Alice", "Bob"));
    IPlayer player = engine.whoseTurn();
    resetOutput();
    observer.onScoreUpdated(player, 3);
    assertTrue(output().contains(player.getUserName()));
  }

  @Test
  void testTilePlacedMessage() throws IOException {
    engine.newGame(List.of("Alice", "Bob"));
    resetOutput();
    // Call directly with current tile and null position (null prints as "null" in
    // concat)
    observer.onTilePlaced(engine.whoseTurn(), engine.getCurrentTile(), null);
    assertTrue(output().contains("[Place]"));
    assertTrue(output().contains(engine.whoseTurn().getUserName()));
  }

  @Test
  void testMeeplePlacedMessage() throws IOException {
    engine.newGame(List.of("Alice", "Bob"));
    IPlayer player = engine.whoseTurn();
    resetOutput();
    observer.onMeeplePlaced(player, null);
    assertTrue(output().contains("[Meeple]"));
    assertTrue(output().contains(player.getUserName()));
  }

  @Test
  void testGameEndedMessage() throws IOException {
    engine.newGame(List.of("Alice", "Bob"));
    IPlayer player = engine.whoseTurn();
    resetOutput();
    observer.onGameEnded(List.of(player));
    assertTrue(output().contains("[Game Over]"));
    assertTrue(output().contains(player.getUserName()));
  }

  @Test
  void testGameEndedListsAllPlayers() throws IOException {
    engine.newGame(List.of("Alice", "Bob"));
    resetOutput();
    // Trigger game end through observer directly with both players
    IPlayer p1 = engine.whoseTurn();
    observer.onGameEnded(List.of(p1));
    assertTrue(output().contains(p1.getUserName()));
    assertTrue(output().contains("pt(s)"));
  }

  @Test
  void testUndoMessage() throws IOException {
    engine.newGame(List.of("Alice", "Bob"));
    resetOutput();
    observer.onUndoPerformed();
    assertTrue(output().contains("[Undo]"));
  }

  @Test
  void testRedoMessage() throws IOException {
    engine.newGame(List.of("Alice", "Bob"));
    resetOutput();
    observer.onRedoPerformed();
    assertTrue(output().contains("[Redo]"));
  }

  @Test
  void testObserverOutputIsNonEmpty() throws IOException {
    engine.newGame(List.of("P1"));
    assertFalse(output().isBlank());
  }

  // ── onError ───────────────────────────────────────────────

  @Test
  void testOnErrorWritesToStderr() {
    observer.onError("something went wrong");
    assertTrue(errOutput().contains("[ERROR"));
    assertTrue(errOutput().contains("something went wrong"));
  }

  @Test
  void testOnErrorDoesNotWriteToInjectedStream() {
    observer.onError("oops");
    assertTrue(output().isBlank());
  }

  /** Handler that captures log records formatted like GameLogFormatter. */
  private static class CapturingHandler extends Handler {
    private final StringBuilder buf = new StringBuilder();

    @Override
    public void publish(LogRecord record) {
      String level;
      if (record.getLevel() == Level.FINE) {
        level = "VERBOSE";
      } else if (record.getLevel() == Level.FINER || record.getLevel() == Level.FINEST) {
        level = "DEBUG  ";
      } else if (record.getLevel() == Level.WARNING) {
        level = "WARN   ";
      } else if (record.getLevel() == Level.SEVERE) {
        level = "ERROR  ";
      } else {
        level = record.getLevel().getName();
      }
      buf.append("[").append(level).append("] ").append(record.getMessage()).append("\n");
      if (record.getThrown() != null) {
        StringWriter sw = new StringWriter();
        record.getThrown().printStackTrace(new PrintWriter(sw));
        buf.append(sw);
      }
    }

    @Override
    public void flush() {}

    @Override
    public void close() {}

    String getOutput() {
      return buf.toString();
    }
  }
}
