package fr.ubordeaux.pdp.carcassonne.model.graph;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class AdjacencyListExtendedTest {

  private AdjacencyList<String> graph;

  @BeforeEach
  void setUp() {
    graph = new AdjacencyList<>();
  }

  @Test
  void testAddNodeStandalone() {
    graph.addNode("A");
    Set<String> nodes = graph.getAllNodes();
    assertTrue(nodes.contains("A"));
    assertEquals(1, nodes.size());
  }

  @Test
  void testGetAllNodes() {
    graph.addEdge("A", "B");
    graph.addEdge("B", "C");
    Set<String> nodes = graph.getAllNodes();
    assertEquals(3, nodes.size());
    assertTrue(nodes.contains("A"));
    assertTrue(nodes.contains("B"));
    assertTrue(nodes.contains("C"));
  }

  @Test
  void testRemoveNode() {
    graph.addEdge("A", "B");
    graph.addEdge("B", "C");
    graph.removeNode("B");
    assertFalse(graph.getAllNodes().contains("B"));
    assertTrue(graph.getNeighbors("A").isEmpty());
    assertTrue(graph.getNeighbors("C").isEmpty());
  }

  @Test
  void testRemoveEdge() {
    graph.addEdge("A", "B");
    graph.addEdge("B", "C");
    graph.removeEdge("A", "B");
    assertFalse(graph.getNeighbors("A").contains("B"));
    assertFalse(graph.getNeighbors("B").contains("A"));
    // B-C should still exist
    assertTrue(graph.getNeighbors("B").contains("C"));
  }

  @Test
  void testRemoveEdgeNonExistentNodes() {
    // Should not throw
    graph.removeEdge("X", "Y");
    assertTrue(graph.getAllNodes().isEmpty());
  }

  @Test
  void testGetNeighborsNonExistent() {
    Set<String> neighbors = graph.getNeighbors("nonexistent");
    assertNotNull(neighbors);
    assertTrue(neighbors.isEmpty());
  }

  @Test
  void testGetConnectedComponentsEmptyGraph() {
    Set<String> components = graph.getConnectedComponents("A");
    assertNotNull(components);
    assertTrue(components.isEmpty());
  }

  @Test
  void testGetConnectedComponentsTwoComponents() {
    graph.addEdge("A", "B");
    graph.addEdge("C", "D");
    Set<String> comp1 = graph.getConnectedComponents("A");
    assertEquals(2, comp1.size());
    assertTrue(comp1.contains("A"));
    assertTrue(comp1.contains("B"));
    assertFalse(comp1.contains("C"));
  }

  @Test
  void testClearGraph() {
    graph.addEdge("A", "B");
    graph.addEdge("B", "C");
    graph.clearGraph();
    assertTrue(graph.getAllNodes().isEmpty());
  }

  @Test
  void testAddDuplicateNode() {
    graph.addNode("A");
    graph.addNode("A");
    assertEquals(1, graph.getAllNodes().size());
  }

  @Test
  void testSelfLoop() {
    graph.addEdge("A", "A");
    assertTrue(graph.getNeighbors("A").contains("A"));
    Set<String> comp = graph.getConnectedComponents("A");
    assertEquals(1, comp.size());
  }
}
