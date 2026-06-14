package fr.ubordeaux.pdp.carcassonne;

import fr.ubordeaux.pdp.carcassonne.config.ConfigFile;
import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.config.I18n;
import fr.ubordeaux.pdp.carcassonne.net.NetworkConfig;
import fr.ubordeaux.pdp.carcassonne.net.server.NetworkServer;
import fr.ubordeaux.pdp.carcassonne.util.GameLogger;
import fr.ubordeaux.pdp.carcassonne.view.cli.TerminalView;
import fr.ubordeaux.pdp.carcassonne.view.gui.GameWindow;
import java.io.IOException;
import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;

/** Entry point for the Carcassonne application. Parses CLI options and launches the game. */
public class Main {

  private static final String VERSION = "1.0-SNAPSHOT";
  private static final String PROGRAM_NAME = "carcassonne";

  private static boolean verbose = false;
  private static boolean debug = false;
  private static int seed = -1;
  private static String shuffleAlgorithm = "fisher-yates";

  /**
   * Application entry point. Parses command-line arguments and launches the CLI or GUI.
   *
   * @param args command-line arguments
   */
  public static void main(String[] args) {
    // Initialise i18n before any user-facing output
    I18n.init();

    ConfigFile config = new ConfigFile();

    Options options = createOptions();
    CommandLineParser parser = new DefaultParser();
    HelpFormatter formatter = new HelpFormatter();

    try {
      CommandLine cmd = parser.parse(options, args);

      // Handle help option
      if (cmd.hasOption("h")) {
        printHelp(formatter, options, System.out);
        System.exit(0);
      }

      // Handle version option
      if (cmd.hasOption("V")) {
        printVersion();
        System.exit(0);
      }

      // Set verbosity and debug flags
      // Command-line options override config file
      if (cmd.hasOption("v")) {
        verbose = true;
      } else {
        verbose = config.getBoolean("verbose", false);
      }

      if (cmd.hasOption("d")) {
        debug = true;
      } else {
        debug = config.getBoolean("debug", false);
      }

      if (verbose) {
        System.out.println(I18n.t("main.verbose.enabled"));
      }

      if (debug) {
        System.out.println(I18n.t("main.debug.enabled"));
      }

      // Initialise the static logger as soon as the flags are known so that
      // every subsequent call to GameLogger.verbose/debug/warn/error respects them.
      GameLogger.setVerboseEnabled(verbose);
      GameLogger.setDebugEnabled(debug);

      // Handle seed option
      // Command-line option overrides config file
      if (cmd.hasOption("s")) {
        try {
          seed = Integer.parseInt(cmd.getOptionValue("s"));
          if (verbose) {
            System.out.println(I18n.t("main.seed.provided", seed));
          }
        } catch (NumberFormatException e) {
          System.err.println(I18n.t("main.seed.invalid"));
          seed = generateTimeSeed();
        }
      } else {
        // Check config file
        seed = config.getInt("seed", -1);
        if (seed == -1) {
          // Generate seed from system time + entropy
          seed = generateTimeSeed();
        }
        if (verbose) {
          System.out.println(I18n.t("main.seed.using", seed));
        }
      }

      // Handle GUI mode option
      final boolean guiMode = cmd.hasOption("g");

      // Handle blitz mode option
      boolean blitzMode = cmd.hasOption("b");
      int blitzTimeMinutes = 30;
      if (cmd.hasOption("t")) {
        if (!blitzMode) {
          System.err.println(I18n.t("main.time.without_blitz"));
        } else {
          try {
            blitzTimeMinutes = Integer.parseInt(cmd.getOptionValue("t"));
            if (blitzTimeMinutes <= 0) {
              System.err.println(I18n.t("main.time.nonpositive"));
              blitzTimeMinutes = 30;
            }
          } catch (NumberFormatException e) {
            System.err.println(I18n.t("main.time.invalid"));
          }
        }
      }

      // Handle contest mode option
      final boolean contestMode = cmd.hasOption("c");

      // Handle shuffle algorithm option
      shuffleAlgorithm = "fisher-yates"; // default
      if (cmd.hasOption("x")) {
        String shuffle = cmd.getOptionValue("x");
        if ("fisher-yates".equals(shuffle) || "naive".equals(shuffle)) {
          shuffleAlgorithm = shuffle;
          if (verbose) {
            System.out.println(I18n.t("main.shuffle.using", shuffleAlgorithm));
          }
        } else {
          System.err.println(I18n.t("main.shuffle.invalid", shuffle));
        }
      }

      // Handle number of players option
      int numberOfPlayers = 2; // default
      if (cmd.hasOption("p")) {
        try {
          numberOfPlayers = Integer.parseInt(cmd.getOptionValue("p"));
          if (numberOfPlayers < 2 || numberOfPlayers > 8) {
            System.err.println(I18n.t("main.players.invalid_range"));
            numberOfPlayers = 2;
          } else if (verbose) {
            System.out.println(I18n.t("main.players.using", numberOfPlayers));
          }
        } catch (NumberFormatException e) {
          System.err.println(I18n.t("main.players.invalid_format"));
        }
      }

      // Handle river mode option
      boolean riverMode = cmd.hasOption("r");
      if (riverMode && verbose) {
        System.out.println(I18n.t("main.river.enabled"));
      }

      // Handle AI time option
      int aiTimeSeconds = 5; // default
      if (cmd.hasOption("ai-time")) {
        try {
          aiTimeSeconds = Integer.parseInt(cmd.getOptionValue("ai-time"));
          if (aiTimeSeconds <= 0) {
            System.err.println(I18n.t("main.ai.time_nonpositive"));
            aiTimeSeconds = 5;
          } else if (verbose) {
            System.out.println(I18n.t("main.ai.time_using", aiTimeSeconds));
          }
        } catch (NumberFormatException e) {
          System.err.println(I18n.t("main.ai.time_invalid"));
        }
      }

      // Handle MCTS selection option
      String mctsSelection = "UCT"; // default
      if (cmd.hasOption("ai-mcts-selection")) {
        String selection = cmd.getOptionValue("ai-mcts-selection");
        if ("UCT".equalsIgnoreCase(selection) || "ML".equalsIgnoreCase(selection)) {
          mctsSelection = selection.toUpperCase();
          if (verbose) {
            System.out.println(I18n.t("main.ai.mcts_selection_using", mctsSelection));
          }
        } else {
          System.err.println(I18n.t("main.ai.mcts_selection_invalid", selection));
        }
      }

      // Get remaining arguments (potential save file path or contest file)
      String[] remainingArgs = cmd.getArgs();
      String saveFilePath = null;

      if (remainingArgs.length > 0) {
        saveFilePath = remainingArgs[0];
        if (contestMode) {
          if (verbose) {
            System.out.println(I18n.t("main.contest.reading", saveFilePath));
          }
        } else if (verbose) {
          System.out.println(I18n.t("main.save.loading", saveFilePath));
        }
      } else {
        if (contestMode) {
          System.err.println(I18n.t("main.contest.no_file"));
          System.exit(1);
        }
        if (verbose) {
          System.out.println(I18n.t("main.new_game.default"));
        }
      }

      // Build game configuration
      GameConfig gameConfig =
          new GameConfig.Builder()
              .saveFilePath(saveFilePath)
              .seed(seed)
              .verbose(verbose)
              .debug(debug)
              .guiMode(guiMode)
              .blitzMode(blitzMode)
              .blitzTimeMinutes(blitzTimeMinutes)
              .contestMode(contestMode)
              .shuffleAlgorithm(shuffleAlgorithm)
              .numberOfPlayers(numberOfPlayers)
              .riverMode(riverMode)
              .aiTimeSeconds(aiTimeSeconds)
              .mctsSelection(mctsSelection)
              .build();

      // Handle network mode option
      boolean networkMode = cmd.hasOption("n");
      if (networkMode) {
        try {
          NetworkServer networkServer = new NetworkServer();
          networkServer.start();
          gameConfig.setNetworkServer(networkServer);
          System.out.println(
              I18n.t(
                  "main.network.started",
                  NetworkConfig.UDP_BROADCAST_PORT,
                  NetworkConfig.TCP_SERVER_PORT));
        } catch (IOException e) {
          System.err.println(I18n.t("main.network.failed", e.getMessage()));
          GameLogger.error("Main", "Failed to start network server: " + e.getMessage(), e);
        }
      }
      // Launch the application
      if (guiMode) {
        if (verbose) {
          System.out.println(I18n.t("main.gui.starting"));
        }
        GameWindow window = new GameWindow();
        window.start(gameConfig);
      } else {
        TerminalView view = new TerminalView();
        view.start(gameConfig);
      }

    } catch (ParseException e) {
      System.err.println(I18n.t("main.error.parse", e.getMessage()));
      System.err.println();
      printHelp(formatter, options, System.out);
      System.exit(1);
    } catch (Exception e) {
      System.err.println(I18n.t("main.error.fatal", e.getMessage()));
      GameLogger.error("Main", "Fatal error at startup", e);
      System.exit(1);
    }
  }

