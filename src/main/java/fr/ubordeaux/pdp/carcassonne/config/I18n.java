package fr.ubordeaux.pdp.carcassonne.config;

import fr.ubordeaux.pdp.carcassonne.util.GameLogger;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import java.util.Set;

/**
 * Provides internationalization (i18n) support for localized UI strings.
 *
 * <p>Detects the user's locale from the {@code LC_ALL} and {@code LANG} environment variables (in
 * that priority order). If the detected language is supported, the matching resource bundle is
 * loaded. Otherwise a warning is emitted to stderr and the program falls back to English.
 *
 * <p>Supported languages: {@code en} (default), {@code fr}.
 *
 * <p>Usage: {@code I18n.t("key")} or {@code I18n.t("key.with.param", arg)}.
 *
 * <p>Call {@link #init()} once at application startup (before any UI output).
 */
public final class I18n {

  private static final String BASE_NAME = "i18n.messages";
  private static final Locale DEFAULT_LOCALE = Locale.ENGLISH;
  private static final Set<String> SUPPORTED_LANGUAGES = Set.of("en", "fr");

  private static ResourceBundle bundle;

  private I18n() {}

  /**
   * Initialises the i18n subsystem by detecting the locale from environment variables and loading
   * the corresponding resource bundle.
   *
   * <p>Must be called once before any call to {@link #t(String, Object...)}. Calling it again
   * reloads the bundle (useful for testing).
   */
  public static void init() {
    Locale locale = detectLocale();
    bundle = ResourceBundle.getBundle(BASE_NAME, locale);
  }

  /**
   * Programmatically changes the active locale and reloads the resource bundle. Useful for runtime
   * language switching (e.g. a Language menu in the GUI or the {@code set language=fr} shell
   * command).
   *
   * @param locale the new locale to activate
   */
  public static void setLocale(Locale locale) {
    bundle = ResourceBundle.getBundle(BASE_NAME, locale);
  }

  /**
   * Returns the locale currently used by the loaded resource bundle, or {@link #DEFAULT_LOCALE} if
   * the bundle has not been initialised yet.
   *
   * @return the active {@link Locale}
   */
  public static Locale getLocale() {
    if (bundle == null) {
      return DEFAULT_LOCALE;
    }
    return bundle.getLocale();
  }

  /**
   * Returns the locale detected from {@code LC_ALL} / {@code LANG}, falling back to English if the
   * language is unsupported or the variables are unset.
   *
   * @return the resolved {@link Locale}
   */
  private static Locale detectLocale() {
    String raw = System.getenv("LC_ALL");
    if (raw == null || raw.isBlank()) {
      raw = System.getenv("LANG");
    }

    if (raw == null || raw.isBlank()) {
      return DEFAULT_LOCALE;
    }

    // Extract the language code from strings like "fr_FR.UTF-8", "fr", "FR"
    String langCode = raw.split("[_.]")[0].toLowerCase(Locale.ROOT);

    if (SUPPORTED_LANGUAGES.contains(langCode)) {
      return Locale.forLanguageTag(langCode);
    }

    // Unsupported language: warn in English (bundle not yet loaded)
    GameLogger.warn(
        "I18n",
        "Language '"
            + langCode
            + "' (from "
            + raw
            + ") is not supported."
            + " Falling back to English.");
    return DEFAULT_LOCALE;
  }

  /**
   * Returns the localised string for {@code key}, optionally formatting it with {@code args} via
   * {@link MessageFormat}.
   *
   * <p>If {@code args} are provided the pattern is processed with {@code MessageFormat.format};
   * note that single quotes in such patterns must be escaped as {@code ''} in the properties file.
   * For parameter-less keys the raw string is returned as-is.
   *
   * <p>If the key is missing, {@code !key!} is returned so that gaps are immediately visible during
   * development.
   *
   * @param key the message key
   * @param args optional {@link MessageFormat} arguments
   * @return the localised (and optionally formatted) string
   */
  @SuppressWarnings("checkstyle:MethodName")
  public static String t(String key, Object... args) {
    if (bundle == null) {
      init();
    }
    try {
      String pattern = bundle.getString(key);
      if (args.length == 0) {
        return pattern;
      }
      return MessageFormat.format(pattern, args);
    } catch (MissingResourceException e) {
      return "!" + key + "!";
    }
  }
}
