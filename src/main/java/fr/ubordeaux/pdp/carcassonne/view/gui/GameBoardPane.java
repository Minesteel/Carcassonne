package fr.ubordeaux.pdp.carcassonne.view.gui;

import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.Position;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;

/**
 * Game board pane — renders the Carcassonne board and handles mouse interaction.
 *
 * <p>Delegates rendering to {@link BoardRenderer}, coordinate conversion to {@link
 * BoardCoordinateHelper}, and meeple-zone logic to {@link MeepleZoneHelper}.
 */
public class GameBoardPane extends Pane {

  private final Canvas canvas;
  private final BoardCoordinateHelper coords;
  private final BoardRenderer renderer;

  private BoardInteractionListener interactionListener;

  private IGameEngine engine;
  private TurnPhase phase;
  private ITile phaseTile;
  private Position meepleAreaPos;

  private final Set<Position> validPositions = new HashSet<>();
  private Position hoverPos = null;
  private int hoverMeeple = -1;
  private Position hintPosition = null;

  /** No-arg constructor for tests (callbacks will not be invoked). */
  public GameBoardPane() {
    this((BoardInteractionListener) null);
  }

  /**
   * Constructs a board pane with the given interaction listener.
   *
   * @param listener receives tile- and meeple-placement callbacks; may be null
   */
  public GameBoardPane(BoardInteractionListener listener) {
    this.interactionListener = listener;
    this.coords = new BoardCoordinateHelper();
    int initSz = BoardCoordinateHelper.INITIAL_DIM * BoardCoordinateHelper.TILE_SIZE;
    canvas = new Canvas(initSz, initSz);
    getChildren().add(canvas);
    setMinSize(initSz, initSz);
    setPrefSize(initSz, initSz);
    this.renderer = new BoardRenderer(canvas, this, coords);
    canvas.setOnMouseMoved(this::onMouseMoved);
    canvas.setOnMouseClicked(this::onMouseClicked);
    renderer.drawEmptyGrid();
  }

  /**
   * Sets the interaction listener for board callbacks.
   *
   * @param listener the listener
   */
  void setInteractionListener(BoardInteractionListener listener) {
    this.interactionListener = listener;
  }

  /**
   * Attaches a game engine to this pane.
   *
   * @param engine the active game engine
   */
  void setEngine(IGameEngine engine) {
    this.engine = engine;
  }

  /**
   * Set the active interaction phase.
   *
   * @param phase current turn phase (null = no active game)
   * @param tile tile in hand or just-placed tile; null otherwise
   * @param meeplePos board position of just-placed tile (AWAIT_MEEPLE only)
   */
  void setPhase(TurnPhase phase, ITile tile, Position meeplePos) {
    this.phase = phase;
    this.phaseTile = tile;
    this.meepleAreaPos = meeplePos;
    hoverPos = null;
    hoverMeeple = -1;
    validPositions.clear();
    hintPosition = null;
    if (phase == TurnPhase.AWAIT_PLACE && tile != null && engine != null) {
      rebuildValidPositions(tile);
    }
  }

  /** Sets the AI hint position to highlight on the board. */
  void setHintPosition(Position pos) {
    this.hintPosition = pos;
  }

  private void rebuildValidPositions(ITile tile) {
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    int rot = tile.getRotation();
    for (Move m : moves) {
      if (m.rotation() != rot) {
        continue;
      }
      Position nb = engine.getBoard().getTilePositionsById().get(m.idTile());
      if (nb != null) {
        validPositions.add(nb.getNeighbor(m.side()));
      }
    }
    if (validPositions.isEmpty()) {
      for (Move m : moves) {
        Position nb = engine.getBoard().getTilePositionsById().get(m.idTile());
        if (nb != null) {
          validPositions.add(nb.getNeighbor(m.side()));
        }
      }
    }
  }

  /** Redraws the full board canvas from the current engine state. */
  void render() {
    renderer.render(
        engine,
        phase,
        phaseTile,
        meepleAreaPos,
        validPositions,
        hoverPos,
        hoverMeeple,
        hintPosition);
  }

  // ── Mouse handlers ──────────────────────────────────────────────

