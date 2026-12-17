package crossword;

import java.awt.*;
import javax.swing.JPanel;
import crossword.Models.Puzzle;

public class GridPanel extends JPanel {

    private static final int CELL = 40, PAD = 24, GAP = 2;

    private Puzzle puzzle;
    private boolean showAnswers;

    public GridPanel() {
        setOpaque(false);
    }

    public void setPuzzle(Puzzle puzzle) {
        this.puzzle = puzzle;
        revalidate();
        repaint();
    }

    public void setShowAnswers(boolean showAnswers) {
        this.showAnswers = showAnswers;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        if (puzzle == null) return new Dimension(420, 320);
        return new Dimension(puzzle.cols * CELL + 2 * PAD, puzzle.rows * CELL + 2 * PAD);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (puzzle == null) {
            drawEmptyState(g);
        } else {
            drawGrid(g);
        }
        g.dispose();
    }

    private void drawEmptyState(Graphics2D g) {
        int cx = getWidth() / 2, cy = getHeight() / 2;
        int s = 18, gap = 5, size = 3 * s + 2 * gap;
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                boolean on = (r == 1) || (c == 1);       
                g.setColor(on ? Theme.PRIMARY_LINE : new Color(0xF1F3F9));
                g.fillRoundRect(cx - size / 2 + c * (s + gap), cy - 80 + r * (s + gap), s, s, 6, 6);
            }
        }
        drawCentered(g, "No crossword yet", Theme.HEADING.deriveFont(18f), Theme.TEXT, cx, cy + 5);
        drawCentered(g, "Add words on the left, then click Generate Crossword.", Theme.BASE, Theme.MUTED, cx, cy + 30);
    }

    private void drawCentered(Graphics2D g, String text, Font font, Color color, int cx, int y) {
        g.setFont(font);
        g.setColor(color);
        g.drawString(text, cx - g.getFontMetrics().stringWidth(text) / 2, y);
    }

    private void drawGrid(Graphics2D g) {
        int left = Math.max(PAD, (getWidth() - puzzle.cols * CELL) / 2);
        int top = Math.max(PAD, (getHeight() - puzzle.rows * CELL) / 2);
        Font numFont = Theme.BOLD.deriveFont(10f);
        Font letterFont = Theme.BOLD.deriveFont(20f);
        int s = CELL - GAP;
        for (int r = 0; r < puzzle.rows; r++) {
            for (int c = 0; c < puzzle.cols; c++) {
                if (!puzzle.isLetter(r, c)) continue;       
                int x = left + c * CELL + GAP / 2;
                int y = top + r * CELL + GAP / 2;
                g.setColor(Theme.PRIMARY_SOFT);
                g.fillRoundRect(x, y, s, s, 8, 8);
                g.setColor(Theme.PRIMARY_LINE);
                g.drawRoundRect(x, y, s - 1, s - 1, 8, 8);
                if (puzzle.numberAt(r, c) > 0) {
                    g.setFont(numFont);
                    g.setColor(Theme.PRIMARY);
                    g.drawString(String.valueOf(puzzle.numberAt(r, c)), x + 4, y + 12);
                }
                if (showAnswers) {
                    g.setFont(letterFont);
                    g.setColor(Theme.TEXT);
                    String letter = String.valueOf(puzzle.cells[r][c]);
                    g.drawString(letter, x + (s - g.getFontMetrics().stringWidth(letter)) / 2, y + s - 9);
                }
            }
        }
    }
}
