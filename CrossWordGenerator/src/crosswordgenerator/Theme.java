package crossword;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

public class Theme {

    // ---- Colours ----
    static final Color BG            = new Color(0xF4F6FA);   // window background
    static final Color CARD          = Color.WHITE;           // panels
    static final Color BORDER        = new Color(0xE2E6EE);   // thin outlines
    static final Color TEXT          = new Color(0x1F2937);   // main text
    static final Color MUTED         = new Color(0x6B7280);   // hints, status bar
    static final Color PRIMARY       = new Color(0x4F46E5);   // main buttons, clue numbers
    static final Color PRIMARY_DARK  = new Color(0x4338CA);   // button hover
    static final Color PRIMARY_SOFT  = new Color(0xEEF2FF);   // crossword cells, selected row
    static final Color PRIMARY_LINE  = new Color(0xC7D2FE);   // crossword cell outline

    static final Font BASE    = new Font("Segoe UI", Font.PLAIN, 13);
    static final Font SMALL   = BASE.deriveFont(12f);
    static final Font BOLD    = BASE.deriveFont(Font.BOLD);
    static final Font HEADING = BASE.deriveFont(Font.BOLD, 15f);
    static final Font TITLE   = BASE.deriveFont(Font.BOLD, 24f);

    static JButton primaryButton(String text)   { return new RoundedButton(text, true); }

    static JButton secondaryButton(String text) { return new RoundedButton(text, false); }

    static void styleField(JTextField f) {
        f.setFont(BASE);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)));
    }

    static void styleCheck(JCheckBox c) {
        c.setOpaque(false);
        c.setFont(BASE);
        c.setForeground(TEXT);
        c.setFocusPainted(false);
    }

    static class Card extends JPanel {
        Card(LayoutManager layout) {
            super(layout);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(CARD);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g.setColor(BORDER);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g.dispose();
        }
    }

    static class RoundedButton extends JButton {
        private final boolean primary;
        private boolean hover;

        RoundedButton(String text, boolean primary) {
            super(text);
            this.primary = primary;
            setFont(BOLD);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill, text;
            if (!isEnabled()) {
                fill = new Color(0xE5E7EB); text = new Color(0x9CA3AF);
            } else if (primary) {
                fill = hover ? PRIMARY_DARK : PRIMARY; text = Color.WHITE;
            } else {
                fill = hover ? PRIMARY_LINE : PRIMARY_SOFT; text = PRIMARY;
            }
            g.setColor(fill);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g.setColor(text);
            g.setFont(getFont());
            FontMetrics fm = g.getFontMetrics();
            g.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                    (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
        }
    }
}
