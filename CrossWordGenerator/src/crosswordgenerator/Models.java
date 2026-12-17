package crossword;

import java.util.*;


public class Models {

    static class WordEntry {
        final String word, definition; 

        WordEntry(String word) { this(word, ""); }

        WordEntry(String word, String definition) {
            this.word = word; this.definition = definition;
        }

        WordEntry withDefinition(String def) {
            String d = def == null ? "" : def.trim();
            if (d.length() > 300)
                throw new IllegalArgumentException("The definition is too long (maximum 300 characters).");
            return new WordEntry(word, d);
        }

        static WordEntry parse(String input) {
            if (input == null || input.trim().isEmpty())
                throw new IllegalArgumentException("Please type a word first.");
            String raw = input;
            String w = raw.replaceAll("\\s+", "").toUpperCase();
            if (w.isEmpty())
                throw new IllegalArgumentException("The word is empty.");
            if (!w.matches("[A-Z]+"))
                throw new IllegalArgumentException("\"" + raw.trim() + "\" contains invalid characters.\n"
                        + "Words may only contain the letters A-Z (spaces are removed).");
            if (w.length() < 2 || w.length() > 25)
                throw new IllegalArgumentException("A word must be between 2 and 25 letters long.");
            return new WordEntry(w);
        }

        int length() { return word.length(); }

        @Override public String toString() { return word; }
    }

    static class Placement {
        final WordEntry entry;
        final int row, col;
        final boolean horizontal;
        int number;

        Placement(WordEntry entry, int row, int col, boolean horizontal) {
            this.entry = entry; this.row = row; this.col = col; this.horizontal = horizontal;
        }

        String describe() {
            return number + ". (" + entry.length() + ")";
        }

        String describeAnswer() {
            return number + ". " + entry.word + (entry.definition.isEmpty() ? "" : " - " + entry.definition);
        }
    }

    static class Puzzle {
        final char[][] cells;
        final int rows, cols;
        final List<Placement> placements, across = new ArrayList<>(), down = new ArrayList<>();
        final List<WordEntry> unplaced;
        private final Map<Integer, Integer> numberAt = new HashMap<>();

        Puzzle(char[][] cells, List<Placement> placements, List<WordEntry> unplaced) {
            this.cells = cells; this.rows = cells.length; this.cols = cells[0].length;
            this.placements = placements; this.unplaced = unplaced;
            placements.sort(Comparator.comparingInt((Placement p) -> p.row).thenComparingInt(p -> p.col));
            int next = 0;
            for (Placement p : placements) {
                int key = p.row * cols + p.col;
                if (!numberAt.containsKey(key)) numberAt.put(key, ++next);
                p.number = numberAt.get(key);
                (p.horizontal ? across : down).add(p);
            }
        }

        boolean isLetter(int r, int c) { return cells[r][c] != 0; }

        boolean hasDefinitions() {
            for (Placement p : placements) if (!p.entry.definition.isEmpty()) return true;
            return false;
        }

        int numberAt(int r, int c) { return numberAt.getOrDefault(r * cols + c, 0); }
    }
}