  private void onMouseMoved(MouseEvent e) {
    if (engine == null) {
      return;
    }
    boolean needsRender = false;

    if (phase == TurnPhase.AWAIT_PLACE) {
      Position pos = coords.canvasToBoard(e.getX(), e.getY());
      if (!pos.equals(hoverPos)) {
        hoverPos = pos;
        needsRender = true;
      }
    } else if (phase == TurnPhase.AWAIT_MEEPLE && meepleAreaPos != null) {
      Position pos = coords.canvasToBoard(e.getX(), e.getY());
      if (pos.equals(meepleAreaPos)) {
        double lx = e.getX() - coords.toCanvasX(meepleAreaPos.x());
        double ly = e.getY() - coords.toCanvasY(meepleAreaPos.y());
        int z = MeepleZoneHelper.hitZone(lx, ly, phaseTile);
        if (z != hoverMeeple) {
          hoverMeeple = z;
          needsRender = true;
        }
      } else if (hoverMeeple != -1) {
        hoverMeeple = -1;
        needsRender = true;
      }
    } else {
      if (hoverPos != null) {
        hoverPos = null;
        needsRender = true;
      }
      if (hoverMeeple != -1) {
        hoverMeeple = -1;
        needsRender = true;
      }
    }

    if (needsRender) {
      render();
    }
  }

  private void onMouseClicked(MouseEvent e) {
    if (engine == null || interactionListener == null || e.getButton() != MouseButton.PRIMARY) {
      return;
    }
    Position pos = coords.canvasToBoard(e.getX(), e.getY());

    if (phase == TurnPhase.AWAIT_PLACE && validPositions.contains(pos)) {
      Move move = findMoveFor(pos);
      if (move != null) {
        interactionListener.onTilePlaced(move);
      }
    } else if (phase == TurnPhase.AWAIT_MEEPLE
        && meepleAreaPos != null
        && pos.equals(meepleAreaPos)) {
      double lx = e.getX() - coords.toCanvasX(meepleAreaPos.x());
      double ly = e.getY() - coords.toCanvasY(meepleAreaPos.y());
      int z = MeepleZoneHelper.hitZone(lx, ly, phaseTile);
      if (z >= 0) {
        interactionListener.onMeeplePlaced(z / 3, z % 3);
      }
    }
  }

  private Move findMoveFor(Position targetPos) {
    List<Move> moves = engine.getBoard().getPossibleMoves(phaseTile);
    int rot = phaseTile.getRotation();
    for (Move m : moves) {
      if (m.rotation() != rot) {
        continue;
      }
      Position nb = engine.getBoard().getTilePositionsById().get(m.idTile());
      if (nb != null && nb.getNeighbor(m.side()).equals(targetPos)) {
        return m;
      }
    }
    for (Move m : moves) {
      Position nb = engine.getBoard().getTilePositionsById().get(m.idTile());
      if (nb != null && nb.getNeighbor(m.side()).equals(targetPos)) {
        return m;
      }
    }
    return null;
  }

  // ── Coordinate delegates ────────────────────────────────────────

  /**
   * Converts scene coordinates to a board position, accounting for zoom/pan transforms.
   *
   * @param sceneX the scene X coordinate
   * @param sceneY the scene Y coordinate
   * @return the board position under the given scene point
   */
  Position positionFromScene(double sceneX, double sceneY) {
    Point2D local = canvas.sceneToLocal(sceneX, sceneY);
    return coords.canvasToBoard(local.getX(), local.getY());
  }

  /**
   * Checks whether a board position is a valid placement target and returns the matching move.
   *
   * @param pos the board position to check
   * @return the move for this position, or null if invalid
   */
  Move tryFindMoveFor(Position pos) {
    if (phase != TurnPhase.AWAIT_PLACE || !validPositions.contains(pos)) {
      return null;
    }
    return findMoveFor(pos);
  }

  /**
   * Updates the hover position from external drag input and re-renders.
   *
   * @param pos the board position being hovered (null to clear)
   */
  void setDragHover(Position pos) {
    if (phase == TurnPhase.AWAIT_PLACE) {
      hoverPos = pos;
      render();
    }
  }

  /** Board bx to canvas pixel X. */
  double toCanvasX(int bx) {
    return coords.toCanvasX(bx);
  }

  /** Board by to canvas pixel Y. */
  double toCanvasY(int by) {
    return coords.toCanvasY(by);
  }

  /** Returns the canvas pixel at board origin (0,0). */
  double[] boardOriginOnCanvas() {
    return coords.boardOriginOnCanvas();
  }

  double canvasWidth() {
    return canvas.getWidth();
  }

  double canvasHeight() {
    return canvas.getHeight();
  }
}
