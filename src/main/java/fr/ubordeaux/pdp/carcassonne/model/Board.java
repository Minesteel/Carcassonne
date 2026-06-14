package fr.ubordeaux.pdp.carcassonne.model;

import fr.ubordeaux.pdp.carcassonne.model.graph.AdjacencyList;
import fr.ubordeaux.pdp.carcassonne.model.graph.IAdjacencyList;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Implements the game board, managing tile placement, meeple tracking, and the adjacency graph. */
public class Board implements IBoard {

  private final Map<Position, ITile> tiles = new HashMap<>();
  private final IAdjacencyList<TileSegment> graph = new AdjacencyList<>();
  private final Map<TileSegment, IPlayer> meeples = new HashMap<>();
  private final Map<Integer, Set<TileSegment>> segmentsById = new HashMap<>();
  private final Map<Integer, Position> tilePositionsById = new HashMap<>();
  /* History for Tiles and Moves */
  private ArrayList<String> tilesHistory = new ArrayList<>();
  private ArrayList<String> movesHistory = new ArrayList<>();
  private ArrayList<String> meeplesHistory = new ArrayList<>();
  private int indexHistory = -1;
  private int nbUndo = 0;

  private boolean initialized = false;

  @Override
  public void initializeBoard(ITile initialTile) {
    if (initialized) {
      throw new IllegalStateException("Board has already been initialized");
    }
    if (initialTile == null) {
      throw new IllegalArgumentException("Initial tile cannot be null");
    }
    if (!tiles.isEmpty()) {
      throw new IllegalStateException("Board has already been initialized");
    }
    Position position = new Position(0, 0);
    tiles.put(position, initialTile);

    addTileInHistory(initialTile);
    this.movesHistory.add("x");
    this.meeplesHistory.add("x");

    tilePositionsById.put(initialTile.getId(), position);
    linkTileToGraph(initialTile, position);
    this.initialized = true;
  }

  @Override
  public void clearBoard() {
    this.initialized = false;
    tiles.clear();
    meeples.clear();
    tilePositionsById.clear();
    graph.clearGraph();
  }

  private void linkTileToGraph(ITile tile, Position position) {
    TileSegment[] nodes = new TileSegment[12];
    Set<TileSegment> segments = new HashSet<>();
    for (int side = 0; side < 4; side++) {
      for (int param = 0; param < 3; param++) {
        nodes[side * 3 + param] = new TileSegment(tile.getId(), side, param);
        segments.add(nodes[side * 3 + param]);
        graph.addNode(nodes[side * 3 + param]);
      }
    }
    segmentsById.put(tile.getId(), segments);

    // Connect segments within the tile based on side types and connections
    for (int side = 0; side < 4; side++) {
      if (!(tile.getSide(side) == SideType.ROAD || tile.getSide(side) == SideType.STREAM)) {
        graph.addEdge(nodes[side * 3], nodes[side * 3 + 1]);
        graph.addEdge(nodes[side * 3 + 1], nodes[side * 3 + 2]);
      }
      boolean hasFieldColisionOnRoad = tile.getSide(side) == SideType.STREAM
          && (tile.getSide((side + 1) % 4) == SideType.ROAD
              || tile.getSide((side - 1) % 4) == SideType.ROAD);
      boolean hasFieldColisionOnStream = tile.getSide(side) == SideType.ROAD
          && (tile.getSide((side + 1) % 4) == SideType.STREAM
              || tile.getSide((side - 1) % 4) == SideType.STREAM);
      for (int otherSide = side + 1; otherSide < 4; otherSide++) {
        if (tile.areConnected(side, otherSide)) {
          if (hasFieldColisionOnRoad || hasFieldColisionOnStream) {
            graph.addEdge(nodes[side * 3 + 1], nodes[otherSide * 3 + 1]);
          } else {
            graph.addEdge(nodes[side * 3], nodes[otherSide * 3 + 2]);
            graph.addEdge(nodes[side * 3 + 1], nodes[otherSide * 3 + 1]);
            graph.addEdge(nodes[side * 3 + 2], nodes[otherSide * 3]);
          }
        }
      }
      if (tile.getSide(side) != SideType.CITY && tile.getSide((side + 1) % 4) != SideType.CITY) {
        graph.addEdge(nodes[side * 3 + 2], nodes[((side + 1) % 4) * 3]);
      }
    }

    // Connect segments to neighboring tiles
    for (int side = 0; side < 4; side++) {
      Position neighborPos = position.getNeighbor(side);
      if (tiles.containsKey(neighborPos)) {
        int oppositeSide = (side + 2) % 4;
        ITile neighborTile = tiles.get(neighborPos);
        TileSegment neighborSegment0 = new TileSegment(neighborTile.getId(), oppositeSide, 0);
        graph.addEdge(nodes[side * 3 + 2], neighborSegment0);
        TileSegment neighborSegment1 = new TileSegment(neighborTile.getId(), oppositeSide, 1);
        graph.addEdge(nodes[side * 3 + 1], neighborSegment1);
        TileSegment neighborSegment2 = new TileSegment(neighborTile.getId(), oppositeSide, 2);
        graph.addEdge(nodes[side * 3], neighborSegment2);
      }
    }
  }

