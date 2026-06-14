package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.config.I18n;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class SetCommandExtendedTest {

  private final SetCommand cmd = new SetCommand();
  private CommandContext ctx;
  private CapturingOutput out;

  @BeforeEach
  void setUp() {
    ctx = new CommandContext();
    ctx.setConfig(new GameConfig.Builder().build());
    out = new CapturingOutput();
    ctx.setOutput(out);
  }

  private void execute(String arg) throws CommandException {
    ctx.setParsedCommand(new ParsedCommand("set", List.of(), List.of(arg)));
    cmd.execute(ctx);
  }

  // ── language ──────────────────────────────────────────────

  @Test
  void testSetLanguageFr() throws CommandException {
    execute("language=fr");
    assertEquals(Locale.FRENCH, I18n.getLocale());
  }

  @Test
  void testSetLanguageEn() throws CommandException {
    execute("language=en");
    assertEquals(Locale.ENGLISH, I18n.getLocale());
  }

  @Test
  void testSetLanguageFrench() throws CommandException {
    execute("lang=french");
    assertEquals(Locale.FRENCH, I18n.getLocale());
  }

  @Test
  void testSetLanguageEnglish() throws CommandException {
    execute("lang=english");
    assertEquals(Locale.ENGLISH, I18n.getLocale());
  }

  @Test
  void testSetLanguageUnsupported() {
    assertThrows(CommandException.class, () -> execute("language=de"));
  }

  // ── ai-time ──────────────────────────────────────────────

  @Test
  void testSetAiTimeValid() throws CommandException {
    execute("ai-time=10");
    assertEquals(10, ctx.getConfig().getAiTimeSeconds());
  }

  @Test
  void testSetAiTimeAlias() throws CommandException {
    execute("ai_time=3");
    assertEquals(3, ctx.getConfig().getAiTimeSeconds());
  }

  @Test
  void testSetAiTimeZeroThrows() {
    assertThrows(CommandException.class, () -> execute("ai-time=0"));
  }

  @Test
  void testSetAiTimeNegativeThrows() {
    assertThrows(CommandException.class, () -> execute("ai-time=-1"));
  }

  @Test
  void testSetAiTimeInvalidThrows() {
    assertThrows(CommandException.class, () -> execute("ai-time=abc"));
  }

  // ── invalid boolean values ────────────────────────────────

  @Test
  void testInvalidBooleanForVerbose() {
    assertThrows(CommandException.class, () -> execute("verbose=maybe"));
  }

  @Test
  void testInvalidBooleanForDebug() {
    assertThrows(CommandException.class, () -> execute("debug=2"));
  }

  @Test
  void testInvalidBooleanForRiver() {
    assertThrows(CommandException.class, () -> execute("river=nope"));
  }

  // ── shuffle_algorithm alias ───────────────────────────────

  @Test
  void testSetShuffleAlgorithmAlias() throws CommandException {
    execute("shuffle_algorithm=naive");
    assertEquals("naive", ctx.getConfig().getShuffleAlgorithm());
  }

  // ── getHelp ───────────────────────────────────────────────

  @Test
  void testGetHelpContainsParams() {
    String help = cmd.getHelp();
    assertTrue(help.contains("verbose"));
    assertTrue(help.contains("debug"));
    assertTrue(help.contains("seed"));
    assertTrue(help.contains("shuffle"));
    assertTrue(help.contains("players"));
    assertTrue(help.contains("river"));
    assertTrue(help.contains("ai-time"));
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
