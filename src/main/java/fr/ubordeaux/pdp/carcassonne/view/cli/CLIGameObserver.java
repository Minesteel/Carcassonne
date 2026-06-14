package fr.ubordeaux.pdp.carcassonne.view.cli;

import fr.ubordeaux.pdp.carcassonne.config.I18n;
import fr.ubordeaux.pdp.carcassonne.model.GameObserverAdapter;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ISubject;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Position;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import fr.ubordeaux.pdp.carcassonne.util.GameLogger;
import java.io.PrintStream;
import java.util.List;

/**
 * Concrete Observer for the CLI view (ConcreteObserver in the GoF pattern).
 *
 * <p>Extends {@link GameObserverAdapter} and overrides the fine-grained event callbacks to print
 * human-readable game notifications to the terminal. An instance is registered with the game engine
 * via {@code engine.attach(this)} when a new game is created from the CLI.
 */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public class CLIGameObserver extends GameObserverAdapter {

  private final PrintStream out;

  /**
   * Creates a CLI observer that writes notifications to the given stream.
   *
   * @param out the output stream (typically {@code System.out})
   */
  public CLIGameObserver(PrintStream out) {
    this.out = out;
  }

  /**
   * Generic pull-model fallback. Called when a plain {@link
   * fr.ubordeaux.pdp.carcassonne.model.IObserver} notification is dispatched; performs no action by
   * default since the CLI relies on the fine-grained push events defined below.
   */
  @Override
  public void update(ISubject subject) {
    // CLI observers use fine-grained push events; generic pull is a no-op here.
  }

  @Override
  public void onGameStarted(List<IPlayer> players, ITile firstTile) {
    out.println(I18n.t("game.started", players.size()));
  }

  @Override
  public void onTileDrawn(IPlayer player, ITile tile) {
    out.println(I18n.t("game.draw", player.getUserName(), tile.getId()));
  }

  @Override
  public void onTilePlaced(IPlayer player, ITile tile, Position pos) {
    out.println(I18n.t("game.place", player.getUserName(), tile.getId(), pos));
  }

  @Override
  public void onMeeplePlaced(IPlayer player, TileSegment segment) {
    out.println(I18n.t("game.meeple", player.getUserName()));
  }

  @Override
  public void onMeepleSkipped(IPlayer player) {
    out.println(I18n.t("game.skip", player.getUserName()));
  }

  @Override
  public void onTurnAdvanced(IPlayer nextPlayer) {
    out.println(I18n.t("game.turn", nextPlayer.getUserName()));
  }

  @Override
  public void onScoreUpdated(IPlayer player, int newScore) {
    out.println(I18n.t("game.score", player.getUserName(), newScore));
  }

  @Override
  public void onGameEnded(List<IPlayer> players) {
    out.println(I18n.t("game.over.header"));
    players.forEach(p -> out.println(I18n.t("game.over.player", p.getUserName(), p.getScore())));
  }

  @Override
  public void onUndoPerformed() {
    out.println(I18n.t("game.undo"));
  }

  @Override
  public void onRedoPerformed() {
    out.println(I18n.t("game.redo"));
  }

  @Override
  public void onError(String message) {
    GameLogger.error("CLIGameObserver", message);
  }

  @Override
  public void onPlayerTimedOut(IPlayer player) {
    out.println("[Blitz] " + player.getUserName() + " has run out of time and is eliminated!");
  }
}
