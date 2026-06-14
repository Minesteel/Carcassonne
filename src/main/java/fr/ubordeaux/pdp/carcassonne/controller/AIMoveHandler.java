package fr.ubordeaux.pdp.carcassonne.controller;

import fr.ubordeaux.pdp.carcassonne.ai.AIManager;
import fr.ubordeaux.pdp.carcassonne.ai.AIStrategy;
import fr.ubordeaux.pdp.carcassonne.ai.Hint;
import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.config.I18n;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.Position;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import fr.ubordeaux.pdp.carcassonne.util.GameLogger;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles AI player initialization and turn execution. Used by {@link GameTurnManager} to isolate
 * AI concerns.
 */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public class AIMoveHandler {

  /** Callback so the handler can drive turn state changes in the manager. */
  public interface TurnCallback {
    IGameEngine getEngine();

    void setCurrentTile(ITile tile);

    void setLastPlacedPos(Position pos);

    void advanceTurn();

    void endGame();
  }

  private final GameTurnManager.ViewCallback view;
  private AIManager aiManager;

  public AIMoveHandler(GameTurnManager.ViewCallback view) {
    this.view = view;
  }

  /**
   * Initialises the AI manager for the given engine and number of players.
   *
   * @param config the game configuration containing AI strategy settings
   * @param engine the game engine to use for AI decision-making
   * @param numPlayers the total number of players in the game
   */
  public void initialize(GameConfig config, IGameEngine engine, int numPlayers) {
    aiManager = new AIManager();
    List<IPlayer> players = new ArrayList<>();
    for (int i = 0; i < numPlayers; i++) {
      players.add(engine.getPlayer(i));
    }
    aiManager.initialize(config, players);
  }

  public void clearAI() {
    aiManager = null;
  }

  public boolean isAI(IPlayer player) {
    return aiManager != null && aiManager.isAI(player);
  }

  /** Executes an AI turn in a background thread and posts UI updates via the view callback. */
  public void executeAITurn(TurnCallback callback) {
    Thread aiThread =
        new Thread(
            () -> {
              try {
                IGameEngine engine = callback.getEngine();
                IPlayer currentPlayer = engine.whoseTurn();
                if (aiManager == null || !aiManager.isAI(currentPlayer)) {
                  return;
                }
                if (engine.isEndGame()) {
                  view.runOnUiThread(callback::endGame);
                  return;
                }

                GameLogger.verbose("TurnCtrl", "AI is thinking: " + currentPlayer.getUserName());
                view.runOnUiThread(
                    () ->
                        view.setStatus(
                            I18n.t("gui.status.ai_thinking", currentPlayer.getUserName())));

                ITile tile;
                List<Move> moves;
                do {
                  if (engine.isEndGame()) {
                    view.runOnUiThread(callback::endGame);
                    return;
                  }
                  engine.drawTile();
                  tile = engine.getCurrentTile();
                  if (tile == null) {
                    view.runOnUiThread(callback::endGame);
                    return;
                  }
                  moves = engine.getBoard().getPossibleMoves(tile);
                } while (moves.isEmpty());

                AIStrategy strategy = aiManager.getStrategy(currentPlayer);
                if (strategy == null) {
                  return;
                }

                IPlayer opponent = getSearchOpponent(engine, currentPlayer);
                Move bestMove =
                    strategy.findBestMove(
                        engine,
                        engine.getRemainingTilesAboveProba(0.1f),
                        tile,
                        currentPlayer,
                        opponent);
                if (bestMove == null) {
                  bestMove = strategy.getBestMoveSoFar();
                }
                if (bestMove == null && !moves.isEmpty()) {
                  bestMove = moves.get(0);
                }
                if (bestMove == null) {
                  view.runOnUiThread(callback::advanceTurn);
                  return;
                }

                Position nbPos = engine.getBoard().getTilePositionsById().get(bestMove.idTile());
                final Position placedPos = nbPos.getNeighbor(bestMove.side());
                tile.setRotation(bestMove.rotation());
                engine.placeTile(bestMove, tile);

                TileSegment meepleSegment = strategy.getBestMeepleSegment();
                IPlayer activePlayer = engine.whoseTurn();
                boolean meeplePlaced =
                    meepleSegment != null
                        && activePlayer.hasMeeples()
                        && engine.getBoard().isValidMeeple(meepleSegment, activePlayer);
                if (meeplePlaced) {
                  engine.placeMeeple(meepleSegment);
                } else {
                  engine.skipMeeple();
                }

                GameLogger.verbose("TurnCtrl", "AI played: " + currentPlayer.getUserName());
                GameLogger.debug(
                    "TurnCtrl",
                    "AI played: "
                        + currentPlayer.getUserName()
                        + " tile#"
                        + tile.getId()
                        + " at ("
                        + placedPos.x()
                        + ","
                        + placedPos.y()
                        + ") rot="
                        + bestMove.rotation()
                        + " meeple="
                        + (meeplePlaced ? GameTurnManager.segmentLabel(meepleSegment) : "skip"));

                Position finalPlacedPos = placedPos;
                view.runOnUiThread(
                    () -> {
                      callback.setCurrentTile(null);
                      callback.setLastPlacedPos(finalPlacedPos);
                      view.renderBoard();
                      view.refreshAll();
                      callback.advanceTurn();
                    });
              } catch (Exception ex) {
                view.runOnUiThread(() -> view.showError(I18n.t("gui.error.ai", ex.getMessage())));
              }
            });
    aiThread.setDaemon(true);
    aiThread.start();
  }

  /** Computes and shows a hint for the current tile placement. */
  public void handleHint(IGameEngine engine, ITile currentTile) {
    if (engine == null || currentTile == null) {
      view.setStatus(I18n.t("gui.status.hint_draw_first"));
      return;
    }
    IPlayer player = engine.whoseTurn();
    ITile tile = currentTile;
    view.setStatus(I18n.t("gui.status.hint_computing"));
    Thread hintThread =
        new Thread(
            () -> {
              Hint hint = new Hint();
              Move bestMove = hint.suggestMove(engine, tile, player);
              TileSegment meepleSegment = hint.suggestMeepleSegment();
              view.runOnUiThread(
                  () -> {
                    if (bestMove == null) {
                      view.setStatus(I18n.t("gui.status.hint_no_move"));
                      return;
                    }
                    Position nb = engine.getBoard().getTilePositionsById().get(bestMove.idTile());
                    if (nb == null) {
                      view.setStatus(I18n.t("gui.status.hint_no_move"));
                      return;
                    }
                    Position target = nb.getNeighbor(bestMove.side());
                    view.setHintPosition(target);
                    view.renderBoard();
                    String meepleMsg =
                        meepleSegment != null
                            ? I18n.t(
                                "gui.status.hint_meeple",
                                GameTurnManager.segmentLabel(meepleSegment))
                            : I18n.t("gui.status.hint_skip");
                    view.setStatus(
                        I18n.t(
                            "gui.status.hint_result",
                            target.x(),
                            target.y(),
                            bestMove.rotation(),
                            meepleMsg));
                  });
            });
    hintThread.setDaemon(true);
    hintThread.start();
  }

  private IPlayer getSearchOpponent(IGameEngine engine, IPlayer currentPlayer) {
    for (int i = 0; i < engine.getPlayerCount(); i++) {
      IPlayer candidate = engine.getPlayer(i);
      if (!candidate.equals(currentPlayer)) {
        return candidate;
      }
    }
    return currentPlayer;
  }
}