  @Override
  public void placeTile(ITile tile, Move move) {
    if (!initialized) {
      throw new IllegalStateException("Board must be initialized before placing tiles");
    }
    Position position = tilePositionsById.get(move.idTile()).getNeighbor(move.side());
    tile.setRotation(move.rotation());
    tiles.put(position, tile);
    tilePositionsById.put(tile.getId(), position);
    linkTileToGraph(tile, position);
  }

  @Override
  public void placeMeeple(TileSegment segment, IPlayer player) {
    meeples.put(segment, player);
    player.useMeeple();
  }

  @Override
  public void removeTile(Move move) {
    Position position = tilePositionsById.get(move.idTile()).getNeighbor(move.side());
    ITile tile = tiles.get(position);
    unlinkTileToGraph(tile);
    tiles.remove(position);
    tilePositionsById.remove(tile.getId());
    segmentsById.remove(tile.getId());
  }

  @Override
  public boolean isValidTile(ITile tile, Move move) {
    Position position = tilePositionsById.get(move.idTile()).getNeighbor(move.side());
    int savedRotation = tile.getRotation();
    tile.setRotation(move.rotation());
    if (tiles.containsKey(position)) {
      return false; // cannot place on an occupied position
    }
    try {
      boolean hasStreamConnection = false;
      for (int side = 0; side < 4; side++) {
        Position neighborPos = position.getNeighbor(side);
        if (tiles.containsKey(neighborPos)) {
          SideType tileSide = tile.getSide(side);
          SideType neighborSide = tiles.get(neighborPos).getSide((side + 2) % 4);
          if (tileSide == SideType.STREAM && neighborSide == SideType.STREAM) {
            hasStreamConnection = true;
          }
          if (tileSide != neighborSide) {
            return false;
          }
        }
      }
      return !(tile.isStreamTile() && !hasStreamConnection);
    } finally {
      tile.setRotation(savedRotation);
    }
  }

  @Override
  public IPlayer getOccupant(TileSegment segment) {
    return meeples.get(segment);
  }

  /**
   * Returns true if the zone containing the given segment already has a meeple on it.
   *
   * @param segment the segment to check
   * @return true if the connected zone is occupied, false otherwise
   */
  public boolean isZoneOccupied(TileSegment segment) {
    Set<TileSegment> zone = graph.getConnectedComponents(segment);
    for (TileSegment node : zone) {
      if (this.getOccupant(node) != null) {
        return true;
      }
    }
    return false;
  }

  @Override
  public boolean isValidMeeple(TileSegment segment, IPlayer player) {
    ITile tile = tiles.get(tilePositionsById.get(segment.tileId()));
    return !isZoneOccupied(segment)
        && player.hasMeeples()
        && tile.getSide(segment.side()) != SideType.STREAM; // Cannot place on stream segments
  }

