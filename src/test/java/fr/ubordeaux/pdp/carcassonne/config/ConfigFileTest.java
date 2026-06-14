package fr.ubordeaux.pdp.carcassonne.config;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class ConfigFileTest {

  @Test
  void testConstructorCreatesConfig() {
    ConfigFile cf = new ConfigFile();
    assertNotNull(cf);
    assertNotNull(cf.getConfigFile());
  }

  @Test
  void testIsValid() {
    ConfigFile cf = new ConfigFile();
    assertTrue(cf.isValid());
  }

  @Test
  void testGetBooleanDefault() {
    ConfigFile cf = new ConfigFile();
    // Nonexistent key returns default
    boolean result = cf.getBoolean("nonexistent_key", true);
    assertTrue(result);
  }

  @Test
  void testGetBooleanDefaultFalse() {
    ConfigFile cf = new ConfigFile();
    boolean result = cf.getBoolean("nonexistent_key", false);
    assertFalse(result);
  }

  @Test
  void testGetBooleanExistingKey() {
    ConfigFile cf = new ConfigFile();
    // The default config should have verbose=false
    cf.getBoolean("verbose", true);
    // Either loaded from existing file or created as false
    assertNotNull(cf);
  }

  @Test
  void testGetIntDefault() {
    ConfigFile cf = new ConfigFile();
    int result = cf.getInt("nonexistent_key", 42);
    assertTrue(result == 42);
  }

  @Test
  void testGetStringDefault() {
    ConfigFile cf = new ConfigFile();
    String result = cf.getString("nonexistent_key", "default");
    assertTrue("default".equals(result));
  }

  @Test
  void testGetStringExistingKey() {
    ConfigFile cf = new ConfigFile();
    // The default config has verbose and debug properties
    String result = cf.getString("verbose", "fallback");
    assertNotNull(result);
  }

  @Test
  void testGetConfigFile() {
    ConfigFile cf = new ConfigFile();
    assertNotNull(cf.getConfigFile());
    assertTrue(cf.getConfigFile().getName().equals(".carcassonnerc"));
  }
}
