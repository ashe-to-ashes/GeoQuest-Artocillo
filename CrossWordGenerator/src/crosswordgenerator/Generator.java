package crossword;

import java.util.*;
import crossword.Models.Placement;
import crossword.Models.Puzzle;
import crossword.Models.WordEntry;

public class Generator {

    private final Random random = new Random();

    Puzzle generate(List<WordEntry> entries) {
        if (entries.size() < 2) throw new IllegalArgumentException("Please enter at least 2 words.");
        int total = 0, longest = 0;
        for (WordEntry e : entries) { total += e.length(); longest = Math.max(longest, e.length()); }
        int size = Math.max(2 * longest + 1, Math.min(total, 80));

        Puzzle best = null;
        long bestScore = Long.MIN_VALUE;
        for (int i = 0; i < 80; i++) {
            List<WordEntry> order = new ArrayList<>(entries);
            if (i % 2 == 0) Collections.shuffle(order, random);
            order.sort(Comparator.comparingInt(WordEntry::length).reversed());
            if (i % 2 == 0) Collections.swap(order, 0, random.nextInt(Math.min(3, order.size())));
            Puzzle p = attempt(order, size);
            long score = p.placements.size() * 1_000_000L - p.rows * p.cols
                    - 2L * Math.abs(p.rows - p.cols);
            if (score > bestScore) { bestScore = score; best = p; }
        }
        return best;
    }

    private Puzzle attempt(List<WordEntry> order, int size) {
        Board board = new Board(size);
        List<WordEntry> remaining = new ArrayList<>(order);
        WordEntry first = remaining.remove(0);
        board.place(new Placement(first, size / 2, (size - first.length()) / 2, true));
        boolean progress = true;
        while (progress && !remaining.isEmpty()) {
            progress = false;
            for (Iterator<WordEntry> it = remaining.iterator(); it.hasNext(); ) {
                Placement best = findBest(board, it.next());
                if (best != null) { board.place(best); it.remove(); progress = true; }
            }
        }
        return board.toPuzzle(remaining);
    }

    private Placement findBest(Board board, WordEntry entry) {
        String w = entry.word;
        Placement best = null;
        int bestScore = -1;
        for (Placement p : board.placed) {
            String pw = p.entry.word;
            for (int i = 0; i < w.length(); i++) {
                for (int j = 0; j < pw.length(); j++) {
                    if (w.charAt(i) != pw.charAt(j)) continue;
                    boolean h = !p.horizontal;
                    int row = h ? p.row + j : p.row - i, col = h ? p.col - i : p.col + j;
                    int crossings = board.check(w, row, col, h);
                    int s = crossings * 100 + random.nextInt(10);
                    if (crossings > 0 && s > bestScore) { bestScore = s; best = new Placement(entry, row, col, h); }
                }
            }
        }
        return best;
    }

    static class Board {
        final int n;
        final char[][] g;
        final boolean[][] usedAcross, usedDown;
        final List<Placement> placed = new ArrayList<>();

        Board(int n) {
            this.n = n; g = new char[n][n]; usedAcross = new boolean[n][n]; usedDown = new boolean[n][n];
        }

        boolean inside(int r, int c) { return r >= 0 && c >= 0 && r < n && c < n; }

        boolean empty(int r, int c) { return !inside(r, c) || g[r][c] == 0; }

        int check(String w, int r, int c, boolean h) {
            int dr = h ? 0 : 1, dc = h ? 1 : 0, len = w.length();
            if (!inside(r, c) || !inside(r + dr * (len - 1), c + dc * (len - 1))) return -1;
            if (!empty(r - dr, c - dc) || !empty(r + dr * len, c + dc * len)) return -1;
            int crossings = 0;
            for (int i = 0; i < len; i++) {
                int rr = r + dr * i, cc = c + dc * i;
                if (g[rr][cc] != 0) {
                    if (g[rr][cc] != w.charAt(i) || (h ? usedAcross : usedDown)[rr][cc]) return -1;
                    crossings++;
                } else if (!(h ? empty(rr - 1, cc) && empty(rr + 1, cc) : empty(rr, cc - 1) && empty(rr, cc + 1))) {
                    return -1;
                }
            }
            return crossings;
        }

        void place(Placement p) {
            int dr = p.horizontal ? 0 : 1, dc = p.horizontal ? 1 : 0;
            for (int i = 0; i < p.entry.length(); i++) {
                int rr = p.row + dr * i, cc = p.col + dc * i;
                g[rr][cc] = p.entry.word.charAt(i);
                (p.horizontal ? usedAcross : usedDown)[rr][cc] = true;
            }
            placed.add(p);
        }

        Puzzle toPuzzle(List<WordEntry> unplaced) {
            int minR = n, minC = n, maxR = -1, maxC = -1;
            for (int r = 0; r < n; r++)
                for (int c = 0; c < n; c++)
                    if (g[r][c] != 0) {
                        minR = Math.min(minR, r); maxR = Math.max(maxR, r);
                        minC = Math.min(minC, c); maxC = Math.max(maxC, c);
                    }
            char[][] cells = new char[maxR - minR + 1][maxC - minC + 1];
            for (int r = minR; r <= maxR; r++)
                for (int c = minC; c <= maxC; c++) cells[r - minR][c - minC] = g[r][c];
            List<Placement> shifted = new ArrayList<>();
            for (Placement p : placed) shifted.add(new Placement(p.entry, p.row - minR, p.col - minC, p.horizontal));
            return new Puzzle(cells, shifted, new ArrayList<>(unplaced));
        }
    }
}