  @Override
  public List<Move> getPossibleMoves(ITile tile) {
    List<Move> moves = new ArrayList<>();
    Set<String> seen = new HashSet<>();

    for (Map.Entry<Integer, Position> entry : tilePositionsById.entrySet()) {
      int placedTileId = entry.getKey();
      Position placedPos = entry.getValue();

      for (int side = 0; side < 4; side++) {
        Position neighborPos = placedPos.getNeighbor(side);
        if (!tiles.containsKey(neighborPos)) {
          for (int rotation = 0; rotation < 4; rotation++) {
            String key = neighborPos.x() + "," + neighborPos.y() + "," + rotation;
            if (!seen.contains(key)) {
              Move move = new Move(placedTileId, side, rotation);
              if (isValidTile(tile, move)) {
                seen.add(key);
                moves.add(move);
              }
            }
          }
        }
      }
    }

    return moves;
  }

  private void unlinkTileToGraph(ITile tile) {
    Set<TileSegment> segments = segmentsById.get(tile.getId());
    if (segments == null) {
      return;
    }
    for (TileSegment segment : segments) {
      meeples.remove(segment);
      graph.removeNode(segment);
    }
  }

  @Override
  public void removeMeeple(TileSegment segment) {
    IPlayer player = meeples.remove(segment);
    if (player != null) {
      player.retrieveMeeple();
    }
  }

  @Override
  public void doUndo() {
    this.nbUndo++;
  }

  @Override
  public void doRedo() {
    this.nbUndo--;
  }

  @Override
  public void addHistory(ITile tile, Move move) {
    removeUndoMoves(); // update turn history

    // resynchronize indexHistory with actual list sizes after cleanup
    indexHistory = Math.max(Math.max(tilesHistory.size(), movesHistory.size()),
        meeplesHistory.size()) - 1;
    indexHistory++;
    addTileInHistory(tile);
    addMoveInHistory(move);
    this.meeplesHistory.add("-");
  }

  /** Removes the last entry from the move, tile, and meeple history. */
  public void removeHistory() {
    removeLastTileInHistory();
    removeLastMoveInHistory();
    removeLastMeepleInHistory();
  }

  @Override
  public void removeUndoMoves() {
    for (int i = 0; i < nbUndo; i++) {
      removeLastMoveInHistory();
      removeLastTileInHistory();
      removeLastMeepleInHistory();
    }
    this.nbUndo = 0;
  }

  /** Adds a tile encoding to the tiles history. */
  public void addTileInHistory(ITile tile) {
    tilesHistory.add(tile.getEncoding());
  }

  /** Adds a move encoding to the moves history. */
  public void addMoveInHistory(Move move) {
    movesHistory.add(
        String.valueOf(move.idTile())
            + '-'
            + String.valueOf(move.side())
            + '-'
            + String.valueOf(move.rotation()));
  }

  @Override
  public void addMeepleInHistory(TileSegment segment) {
    String value = String.valueOf(segment.tileId())
        + '-'
        + String.valueOf(segment.side())
        + '-'
        + String.valueOf(segment.param());
    if (this.indexHistory < meeplesHistory.size()) {
      meeplesHistory.set(this.indexHistory, value);
    } else {
      meeplesHistory.add(value);
    }
  }

  public void removeLastTileInHistory() {
    tilesHistory.removeLast();
  }

  public void removeLastMoveInHistory() {
    movesHistory.removeLast();
  }

  public void removeLastMeepleInHistory() {
    meeplesHistory.removeLast();
  }

  @Override
  public IAdjacencyList<TileSegment> getGraph() {
    return graph;
  }

  @Override
  public Map<TileSegment, IPlayer> getMeeples() {
    return meeples;
  }

  @Override
  public Map<Integer, Position> getTilePositionsById() {
    return tilePositionsById;
  }

  @Override
  public Map<Position, ITile> getTilesByPosition() {
    return tiles;
  }

  @Override
  public ITile getTileAt(int x, int y) {
    return tiles.get(new Position(x, y));
  }

  @Override
  public Set<TileSegment> getSegmentsById(int tileId) {
    return segmentsById.getOrDefault(tileId, new HashSet<>());
  }

  @Override
  public ArrayList<String> getTilesHistory() {
    return tilesHistory;
  }

  @Override
  public ArrayList<String> getMovesHistory() {
    return movesHistory;
  }

  @Override
  public ArrayList<String> getMeeplesHistory() {
    return meeplesHistory;
  }
}
