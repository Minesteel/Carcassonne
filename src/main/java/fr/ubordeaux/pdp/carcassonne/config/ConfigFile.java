package fr.ubordeaux.pdp.carcassonne.config;

import fr.ubordeaux.pdp.carcassonne.util.GameLogger;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

/** Manages the configuration file (.carcassonnerc) in the user's home directory. */
public class ConfigFile {

  private static final String CONFIG_FILENAME = ".carcassonnerc";

  private Properties properties;
  private final File configFile;
  private boolean valid;

  /** Creates and loads the user configuration file. */
  public ConfigFile() {
    String home = System.getProperty("user.home");
    configFile = new File(home, CONFIG_FILENAME);
    valid = true;

    if (configFile.exists()) {
      loadConfig();
    } else {
      createDefaultConfig();
    }
  }

  /** Load configuration from the config file. */
  private void loadConfig() {
    try (FileInputStream fis = new FileInputStream(configFile)) {
      properties = new Properties();
      properties.load(fis);
    } catch (IOException e) {
      GameLogger.warn(
          "ConfigFile", "Configuration file is invalid or cannot be read: " + e.getMessage());
      valid = false;
      properties = new Properties();
    }
  }

  /** Create a default configuration file with initial settings. */
  private void createDefaultConfig() {
    properties = new Properties();
    properties.setProperty("verbose", "false");
    properties.setProperty("debug", "false");

    try (FileOutputStream fos = new FileOutputStream(configFile)) {
      properties.store(fos, "Carcassonne Configuration");
    } catch (IOException e) {
      GameLogger.warn(
          "ConfigFile", "Could not create default configuration file: " + e.getMessage());
    }
  }

  /**
   * Get a boolean value from the configuration.
   *
   * @param key The configuration key
   * @param defaultValue The default value if key is not found or config is invalid
   * @return The boolean value from config or default value
   */
  public boolean getBoolean(String key, boolean defaultValue) {
    if (!valid) {
      return defaultValue;
    }

    String value = properties.getProperty(key);
    if (value == null) {
      return defaultValue;
    }

    return Boolean.parseBoolean(value);
  }

  /**
   * Get an integer value from the configuration.
   *
   * @param key The configuration key
   * @param defaultValue The default value if key is not found or config is invalid
   * @return The integer value from config or default value
   */
  public int getInt(String key, int defaultValue) {
    if (!valid) {
      return defaultValue;
    }

    String value = properties.getProperty(key);
    if (value == null) {
      return defaultValue;
    }

    try {
      return Integer.parseInt(value);
    } catch (NumberFormatException e) {
      return defaultValue;
    }
  }

  /**
   * Get a string value from the configuration.
   *
   * @param key The configuration key
   * @param defaultValue The default value if key is not found or config is invalid
   * @return The string value from config or default value
   */
  public String getString(String key, String defaultValue) {
    if (!valid) {
      return defaultValue;
    }

    String value = properties.getProperty(key);
    return value != null ? value : defaultValue;
  }

  /**
   * Check if the configuration file is valid.
   *
   * @return true if the config file was loaded successfully, false otherwise
   */
  public boolean isValid() {
    return valid;
  }

  /**
   * Get the configuration file object.
   *
   * @return The config file
   */
  public File getConfigFile() {
    return configFile;
  }
}