  private static Options createOptions() {
    Options options = new Options();

    options.addOption(
        Option.builder("h").longOpt("help").desc("Display this help message").build());

    options.addOption(
        Option.builder("V").longOpt("version").desc("Display program version").build());

    options.addOption(
        Option.builder("v").longOpt("verbose").desc("Increase program verbosity").build());

    options.addOption(Option.builder("d").longOpt("debug").desc("Display debug messages").build());

    options.addOption(
        Option.builder("s")
            .longOpt("seed")
            .hasArg()
            .argName("SEED")
            .desc("Set random seed (integer)")
            .build());

    options.addOption(
        Option.builder("g").longOpt("gui").desc("Launch graphical user interface").build());

    options.addOption(
        Option.builder("b").longOpt("blitz").desc("Launch game in blitz mode").build());

    options.addOption(
        Option.builder("t")
            .longOpt("time")
            .hasArg()
            .argName("TIME")
            .desc("Set time limit in minutes for blitz mode (default: 30)")
            .build());

    options.addOption(
        Option.builder("c").longOpt("contest").desc("Launch in contest mode").build());

    options.addOption(
        Option.builder("x")
            .longOpt("shuffle")
            .hasArg()
            .argName("SHUFFLE")
            .desc("Shuffle algorithm: 'fisher-yates' or 'naive' (default: fisher-yates)")
            .build());

    options.addOption(
        Option.builder("p")
            .longOpt("players")
            .hasArg()
            .argName("NUMBER")
            .desc("Number of players (2-8, default: 2)")
            .build());

    options.addOption(Option.builder("r").longOpt("river").desc("Play with river tiles").build());

    options.addOption(
        Option.builder("n")
            .longOpt("network")
            .desc("Enable network mode (start UDP/TCP server)")
            .build());

    options.addOption(
        Option.builder()
            .longOpt("ai-time")
            .hasArg()
            .argName("TIME")
            .desc("Set AI thinking time in seconds (default: 5)")
            .build());

    options.addOption(
        Option.builder()
            .longOpt("ai-mcts-selection")
            .hasArg()
            .argName("SELECTION")
            .desc("MCTS selection strategy: 'UCT' (default) or 'ML'")
            .build());

    return options;
  }

