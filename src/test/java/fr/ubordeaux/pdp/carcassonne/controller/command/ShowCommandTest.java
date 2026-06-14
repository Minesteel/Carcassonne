package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class ShowCommandTest {

  private final ShowCommand cmd = new ShowCommand();
  private CommandContext ctx;
  private CapturingOutput out;

  @BeforeEach
  void setUp() {
    ctx = new CommandContext();
    ctx.setConfig(new GameConfig.Builder().seed(42).numberOfPlayers(2).build());
    out = new CapturingOutput();
    ctx.setOutput(out);
  }

  private void execute(String... args) throws CommandException {
    ctx.setParsedCommand(new ParsedCommand("show", List.of(), List.of(args)));
    cmd.execute(ctx);
  }

  private GameEngine buildEngine() throws IOException {
    GameEngine engine = new GameEngine(ctx.getConfig());
    engine.newGame(Arrays.asList("Alice", "Bob"));
    return engine;
  }

  // ── state validation ──────────────────────────────────────

  @Test
  void testIsValidInAllStates() {
    assertTrue(cmd.isValidInState(GameState.INIT));
    assertTrue(cmd.isValidInState(GameState.IN_GAME));
    assertTrue(cmd.isValidInState(GameState.GAME_OVER));
  }

  @Test
  void testGetName() {
    assertEquals("show", cmd.getName());
  }

  @Test
  void testGetHelp() {
    assertNotNull(cmd.getHelp());
    assertTrue(cmd.getHelp().contains("show"));
  }

  // ── error cases ───────────────────────────────────────────

  @Test
  void testNoSubcommandThrows() {
    assertThrows(CommandException.class, () -> execute());
  }

  @Test
  void testUnknownSubcommandThrows() {
    assertThrows(CommandException.class, () -> execute("unknown"));
  }

  // ── show hand ─────────────────────────────────────────────

  @Test
  void testShowHandNotInGameThrows() {
    ctx.setCurrentState(GameState.INIT);
    assertThrows(CommandException.class, () -> execute("hand"));
  }

  @Test
  void testShowHandNoTile() throws CommandException {
    ctx.setCurrentState(GameState.IN_GAME);
    execute("hand");
    assertTrue(out.get().contains("No tile in hand"));
  }

  @Test
  void testShowHandWithTile() throws IOException, CommandException {
    GameEngine engine = buildEngine();
    ctx.setEngine(engine);
    ctx.setCurrentState(GameState.IN_GAME);
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    ctx.setCurrentTile(tile);
    ctx.setCurrentPlayer(engine.whoseTurn());
    execute("hand");
    assertTrue(out.get().contains("Current Hand"));
    assertTrue(out.get().contains("Meeples available"));
  }

  @Test
  void testShowHandWithTileButNoPlayer() throws IOException, CommandException {
    GameEngine engine = buildEngine();
    ctx.setEngine(engine);
    ctx.setCurrentState(GameState.IN_GAME);
    engine.drawTile();
    ctx.setCurrentTile(engine.getCurrentTile());
    ctx.setCurrentPlayer(null);
    execute("hand");
    assertTrue(out.get().contains("Player information not available"));
  }

  // ── show score ────────────────────────────────────────────

  @Test
  void testShowScoreNoEngine() throws CommandException {
    execute("score");
    assertTrue(out.get().contains("No game in progress"));
  }

  @Test
  void testShowScoreWithEngine() throws IOException, CommandException {
    ctx.setEngine(buildEngine());
    execute("score");
    assertTrue(out.get().contains("Player Scores"));
    assertTrue(out.get().contains("Alice"));
    assertTrue(out.get().contains("Bob"));
  }

  // ── show history ──────────────────────────────────────────

  @Test
  void testShowHistoryEmpty() throws CommandException {
    execute("history");
    assertTrue(out.get().contains("No moves yet"));
  }

  @Test
  void testShowHistoryNonEmpty() throws CommandException {
    ctx.addToHistory("Alice placed tile #1");
    ctx.addToHistory("Bob placed tile #2");
    execute("history");
    assertTrue(out.get().contains("Move History"));
    assertTrue(out.get().contains("1."));
    assertTrue(out.get().contains("2."));
  }

  // ── show configuration ────────────────────────────────────

  @Test
  void testShowConfiguration() throws CommandException {
    execute("configuration");
    assertTrue(out.get().contains("Current Configuration"));
    assertTrue(out.get().contains("Verbose"));
    assertTrue(out.get().contains("Seed"));
    assertTrue(out.get().contains("Shuffle Algorithm"));
  }

  @Test
  void testShowConfigAlias() throws CommandException {
    execute("config");
    assertTrue(out.get().contains("Current Configuration"));
  }

  @Test
  void testShowConfigurationBlitzMode() throws CommandException {
    ctx.setConfig(new GameConfig.Builder().blitzMode(true).blitzTimeMinutes(15).build());
    execute("configuration");
    assertTrue(out.get().contains("Blitz Time"));
    assertTrue(out.get().contains("15"));
  }

  @Test
  void testShowConfigurationSaveFile() throws CommandException {
    ctx.setConfig(new GameConfig.Builder().saveFilePath("/tmp/save.txt").build());
    execute("configuration");
    assertTrue(out.get().contains("Save File"));
    assertTrue(out.get().contains("/tmp/save.txt"));
  }

  private static class CapturingOutput implements CommandOutput {
    private final StringBuilder buf = new StringBuilder();

    @Override
    public void println(String msg) {
      buf.append(msg).append('\n');
    }

    @Override
    public void print(String msg) {
      buf.append(msg);
    }

    @Override
    public void printf(String fmt, Object... args) {
      buf.append(String.format(fmt, args));
    }

    public String get() {
      return buf.toString();
    }
  }
}
