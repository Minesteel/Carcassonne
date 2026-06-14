package fr.ubordeaux.pdp.carcassonne.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

@SuppressWarnings({ "checkstyle:MissingJavadocType", "checkstyle:MagicNumber" })
class ConfigFileCoverageTest {

  @Test
  void defaultConstructorCreatesValidConfig() {
    ConfigFile cf = new ConfigFile();
    assertNotNull(cf);
    assertNotNull(cf.getConfigFile());
  }

  @Test
  void isValidReturnsTrueNormally() {
    ConfigFile cf = new ConfigFile();
    assertTrue(cf.isValid());
  }

  @Test
  void getBooleanReturnsDefaultForMissingKey() {
    ConfigFile cf = new ConfigFile();
    assertTrue(cf.getBoolean("nonexistent_key_xyz", true));
    assertFalse(cf.getBoolean("nonexistent_key_xyz", false));
  }

  @Test
  void getBooleanReturnsValueForExistingKey() {
    ConfigFile cf = new ConfigFile();
    // "verbose" defaults to "false" in the config file
    boolean val = cf.getBoolean("verbose", true);
    // Should return the parsed value from the file, which is false
    assertFalse(val);
  }

  @Test
  void getIntReturnsDefaultForMissingKey() {
    ConfigFile cf = new ConfigFile();
    assertEquals(42, cf.getInt("nonexistent_key_xyz", 42));
  }

  @Test
  void getStringReturnsDefaultForMissingKey() {
    ConfigFile cf = new ConfigFile();
    assertEquals("default", cf.getString("nonexistent_key_xyz", "default"));
  }

  @Test
  void getStringReturnsValueForExistingKey() {
    ConfigFile cf = new ConfigFile();
    // "verbose" or "debug" exist as properties
    String val = cf.getString("verbose", "missing");
    assertNotNull(val);
    assertFalse(val.equals("missing"));
  }

  @Test
  void getConfigFileHasCorrectName() {
    ConfigFile cf = new ConfigFile();
    assertTrue(cf.getConfigFile().getName().equals(".carcassonnerc"));
  }
}
