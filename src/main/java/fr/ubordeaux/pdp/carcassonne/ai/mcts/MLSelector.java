package fr.ubordeaux.pdp.carcassonne.ai.mcts;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * ML selector for MCTS.
 *
 * <p>This selector uses a lightweight pre-trained logistic model loaded from resources.
 *
 * <p>If the model cannot be loaded, this strategy falls back to classic UCT behavior.
 */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public class MLSelector implements SelectionStrategy {

  private static final String DEFAULT_MODEL_RESOURCE = "/ai/ml_selector_model.json";
  private static final double UCT_EXPLORATION_CONSTANT = Math.sqrt(2.0);
  private static final double DEFAULT_GLOBAL_PRIOR = 0.5;

  private final Random random;
  private final LogisticModel model;

  /** Creates MLSelector with default Random. */
  public MLSelector() {
    this(new Random(), DEFAULT_MODEL_RESOURCE);
  }

  public MLSelector(Random random) {
    this(random, DEFAULT_MODEL_RESOURCE);
  }

  MLSelector(Random random, String modelResourcePath) {
    this.random = random != null ? random : new Random();
    this.model = loadModel(modelResourcePath);
  }

  @Override
  public <T> T selectAction(List<T> actions, Map<T, ActionStatistics> stats) {
    if (actions == null || actions.isEmpty()) {
      return null;
    }

    List<T> unvisited = new ArrayList<>();
    int totalVisits = 0;

    for (T action : actions) {
      ActionStatistics actionStats = stats.get(action);
      if (actionStats == null || actionStats.visits() == 0) {
        unvisited.add(action);
      } else {
        totalVisits += actionStats.visits();
      }
    }

    if (!unvisited.isEmpty()) {
      return unvisited.get(random.nextInt(unvisited.size()));
    }

    T bestAction = actions.getFirst();
    double bestScore = Double.NEGATIVE_INFINITY;
    int normalizedTotal = Math.max(1, totalVisits);
    boolean fallbackToUct = model == null;

    for (T action : actions) {
      ActionStatistics actionStats = stats.get(action);
      int visits = actionStats.visits();
      double meanReward = actionStats.meanReward();
      String actionKey = String.valueOf(action);

      double exploration = Math.sqrt(Math.log(normalizedTotal + 1.0) / Math.max(1, visits));
      double score;
      if (fallbackToUct) {
        score = meanReward + (UCT_EXPLORATION_CONSTANT * exploration);
      } else {
        double prior = model.lookupPrior(actionKey);
        double linear =
            model.bias
                + (model.meanRewardWeight * meanReward)
                + (model.explorationWeight * exploration)
                + (model.priorWeight * prior);
        double mlProbability = sigmoid(linear);
        double uctBaseline = meanReward + (model.uctExplorationWeight * exploration);
        score = (model.uctBlend * uctBaseline) + (model.mlBlend * mlProbability);
      }

      if (score > bestScore) {
        bestScore = score;
        bestAction = action;
      }
    }

    return bestAction;
  }

  @Override
  public String getName() {
    return "ML";
  }

  private static LogisticModel loadModel(String resourcePath) {
    if (resourcePath == null || resourcePath.isBlank()) {
      return null;
    }

    try (InputStream stream = MLSelector.class.getResourceAsStream(resourcePath)) {
      if (stream == null) {
        return null;
      }
      try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
        ModelFile modelFile = new Gson().fromJson(reader, ModelFile.class);
        return LogisticModel.from(modelFile);
      }
    } catch (JsonSyntaxException | IllegalStateException e) {
      return null;
    } catch (Exception e) {
      return null;
    }
  }

  private static double sigmoid(double value) {
    if (value >= 40.0) {
      return 1.0;
    }
    if (value <= -40.0) {
      return 0.0;
    }
    return 1.0 / (1.0 + Math.exp(-value));
  }

  private static double clamp01(double value) {
    return clamp(value, 0.0, 1.0);
  }

  private static double clamp(double value, double min, double max) {
    return Math.max(min, Math.min(max, value));
  }

  private static final class ModelFile {
    private double bias;
    private double meanRewardWeight;
    private double explorationWeight;
    private double priorWeight;
    private double uctExplorationWeight;
    private double mlBlend;
    private double uctBlend;
    private int minPriorCount;
    private double globalPrior;
    private Map<String, PriorData> actionPriors;
  }

  private static final class PriorData {
    private int count;
    private double meanReward;
  }

  private static final class LogisticModel {
    private final double bias;
    private final double meanRewardWeight;
    private final double explorationWeight;
    private final double priorWeight;
    private final double uctExplorationWeight;
    private final double mlBlend;
    private final double uctBlend;
    private final int minPriorCount;
    private final double globalPrior;
    private final Map<String, PriorData> actionPriors;

    private LogisticModel(
        double bias,
        double meanRewardWeight,
        double explorationWeight,
        double priorWeight,
        double uctExplorationWeight,
        double mlBlend,
        double uctBlend,
        int minPriorCount,
        double globalPrior,
        Map<String, PriorData> actionPriors) {
      this.bias = bias;
      this.meanRewardWeight = meanRewardWeight;
      this.explorationWeight = explorationWeight;
      this.priorWeight = priorWeight;
      this.uctExplorationWeight = uctExplorationWeight;
      this.mlBlend = mlBlend;
      this.uctBlend = uctBlend;
      this.minPriorCount = minPriorCount;
      this.globalPrior = globalPrior;
      this.actionPriors = actionPriors;
    }

    static LogisticModel from(ModelFile modelFile) {
      if (modelFile == null) {
        return null;
      }

      double normalizedMlBlend = clamp(modelFile.mlBlend, 0.0, 1.0);
      double normalizedUctBlend = clamp(modelFile.uctBlend, 0.0, 1.0);
      double blendSum = normalizedMlBlend + normalizedUctBlend;
      if (blendSum <= 0.0) {
        normalizedMlBlend = 0.5;
        normalizedUctBlend = 0.5;
        blendSum = 1.0;
      }

      return new LogisticModel(
          modelFile.bias,
          modelFile.meanRewardWeight,
          modelFile.explorationWeight,
          modelFile.priorWeight,
          modelFile.uctExplorationWeight > 0.0
              ? modelFile.uctExplorationWeight
              : UCT_EXPLORATION_CONSTANT,
          normalizedMlBlend / blendSum,
          normalizedUctBlend / blendSum,
          Math.max(0, modelFile.minPriorCount),
          clamp01(modelFile.globalPrior == 0.0 ? DEFAULT_GLOBAL_PRIOR : modelFile.globalPrior),
          modelFile.actionPriors);
    }

    double lookupPrior(String actionKey) {
      if (actionPriors == null || actionKey == null) {
        return globalPrior;
      }

      PriorData priorData = actionPriors.get(actionKey);
      if (priorData == null
          || priorData.count < minPriorCount
          || !Double.isFinite(priorData.meanReward)) {
        return globalPrior;
      }
      return clamp01(priorData.meanReward);
    }
  }
}
