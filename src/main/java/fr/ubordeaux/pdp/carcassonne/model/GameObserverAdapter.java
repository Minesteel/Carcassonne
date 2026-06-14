package fr.ubordeaux.pdp.carcassonne.model;

import java.util.List;

/**
 * Abstract adapter for {@link GameEventListener}.
 *
 * <p>Provides no-op default implementations of every fine-grained event method. Concrete observers
 * (e.g. {@code TurnController}, {@code CLIGameObserver}) extend this class and override only the
 * events they care about, avoiding boilerplate empty methods.
 */
public abstract class GameObserverAdapter implements GameEventListener {

  @Override
  public void onGameStarted(List<IPlayer> players, ITile firstTile) {}

  @Override
  public void onTileDrawn(IPlayer player, ITile tile) {}

  @Override
  public void onTilePlaced(IPlayer player, ITile tile, Position pos) {}

  @Override
  public void onMeeplePlaced(IPlayer player, TileSegment segment) {}

  @Override
  public void onMeepleSkipped(IPlayer player) {}

  @Override
  public void onTurnAdvanced(IPlayer nextPlayer) {}

  @Override
  public void onScoreUpdated(IPlayer player, int newScore) {}

  @Override
  public void onGameEnded(List<IPlayer> finalScores) {}

  @Override
  public void onUndoPerformed() {}

  @Override
  public void onRedoPerformed() {}

  @Override
  public void onError(String message) {}

  @Override
  public void onPlayerTimedOut(IPlayer player) {}
}
