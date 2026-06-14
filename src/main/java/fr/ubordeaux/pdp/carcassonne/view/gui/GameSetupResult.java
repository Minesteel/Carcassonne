package fr.ubordeaux.pdp.carcassonne.view.gui;

import java.util.List;

/** Result object for game setup dialog. */
public class GameSetupResult {
  public final int numPlayers;
  public final List<Boolean> aiPlayers;
  public final List<String> strategies;

  /**
   * Creates a game setup result with the given player configuration.
   *
   * @param numPlayers the number of players
   * @param aiPlayers list of booleans indicating which players are AI
   * @param strategies list of strategy names for AI players (null for human players)
   */
  public GameSetupResult(int numPlayers, List<Boolean> aiPlayers, List<String> strategies) {
    this.numPlayers = numPlayers;
    this.aiPlayers = aiPlayers;
    this.strategies = strategies;
  }
}
