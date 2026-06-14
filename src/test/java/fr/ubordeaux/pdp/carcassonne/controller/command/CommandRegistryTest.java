package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings("checkstyle:MissingJavadocType")
public class CommandRegistryTest {

  private CommandRegistry registry;

  @BeforeEach
  void setUp() {
    registry = new CommandRegistry();
  }

  @Test
  void testRegisterAndRetrieveByName() {
    SetCommand cmd = new SetCommand();
    registry.register(cmd);
    assertSame(cmd, registry.getCommand("set"));
  }

  @Test
  void testGetCommandIsCaseInsensitive() {
    registry.register(new SetCommand());
    assertNotNull(registry.getCommand("SET"));
    assertNotNull(registry.getCommand("Set"));
    assertNotNull(registry.getCommand("sEt"));
  }

  @Test
  void testGetCommandReturnsNullForUnknown() {
    assertNull(registry.getCommand("nonexistent"));
  }

  @Test
  void testHasCommandTrueWhenRegistered() {
    registry.register(new ShuffleCommand());
    assertTrue(registry.hasCommand("shuffle"));
  }

  @Test
  void testHasCommandFalseWhenNotRegistered() {
    assertFalse(registry.hasCommand("shuffle"));
  }

  @Test
  void testHasCommandIsCaseInsensitive() {
    registry.register(new ShuffleCommand());
    assertTrue(registry.hasCommand("SHUFFLE"));
    assertTrue(registry.hasCommand("Shuffle"));
  }

  @Test
  void testGetAllCommandsReturnsAll() {
    registry.register(new SetCommand());
    registry.register(new ShuffleCommand());
    registry.register(new HelpCommand(registry));
    assertEquals(3, registry.getAllCommands().size());
  }

  @Test
  void testGetAllCommandsEmptyByDefault() {
    assertTrue(registry.getAllCommands().isEmpty());
  }

  @Test
  void testRegisterOverwritesPreviousCommand() {
    SetCommand first = new SetCommand();
    SetCommand second = new SetCommand();
    registry.register(first);
    registry.register(second);
    assertSame(second, registry.getCommand("set"));
  }

  @Test
  void testMultipleCommandsCoexist() {
    registry.register(new SetCommand());
    registry.register(new ShuffleCommand());
    assertNotNull(registry.getCommand("set"));
    assertNotNull(registry.getCommand("shuffle"));
  }
}
