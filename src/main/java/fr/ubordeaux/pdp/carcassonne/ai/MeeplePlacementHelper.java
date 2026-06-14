package fr.ubordeaux.pdp.carcassonne.ai;

import fr.ubordeaux.pdp.carcassonne.model.IBoard;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import fr.ubordeaux.pdp.carcassonne.model.TileSegmentHelper;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Shared helper for collecting valid meeple placements on a tile. */
final class MeeplePlacementHelper {

  private MeeplePlacementHelper() {
    // Utility class.
  }

  static List<TileSegment> getValidMeepleSegments(
      ITile tile, IBoard board, IPlayer player, boolean deduplicateByFeature) {
    List<TileSegment> segments = new ArrayList<>();
    Set<Set<TileSegment>> seenZones = deduplicateByFeature ? new HashSet<>() : null;
    int tileId = tile.getId();

    for (int side = 0; side < 4; side++) {
      for (int param = 0; param < 3; param++) {
        TileSegment canonical = TileSegmentHelper.canonicalCorner(tile, tileId, side, param);
        if (canonical.side() != side || canonical.param() != param) {
          continue;
        }
        if (!board.isValidMeeple(canonical, player)) {
          continue;
        }

        if (deduplicateByFeature) {
          Set<TileSegment> zone = board.getGraph().getConnectedComponents(canonical);
          if (!seenZones.add(zone)) {
            continue;
          }
        }

        segments.add(canonical);
      }
    }

    if (tile.hasMonastery()) {
      TileSegment monasterySegment = new TileSegment(tileId, 4, 0);
      if (board.isValidMeeple(monasterySegment, player)) {
        if (deduplicateByFeature) {
          Set<TileSegment> zone = board.getGraph().getConnectedComponents(monasterySegment);
          if (seenZones.add(zone)) {
            segments.add(monasterySegment);
          }
        } else {
          segments.add(monasterySegment);
        }
      }
    }

    return segments;
  }
}
