package fr.ubordeaux.pdp.carcassonne.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandContext;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandException;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandOutput;
import fr.ubordeaux.pdp.carcassonne.controller.command.ParsedCommand;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class InputControllerTest {

  private InputController controller;
  private CommandContext ctx;
  private CapturingOutput out;

  @BeforeEach
  void setUp() {
    controller = new InputController();
    ctx = new CommandContext();
    ctx.setConfig(new GameConfig.Builder().seed(42).build());
    out = new CapturingOutput();
    ctx.setOutput(out);
  }

  // ── construction ──────────────────────────────────────────

  @Test
  void testDefaultConstructor() {
    InputController ic = new InputController();
    assertNotNull(ic.getRegistry());
  }

  @Test
  void testConstructorWithNull() {
    InputController ic = new InputController(null);
    assertNotNull(ic.getRegistry());
  }

  @Test
  void testRegistryHasCommands() {
    assertNotNull(controller.getRegistry().getCommand("help"));
    assertNotNull(controller.getRegistry().getCommand("set"));
    assertNotNull(controller.getRegistry().getCommand("new"));
    assertNotNull(controller.getRegistry().getCommand("draw"));
    assertNotNull(controller.getRegistry().getCommand("place"));
    assertNotNull(controller.getRegistry().getCommand("meeple"));
    assertNotNull(controller.getRegistry().getCommand("board"));
    assertNotNull(controller.getRegistry().getCommand("show"));
    assertNotNull(controller.getRegistry().getCommand("undo"));
    assertNotNull(controller.getRegistry().getCommand("redo"));
    assertNotNull(controller.getRegistry().getCommand("rotate"));
    assertNotNull(controller.getRegistry().getCommand("redraw"));
    assertNotNull(controller.getRegistry().getCommand("save"));
    assertNotNull(controller.getRegistry().getCommand("load"));
    assertNotNull(controller.getRegistry().getCommand("quit"));
    assertNotNull(controller.getRegistry().getCommand("shuffle"));
    assertNotNull(controller.getRegistry().getCommand("hint"));
  }

  // ── parseInput ────────────────────────────────────────────

  @Test
  void testParseInputNull() {
    assertThrows(CommandException.class, () -> controller.parseInput(null));
  }

  @Test
  void testParseInputEmpty() {
    assertThrows(CommandException.class, () -> controller.parseInput(""));
  }

  @Test
  void testParseInputWhitespace() {
    assertThrows(CommandException.class, () -> controller.parseInput("   "));
  }

  @Test
  void testParseInputSimpleCommand() throws CommandException {
    ParsedCommand pc = controller.parseInput("help");
    assertEquals("help", pc.getCommandName());
    assertEquals(0, pc.getArgumentCount());
    assertTrue(pc.getOptions().isEmpty());
  }

  @Test
  void testParseInputCommandLowercase() throws CommandException {
    ParsedCommand pc = controller.parseInput("HELP");
    assertEquals("help", pc.getCommandName());
  }

  @Test
  void testParseInputWithArguments() throws CommandException {
    ParsedCommand pc = controller.parseInput("set verbose=true");
    assertEquals("set", pc.getCommandName());
    assertEquals(1, pc.getArgumentCount());
    assertEquals("verbose=true", pc.getArguments().get(0));
  }

  @Test
  void testParseInputWithOptions() throws CommandException {
    ParsedCommand pc = controller.parseInput("test -v -d arg1");
    assertEquals("test", pc.getCommandName());
    assertEquals(2, pc.getOptions().size());
    assertTrue(pc.hasOption("-v"));
    assertTrue(pc.hasOption("-d"));
    assertEquals(1, pc.getArgumentCount());
    assertEquals("arg1", pc.getArguments().get(0));
  }

  @Test
  void testParseInputMultipleArguments() throws CommandException {
    ParsedCommand pc = controller.parseInput("place 0 2");
    assertEquals("place", pc.getCommandName());
    assertEquals(2, pc.getArgumentCount());
    assertEquals("0", pc.getArguments().get(0));
    assertEquals("2", pc.getArguments().get(1));
  }

  // ── executeCommand ────────────────────────────────────────

  @Test
  void testExecuteUnknownCommand() {
    ParsedCommand pc = new ParsedCommand("nonexistent", List.of(), List.of());
    assertThrows(CommandException.class, () -> controller.executeCommand(pc, ctx));
  }

  @Test
  void testExecuteCommandInvalidState() {
    // draw requires IN_GAME, but ctx is INIT
    ParsedCommand pc = new ParsedCommand("draw", List.of(), List.of());
    CommandException ex =
        assertThrows(CommandException.class, () -> controller.executeCommand(pc, ctx));
    assertTrue(ex.getMessage().contains("not available in current state"));
  }

  @Test
  void testExecuteCommandInvalidPhase() {
    ctx.setCurrentState(GameState.IN_GAME);
    ctx.setTurnPhase(TurnPhase.AWAIT_DRAW);
    // place requires AWAIT_PLACE, not AWAIT_DRAW
    ParsedCommand pc = new ParsedCommand("place", List.of(), List.of());
    CommandException ex =
        assertThrows(CommandException.class, () -> controller.executeCommand(pc, ctx));
    assertTrue(ex.getMessage().contains("Not allowed now"));
  }

  @Test
  void testPhaseHintAwaitDraw() {
    ctx.setCurrentState(GameState.IN_GAME);
    ctx.setTurnPhase(TurnPhase.AWAIT_DRAW);
    ParsedCommand pc = new ParsedCommand("place", List.of(), List.of());
    CommandException ex =
        assertThrows(CommandException.class, () -> controller.executeCommand(pc, ctx));
    assertTrue(ex.getMessage().contains("draw"));
  }

  @Test
  void testPhaseHintAwaitPlace() {
    ctx.setCurrentState(GameState.IN_GAME);
    ctx.setTurnPhase(TurnPhase.AWAIT_PLACE);
    ParsedCommand pc = new ParsedCommand("draw", List.of(), List.of());
    CommandException ex =
        assertThrows(CommandException.class, () -> controller.executeCommand(pc, ctx));
    assertTrue(ex.getMessage().contains("place"));
  }

  @Test
  void testPhaseHintAwaitMeeple() {
    ctx.setCurrentState(GameState.IN_GAME);
    ctx.setTurnPhase(TurnPhase.AWAIT_MEEPLE);
    ParsedCommand pc = new ParsedCommand("draw", List.of(), List.of());
    CommandException ex =
        assertThrows(CommandException.class, () -> controller.executeCommand(pc, ctx));
    assertTrue(ex.getMessage().contains("meeple"));
  }

  @Test
  void testExecuteValidCommand() throws CommandException {
    // 'set' is valid in INIT state
    ParsedCommand pc = new ParsedCommand("set", List.of(), List.of("verbose=true"));
    controller.executeCommand(pc, ctx);
    assertTrue(ctx.getConfig().isVerbose());
  }

  @Test
  void testExecuteShowCommandInAnyState() throws CommandException {
    ParsedCommand pc = new ParsedCommand("show", List.of(), List.of("configuration"));
    controller.executeCommand(pc, ctx);
    assertTrue(out.get().contains("Current Configuration"));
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
