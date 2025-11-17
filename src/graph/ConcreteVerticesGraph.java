/* Copyright (c) 2015-2016 MIT 6.005 
 * course staff, all rights reserved.
 */
package graph;

import java.util.*;

/**
 * A Graph implementation using a list of Vertex objects.
 * 
 * Each Vertex stores its own outgoing edges (targets) in a map.
 */
public class ConcreteVerticesGraph implements Graph<String> {

    private final List<Vertex> vertices = new ArrayList<>();

    /*
     * Abstraction function:
     *   AF(vertices) = A directed weighted graph where each element in vertices 
     *   represents one graph vertex, and the outgoing edges of that vertex are 
     *   stored in its internal target map.
     *
     * Representation invariant:
     *   - vertices contains no null
     *   - no duplicate vertex labels
     *   - each Vertex has a non-null label and valid internal mappings
     *   - all edge weights > 0
     *
     * Safety from rep exposure:
     *   - vertices() returns an unmodifiable defensive copy
     *   - sources() and targets() return new maps
     *   - Vertex objects are not exposed directly (no getters returning Vertex)
     */

    /** Constructor */
    public ConcreteVerticesGraph() {
        checkRep();
    }

    /** Checks the representation invariant */
    private void checkRep() {
        Set<String> seen = new HashSet<>();
        for (Vertex v : vertices) {
            assert v != null;
            assert !seen.contains(v.getLabel());
            seen.add(v.getLabel());
            v.checkRep();
        }
    }

    /** Find a vertex by label or return null */
    private Vertex getVertex(String label) {
        for (Vertex v : vertices) {
            if (v.getLabel().equals(label)) return v;
        }
        return null;
    }

    @Override
    public boolean add(String vertex) {
        if (vertex == null) return false;

        if (getVertex(vertex) != null)
            return false;

        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }

    @Override
    public int set(String source, String target, int weight) {
        if (source == null || target == null)
            throw new IllegalArgumentException("Source/target cannot be null");

        if (weight < 0)
            throw new IllegalArgumentException("Negative weight not allowed");

        // ensure vertices exist
        if (getVertex(source) == null) add(source);
        if (getVertex(target) == null) add(target);

        Vertex s = getVertex(source);
        Vertex t = getVertex(target);

        int previous = s.getTargets().getOrDefault(target, 0);

        if (weight == 0) {
            // remove edge
            s.removeTarget(target);
        } else {
            // add/update edge
            s.setTarget(target, weight);
        }

        checkRep();
        return previous;
    }

    @Override
    public boolean remove(String vertex) {
        Vertex v = getVertex(vertex);
        if (v == null) return false;

        // remove vertex
        vertices.remove(v);

        // remove all edges that point to this vertex
        for (Vertex u : vertices) {
            u.removeTarget(vertex);
        }

        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        Set<String> result = new HashSet<>();
        for (Vertex v : vertices) {
            result.add(v.getLabel());
        }
        return Collections.unmodifiableSet(result);
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Vertex v : vertices) {
            if (v.getTargets().containsKey(target)) {
                result.put(v.getLabel(), v.getTargets().get(target));
            }
        }
        return Collections.unmodifiableMap(result);
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Vertex v = getVertex(source);
        if (v == null) return Collections.emptyMap();

        return Collections.unmodifiableMap(new HashMap<>(v.getTargets()));
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("VerticesGraph:\n");

        for (Vertex v : vertices) {
            sb.append("  ").append(v.toString()).append("\n");
        }

        return sb.toString();
    }
}

/**
 * Mutable Vertex class storing outgoing edges.
 * Internal to ConcreteVerticesGraph.
 */
class Vertex {

    private final String label;
    private final Map<String, Integer> targets = new HashMap<>();

    /*
     * Abstraction function:
     *   AF(label, targets) = A vertex named 'label' with outgoing edges to 
     *   each vertex in targets, weighted by the integer value.
     *
     * Representation invariant:
     *   - label != null
     *   - targets contains no null keys
     *   - all weights > 0
     *
     * Safety from rep exposure:
     *   - no setters for label
     *   - targets map is never exposed directly (only copies returned)
     */

    public Vertex(String label) {
        if (label == null)
            throw new IllegalArgumentException("Label cannot be null");
        this.label = label;
        checkRep();
    }

    public String getLabel() {
        return label;
    }

    public Map<String, Integer> getTargets() {
        return Collections.unmodifiableMap(targets);
    }

    public void setTarget(String target, int weight) {
        if (target == null)
            throw new IllegalArgumentException("Target cannot be null");
        if (weight <= 0)
            throw new IllegalArgumentException("Weight must be positive");

        targets.put(target, weight);
        checkRep();
    }

    public void removeTarget(String target) {
        targets.remove(target);
        checkRep();
    }

    /** check rep invariant */
    public void checkRep() {
        assert label != null;
        for (String t : targets.keySet()) {
            assert t != null;
            assert targets.get(t) > 0;
        }
    }

    @Override
    public String toString() {
        return label + " -> " + targets.toString();
    }
}
