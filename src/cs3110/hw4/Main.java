package cs3110.hw4;

import java.io.IOException;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        // Hard‐coded path to one of the example images in src/cs3110/hw4
        String path = "src/cs3110/hw4/ex7-image.bmp";

        // 1) Load the original image
        BitmapProcessor before;
        try {
            before = new BitmapProcessor(path);
        } catch (IOException e) {
            System.err.println("Cannot load image: " + e.getMessage());
            return;
        }

        // 2) Find the whitespace separators
        Pair<List<Integer>, List<Integer>> sep = CharacterSeparator.findSeparationWeighted(path);
        System.out.println("ROWS: " + sep.getFirst());
        System.out.println("COLS: " + sep.getSecond());

        if (sep == null) {
            System.err.println("Error processing image.");
            return;
        }
        List<Integer> rowSep = sep.getFirst();
        List<Integer> colSep = sep.getSecond();

        // 3) Paint separators into a copy of the pixel matrix
        int[][] mat = before.getRGBMatrix();
        int H = mat.length, W = mat[0].length;
        final int RED  = 0xFFFF0000;  // opaque red
        final int BLUE = 0xFF0000FF;  // opaque blue

        // paint each separator row in red
        for (int r : rowSep) {
            if (r >= 0 && r < H) {
                for (int c = 0; c < W; c++) {
                    mat[r][c] = RED;
                }
            }
        }
        // paint each separator column in blue
        for (int c : colSep) {
            if (c >= 0 && c < W) {
                for (int r = 0; r < H; r++) {
                    mat[r][c] = BLUE;
                }
            }
        }

        // 4) Write out and display the result
        BitmapProcessor after;
        try {
            after = new BitmapProcessor(path);  // reload original
            after.updateRGBMatrix(mat);         // apply our colored seams
            after.writeToFile();                // writes to ex1-image.bmp.new.bmp
        } catch (Exception e) {
            System.err.println("Error writing modified image: " + e.getMessage());
            return;
        }

        // 5) Show before & after side by side
        BitmapProcessor.displayImages(before, after);
    }
}
