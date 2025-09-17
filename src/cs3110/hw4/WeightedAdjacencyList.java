package cs3110.hw4;

import java.util.*;

public class WeightedAdjacencyList<T> implements WeightedGraph<T> {

    private final Map<T, List<Pair<T, Integer>>> adjacencyList;
    private int edgeCount = 0;

    /**
     * Constructor to create a new weighted graph
     * @param vertices The initial set of vertices.
     */
    public WeightedAdjacencyList(List<T> vertices) {
        adjacencyList = new HashMap<>();
        for (T v : vertices) {
            if (!adjacencyList.containsKey(v)) {
                adjacencyList.put(v, new ArrayList<>());
            }
        }
    }

    /**
     * Adds the directed edge (u,v) to the graph. If the edge is already present, it should not be modified.
     * @param u The source vertex.
     * @param v The target vertex.
     * @param weight The weight of the edge (u,v).
     * @return True if the edge was added to the graph, false if 1) either u or v are not in the graph 2) the edge was already present.
     */
    @Override
    public boolean addEdge(T u, T v, int weight) {
        List<Pair<T, Integer>> neighbors = adjacencyList.get(u);
        if (neighbors == null || !adjacencyList.containsKey(v)) return false;

        for (Pair<T, Integer> neighbor : neighbors) {
            if (neighbor.getFirst().equals(v)) {
                return false;
            }
        }

        neighbors.add(Pair.create(v, weight));
        edgeCount++;

        return true;
    }

    /**
     * @param vertex A vertex to add to the graph.
     * @return False vertex was already in the graph, true otherwise.
     */
    @Override
    public boolean addVertex(T vertex) {
        if (adjacencyList.containsKey(vertex)) return false;
        adjacencyList.put(vertex, new ArrayList<>());
        return true;
    }

    /**
     * @return |V|
     */
    @Override
    public int getVertexCount() {
        return adjacencyList.size();
    }

    /**
     * @param v The name of a vertex.
     * @return True if v is in the graph, false otherwise.
     */
    @Override
    public boolean hasVertex(T v) {
        return adjacencyList.containsKey(v);
    }

    /**
     * @return An Iterable of V.
     */
    @Override
    public Iterable<T> getVertices() {
        return adjacencyList.keySet();
    }

    /**
     * @return |E|
     */
    @Override
    public int getEdgeCount() {
        return edgeCount;
    }

    /**
     * @param u The source of the edge.
     * @param v The target of the edge.
     * @return True if (u,v) is in the graph, false otherwise.
     */
    @Override
    public boolean hasEdge(T u, T v) {
        List<Pair<T, Integer>> neighbors = adjacencyList.get(u);
        if (neighbors == null) return false;
        return neighbors.stream().anyMatch(p -> p.getFirst().equals(v));
    }

    /**
     * @param u A vertex.
     * @return The neighbors of u in the weighted graph.
     */
    @Override
    public Iterable<T> getNeighbors(T u) {
        List<Pair<T, Integer>> neighbors = adjacencyList.get(u);
        if (neighbors == null) return Collections.emptyList();
        return adjacencyList.get(u).stream().map(Pair::getFirst).toList();
    }

    /**
     * @param u
     * @param v
     * @return
     */
    @Override
    public boolean areNeighbors(T u, T v) {
        return hasEdge(u,v);
    }

    /**
     * Uses Dijkstra's algorithm to find the (length of the) shortest path from s to all other reachable vertices in the graph.
     * If the graph contains negative edge weights, the algorithm should terminate, but the return value is undefined.
     * @param s The source vertex.
     * @return A Mapping from all reachable vertices to their distance from s. Unreachable vertices should NOT be included in the Map.
     */
    @Override
    public Map<T, Long> getShortestPaths(T s) {
        if (!adjacencyList.containsKey(s)) return Map.of();

        // Priority queue of pixels by their weight
        PriorityQueue<Pair<T, Long>> pq = new PriorityQueue<>(Comparator.comparingLong(Pair::getSecond));

        // Distance map from vertex s to all other vertices and initialize all to infinity
        Map<T, Long> distances = new HashMap<>();
        for (T v : adjacencyList.keySet()) {
            distances.put(v, Long.MAX_VALUE);
        }

        distances.put(s, 0L);
        pq.add(Pair.create(s, 0L));

        while (!pq.isEmpty()) {
            Pair<T, Long> current = pq.poll();
            T u = current.getFirst();
            long d = current.getSecond();
            if (d > distances.get(u)) {
                continue;
            }

            for (Pair<T, Integer> neighbor : adjacencyList.get(u)) {
                T v = neighbor.getFirst();
                int w = neighbor.getSecond();
                if (w < 0) return Map.of();

                if (distances.get(v) > distances.get(u) + w) {
                    distances.put(v, (distances.get(u) + w));
                    pq.add(Pair.create(v, distances.get(v)));
                }
            }

        }

        // Filter out unreachable vertices
        Map<T, Long> finiteDistances = new HashMap<>();
        for (var e : distances.entrySet()) {
            if (e.getValue() < Long.MAX_VALUE)
                finiteDistances.put(e.getKey(), e.getValue());
        }

        return finiteDistances;
    }
}
