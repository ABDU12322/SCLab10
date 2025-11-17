/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package poet;

import graph.Graph;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;

/**
 * A graph-based poetry generator.
 */
public class GraphPoet {

    private final Graph<String> graph = Graph.empty();

    // Abstraction function:
    //   Represents a word-affinity graph where:
    //     - vertices are words appearing in the corpus
    //     - directed weighted edges represent adjacency frequency
    //
    // Representation invariant:
    //   - graph is never null
    //
    // Safety from rep exposure:
    //   - graph field is private and final
    //   - no method ever leaks internal mutable objects

    /**
     * Create a new poet with the graph from corpus.
     *
     * @param corpus text file from which to derive the poet's affinity graph
     * @throws IOException if the corpus file cannot be found or read
     */
    public GraphPoet(File corpus) throws IOException {
        Objects.requireNonNull(corpus, "Corpus file cannot be null");

        List<String> words = readWords(corpus);

        // Build affinity graph
        for (int i = 0; i < words.size(); i++) {
            graph.add(words.get(i).toLowerCase());

            if (i < words.size() - 1) {
                String w1 = words.get(i).toLowerCase();
                String w2 = words.get(i + 1).toLowerCase();

                int old = graph.set(w1, w2, graph.targets(w1).getOrDefault(w2, 0) + 1);
            }
        }

        checkRep();
    }

    /** Read all words from the file, case-insensitive. */
    private List<String> readWords(File file) throws IOException {
        String text = Files.readString(file.toPath());

        String[] tokens = text.split("\\s+");

        List<String> words = new ArrayList<>();
        for (String tok : tokens) {
            if (!tok.isEmpty()) {
                words.add(tok);
            }
        }
        return words;
    }

    // checkRep
    private void checkRep() {
        assert graph != null : "Graph must not be null";
    }

    /**
     * Generate a poem by adding bridge words.
     *
     * @param input string from which to create the poem
     * @return poem (as described above)
     */
    public String poem(String input) {
        Objects.requireNonNull(input);

        String[] tokens = input.trim().split("\\s+");
        if (tokens.length == 0) return "";

        List<String> output = new ArrayList<>();
        output.add(tokens[0]); // first word unchanged

        for (int i = 0; i < tokens.length - 1; i++) {
            String w1 = tokens[i].toLowerCase();
            String w2 = tokens[i + 1].toLowerCase();

            String bridge = findBridge(w1, w2);
            if (bridge != null) {
                output.add(bridge.toLowerCase()); // bridge words always lowercase
            }

            output.add(tokens[i + 1]); // retain original case for input words
        }

        return String.join(" ", output);
    }

    /** Find the best bridge word b such that w1 -> b -> w2 has max weight. */
    private String findBridge(String w1, String w2) {
        Map<String, Integer> w1Targets = graph.targets(w1);
        if (w1Targets.isEmpty()) return null;

        String best = null;
        int bestWeight = 0;

        for (String b : w1Targets.keySet()) {
            int w1_b = w1Targets.get(b);

            int b_w2 = graph.targets(b).getOrDefault(w2, 0);
            if (b_w2 > 0) {
                int total = w1_b + b_w2;
                if (total > bestWeight) {
                    bestWeight = total;
                    best = b;
                }
            }
        }
        return best;
    }

    @Override
    public String toString() {
        return "GraphPoet using graph:\n" + graph.toString();
    }
}
