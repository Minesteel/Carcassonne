package fr.ubordeaux.pdp.carcassonne.ai;

import fr.ubordeaux.pdp.carcassonne.ai.heuristic.AggressiveHeuristic;
import fr.ubordeaux.pdp.carcassonne.ai.heuristic.DefensiveHeuristic;
import fr.ubordeaux.pdp.carcassonne.ai.heuristic.Heuristic;
import fr.ubordeaux.pdp.carcassonne.ai.heuristic.HeuristicEvaluator;
import fr.ubordeaux.pdp.carcassonne.ai.mcts.MLSelector;
import fr.ubordeaux.pdp.carcassonne.ai.mcts.SelectionStrategy;
import fr.ubordeaux.pdp.carcassonne.ai.mcts.UCTSelector;
import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.util.GameLogger;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Factory and manager for AI strategies.
 *
 * <p>Creates and stores AI strategy instances based on game configuration.
 */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public class AIManager {

  private static final int FALLBACK_MINIMAX_DEPTH = 2;
  private static final int FALLBACK_ITERATIVE_DEPTH = 5;

  private final Map<IPlayer, AIStrategy> strategies = new HashMap<>();

  /**
   * Initializes AI strategies based on game configuration.
   *
   * @param config The game configuration containing AI strategy assignments
   * @param players List of players (in order)
   */
  public void initialize(GameConfig config, List<IPlayer> players) {
    strategies.clear();
    long globalTimeBudgetMs = (long) config.getAiTimeSeconds() * 1000L;

    for (int i = 0; i < players.size(); i++) {
      if (config.isAiPlayer(i)) {
        String strategyName = config.getAiStrategy(i);
        AIStrategy strategy = createStrategy(strategyName, globalTimeBudgetMs, config);
        strategies.put(players.get(i), strategy);
      }
    }
  }

  /**
   * Creates an AI strategy by name.
   *
   * <p>Supports base strategy names and optional variants: "random" - Random strategy "minimax",
   * "MiniMax-N", "MiniMax-Defensive", "MiniMax-Time10" "iterative", "Iterative-N",
   * "Iterative-Time8" "mcts", "MCTS-Defensive", "MCTS-Time10"
   *
   * <p>Common variant tokens: N -> explicit depth TimeS -> time budget in seconds (e.g. time10)
   * Standard -> balanced heuristic (default) Aggressive -> pressure-focused heuristic Defensive ->
   * conservative heuristic
   *
   * @param strategyName The name of the strategy (case-insensitive)
   * @param globalTimeBudgetMs Default time budget in ms from --ai-time; overridden by an explicit
   *     "timeN" token in the strategy name
   * @param config Game configuration containing MCTS selection strategy preferences
   * @return The created strategy, or null if the name is unknown
   */
  @SuppressWarnings("checkstyle:AbbreviationAsWordInName")
  private AIStrategy createStrategy(
      String strategyName, long globalTimeBudgetMs, GameConfig config) {
    if (strategyName == null) {
      return null;
    }

    String lower = strategyName.toLowerCase(Locale.ROOT).trim();
    String[] parts = lower.split("-");
    String baseName = parts[0].trim();

    int parsedDepth = -1;
    boolean hasExplicitDepth = false;
    long timeBudgetMs = globalTimeBudgetMs;
    String heuristicProfile = "standard";
    String mctsSelection = null;

    for (int i = 1; i < parts.length; i++) {
      String token = parts[i].trim();
      if (token.isEmpty()) {
        continue;
      }
      if ("aggressive".equals(token)
          || "standard".equals(token)
          || "default".equals(token)
          || "defensive".equals(token)) {
        heuristicProfile = "default".equals(token) ? "standard" : token;
        continue;
      }
      if ("uct".equals(token) || "ml".equals(token)) {
        mctsSelection = token.toUpperCase(Locale.ROOT);
        continue;
      }
      if (token.startsWith("time")) {
        timeBudgetMs = parseTimeBudgetMs(token, strategyName);
        continue;
      }
      try {
        parsedDepth = Integer.parseInt(token);
        if (parsedDepth <= 0) {
          throw new IllegalArgumentException("Depth must be positive in strategy: " + strategyName);
        }
        hasExplicitDepth = true;
      } catch (NumberFormatException e) {
        throw new IllegalArgumentException("Unknown AI strategy variant: " + strategyName);
      }
    }

    HeuristicEvaluator evaluator;
    if ("aggressive".equals(heuristicProfile)) {
      evaluator = new AggressiveHeuristic();
    } else if ("defensive".equals(heuristicProfile)) {
      evaluator = new DefensiveHeuristic();
    } else if ("standard".equals(heuristicProfile)) {
      evaluator = new Heuristic();
    } else {
      throw new IllegalArgumentException("Unknown heuristic profile: " + heuristicProfile);
    }

    int autoDepth = estimateDepthFromTimeBudget(timeBudgetMs);
    int minimaxDepth = hasExplicitDepth ? parsedDepth : autoDepth;
    int iterativeDepth =
        hasExplicitDepth ? parsedDepth : Math.max(FALLBACK_ITERATIVE_DEPTH, autoDepth);

    return switch (baseName) {
      case "iterative" ->
          new IterativeMinMaxStrategy(timeBudgetMs, iterativeDepth, evaluator, heuristicProfile);
      case "mcts" -> {
        SelectionStrategy selector = createMctsSelector(config, mctsSelection);
        yield new MCTSStrategy(timeBudgetMs, evaluator, heuristicProfile, selector);
      }
      case "random" -> {
        if (parts.length > 1) {
          throw new IllegalArgumentException("Unknown AI strategy variant: " + strategyName);
        }
        yield new RandomStrategy();
      }
      case "minimax" ->
          new MiniMaxStrategy(minimaxDepth, timeBudgetMs, evaluator, heuristicProfile);
      default -> throw new IllegalArgumentException("Unknown AI strategy: " + strategyName);
    };
  }

  private static int estimateDepthFromTimeBudget(long timeBudgetMs) {
    if (timeBudgetMs <= 2000L) {
      return 1;
    }
    if (timeBudgetMs <= 5000L) {
      return FALLBACK_MINIMAX_DEPTH;
    }
    if (timeBudgetMs <= 10_000L) {
      return 3;
    }
    if (timeBudgetMs <= 20_000L) {
      return 4;
    }
    return 5;
  }

  private static long parseTimeBudgetMs(String token, String strategyName) {
    String suffix = token.substring("time".length()).trim();
    if (suffix.startsWith("=")) {
      suffix = suffix.substring(1).trim();
    }
    if (suffix.isEmpty()) {
      throw new IllegalArgumentException("Missing time value in strategy: " + strategyName);
    }
    try {
      long seconds = Long.parseLong(suffix);
      if (seconds <= 0L) {
        throw new IllegalArgumentException("Time must be positive in strategy: " + strategyName);
      }
      return seconds * 1000L;
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException("Invalid time token in strategy: " + strategyName);
    }
  }

  private static SelectionStrategy createMctsSelector(GameConfig config, String selectionOverride) {
    String selection = selectionOverride != null ? selectionOverride : config.getMctsSelection();
    if (selection == null) {
      selection = "UCT";
    }

    return switch (selection.toUpperCase(Locale.ROOT)) {
      case "ML" -> new MLSelector();
      case "UCT", "DEFAULT" -> new UCTSelector();
      default -> {
        // Default to UCT if unknown
        GameLogger.warn(
            "AIManager", "Unknown MCTS selection strategy: " + selection + ", using UCT");
        yield new UCTSelector();
      }
    };
  }

  /**
   * Gets the AI strategy for a player, if any.
   *
   * @param player The player
   * @return The strategy, or null if this is a human player
   */
  public AIStrategy getStrategy(IPlayer player) {
    return strategies.get(player);
  }

  /**
   * Checks whether a player is AI-controlled.
   *
   * @param player The player
   * @return true if this player has an AI strategy assigned
   */
  @SuppressWarnings("checkstyle:AbbreviationAsWordInName")
  public boolean isAI(IPlayer player) {
    return strategies.containsKey(player);
  }
}
