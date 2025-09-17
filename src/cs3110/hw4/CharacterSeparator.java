package cs3110.hw4;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class CharacterSeparator {

    /**
     * This method uses the WeightedAdjacencyList class to identify the space between characters in an image of text.
     * For efficiency, it should only construct a single graph object and should only make a constant
     * number of calls to Dijkstra's algorithm.
     * @param path The location of the image on disk.
     * @return Two lists of Integer. The first list indicates whitespace rows. The second list indicates whitespace columns. Returns null if some error occurred loading the image.
     */
    public static Pair<List<Integer>, List<Integer>> findSeparationWeighted(String path) {
        BitmapProcessor p;
        try {
            p = new BitmapProcessor(path);
        } catch (IOException e) {
            return null;
        }

        int[][] M = p.getRGBMatrix();
        int H = M.length, W = M[0].length;
        final int WHITE = 0xFFFFFFFF;

        // Build the brightness‐weighted pixel graph
        WeightedAdjacencyList<Integer> graph = new WeightedAdjacencyList<>(new ArrayList<>());
        final int[][] OFFS = {{1,0},{-1,0},{0,1},{0,-1}};
        // add all pixels
        for (int r = 0; r < H; r++)
            for (int c = 0; c < W; c++)
                graph.addVertex(r*W + c);
        // connect 4‐neighbors
        for (int r = 0; r < H; r++) {
            for (int c = 0; c < W; c++) {
                int u = r*W + c;
                for (var d : OFFS) {
                    int rr = r + d[0], cc = c + d[1];
                    if (rr<0||rr>=H||cc<0||cc>=W) continue;
                    int v = rr*W + cc;
                    int argb = M[rr][cc];
                    int rd = (argb>>16)&0xFF, gn = (argb>>8)&0xFF, bl = argb&0xFF;
                    int w = (255-rd)+(255-gn)+(255-bl);
                    graph.addEdge(u, v, w);
                }
            }
        }

        // Seed & run Dijkstra from left/right to get raw seam‐rows
        int base = H*W;
        int S_L = base, S_R = base+1;
        graph.addVertex(S_L); graph.addVertex(S_R);
        for (int r = 0; r < H; r++) {
            graph.addEdge(S_L, r*W +   0, 0);
            graph.addEdge(S_R, r*W + (W-1), 0);
        }
        Map<Integer,Long> dL = graph.getShortestPaths(S_L);
        Map<Integer,Long> dR = graph.getShortestPaths(S_R);

        List<Integer> rawRows = new ArrayList<>(W);
        for (int c = 0; c < W; c++) {
            long best = Long.MAX_VALUE;
            int bestR = 0;
            for (int r = 0; r < H; r++) {
                int idx = r*W + c;
                long d = dL.getOrDefault(idx,Long.MAX_VALUE)
                        + dR.getOrDefault(idx,Long.MAX_VALUE);
                if (d < best) { best = d; bestR = r; }
            }
            rawRows.add(bestR);
        }

        // Seed & run Dijkstra from top/bottom to get raw seam‐cols
        int S_T = base+2, S_B = base+3;
        graph.addVertex(S_T); graph.addVertex(S_B);
        for (int c = 0; c < W; c++) {
            graph.addEdge(S_T, c, 0);
            graph.addEdge(S_B, (H-1)*W + c, 0);
        }
        Map<Integer,Long> dT = graph.getShortestPaths(S_T);
        Map<Integer,Long> dB = graph.getShortestPaths(S_B);

        List<Integer> rawCols = new ArrayList<>(H);
        for (int r = 0; r < H; r++) {
            long best = Long.MAX_VALUE;
            int bestC = 0;
            for (int c = 0; c < W; c++) {
                int idx = r*W + c;
                long d = dT.getOrDefault(idx,Long.MAX_VALUE)
                        + dB.getOrDefault(idx,Long.MAX_VALUE);
                if (d < best) { best = d; bestC = c; }
            }
            rawCols.add(bestC);
        }

        // Collapse the graph‐based seams
        List<Integer> uniqueRows = rawRows.stream().distinct().sorted().collect(Collectors.toList());
        List<Integer> uniqueCols = rawCols.stream().distinct().sorted().collect(Collectors.toList());

        // pick up every pure‐white row/col
        List<Integer> whiteRows = new ArrayList<>();
        for (int r = 0; r < H; r++) {
            boolean allWhite = true;
            for (int c = 0; c < W; c++) {
                if (M[r][c] != WHITE) { allWhite = false; break; }
            }
            if (allWhite) whiteRows.add(r);
        }

        List<Integer> whiteCols = new ArrayList<>();
        for (int c = 0; c < W; c++) {
            boolean allWhite = true;
            for (int r = 0; r < H; r++) {
                if (M[r][c] != WHITE) { allWhite = false; break; }
            }
            if (allWhite) whiteCols.add(c);
        }

        // Merge & final dedupe+sort
        List<Integer> finalRows = new ArrayList<>();
        finalRows.addAll(uniqueRows);
        finalRows.addAll(whiteRows);
        finalRows = finalRows.stream().distinct().sorted().collect(Collectors.toList());

        List<Integer> finalCols = new ArrayList<>();
        finalCols.addAll(uniqueCols);
        finalCols.addAll(whiteCols);
        finalCols = finalCols.stream().distinct().sorted().collect(Collectors.toList());

        return Pair.create(finalRows, finalCols);
    }
}