  private static void printHelp(HelpFormatter formatter, Options options, java.io.PrintStream out) {
    out.println(I18n.t("main.help.usage", PROGRAM_NAME));
    out.println();
    out.println(I18n.t("main.help.description"));
    out.println();
    out.println(I18n.t("main.help.save_file_info"));
    out.println(I18n.t("main.help.load_info"));
    out.println();

    java.io.PrintWriter pw = new java.io.PrintWriter(out);
    formatter.printOptions(pw, 80, options, 2, 4);
    pw.flush();

    out.println();
  }

  private static void printVersion() {
    System.out.println(I18n.t("main.version", PROGRAM_NAME, VERSION));
    System.out.println(I18n.t("main.copyright"));
  }

  public static boolean isVerbose() {
    return verbose;
  }

  public static boolean isDebug() {
    return debug;
  }

  public static int getSeed() {
    return seed;
  }

  public static String getShuffleAlgorithm() {
    return shuffleAlgorithm;
  }

  /**
   * Generates a seed based on system time with additional entropy.
   *
   * @return An 8-digit seed value
   */
  private static int generateTimeSeed() {
    long now = System.currentTimeMillis();
    // Add some entropy from system nano time
    long nano = System.nanoTime();
    long combined = now ^ (nano >>> 32);
    // Keep last 8 digits
    return Math.abs((int) combined) % 100000000;
  }
}
