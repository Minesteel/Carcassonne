package fr.ubordeaux.pdp.carcassonne.model.graph;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * Implements a generic undirected adjacency list graph with BFS-based connected component search.
 */
public class AdjacencyList<T> implements IAdjacencyList<T> {

  private final Map<T, Set<T>> adjacencyList = new HashMap<>();

  @Override
  public void clearGraph() {
    adjacencyList.clear();
  }

  @Override
  public void addNode(T node) {
    adjacencyList.putIfAbsent(node, new HashSet<>());
  }

  @Override
  public void addEdge(T source, T destination) {
    addNode(source);
    addNode(destination);
    adjacencyList.get(source).add(destination);
    adjacencyList.get(destination).add(source);
  }

  @Override
  public void removeNode(T node) {
    adjacencyList.remove(node);
    adjacencyList.values().forEach(set -> set.remove(node));
  }

  @Override
  public void removeEdge(T node1, T node2) {
    adjacencyList.getOrDefault(node1, Collections.emptySet()).remove(node2);
    adjacencyList.getOrDefault(node2, Collections.emptySet()).remove(node1);
  }

  @Override
  public Set<T> getNeighbors(T node) {
    return adjacencyList.getOrDefault(node, Collections.emptySet());
  }

  @Override
  public Set<T> getAllNodes() {
    return adjacencyList.keySet();
  }

  @Override
  public Set<T> getConnectedComponents(T targetNode) {
    Set<T> visited = new HashSet<>();
    if (adjacencyList.isEmpty()) {
      return visited;
    }

    Queue<T> queue = new LinkedList<>();
    queue.add(targetNode);
    visited.add(targetNode);

    while (!queue.isEmpty()) {
      T current = queue.poll();
      for (T neighbor : getNeighbors(current)) {
        if (!visited.contains(neighbor)) {
          visited.add(neighbor);
          queue.add(neighbor);
        }
      }
    }
    return visited;
  }
}
