package crossword;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.event.ListDataEvent;
import javax.swing.event.ListDataListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import crossword.Models.Placement;
import crossword.Models.Puzzle;
import crossword.Models.WordEntry;

public class CrosswordApp extends JFrame {

    interface Exporter { void export(Puzzle p, File f, boolean answerKey) throws IOException; }


    private final DefaultListModel<WordEntry> wordModel = new DefaultListModel<>();
    private final JList<WordEntry> wordList = new JList<>(wordModel);
    private final JTextField wordField = new JTextField(18);
    private final GridPanel gridPanel = new GridPanel();
    private final JTextArea clueArea = new JTextArea();
    private final JCheckBox showAnswers = new JCheckBox("Show answers");
    private final JCheckBox answerKey = new JCheckBox("Include answer key & definitions", true);
    private final JLabel status = new JLabel(" ");
    private final JLabel wordCount = new JLabel("Words");
    private final JCheckBox useDefinitions = new JCheckBox("Add a definition for each word");
    private final JTextField definitionField = new JTextField();
    private final JComboBox<String> formatBox = new JComboBox<>(new String[]{"Word (.docx)", "PDF (.pdf)"});
    private final Exporter[] exporters = {Exporters::writeDocx, Exporters::writePdf};
    private final String[] extensions = {"docx", "pdf"};
    private final String[] descriptions = {"Word document (*.docx)", "PDF document (*.pdf)"};
    private final Generator generator = new Generator();
    private final JButton regenerateBtn = Theme.secondaryButton("Regenerate (new layout)");
    private final JButton generateBtn = Theme.primaryButton("Generate Crossword");
    private final String username;
    private Puzzle puzzle;
    private String generatedWords;  

    public CrosswordApp(String username) {
        super("Crossword Generator");
        this.username = username;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout(0, 12));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(16, 18, 12, 18));

        add(buildHeader(), BorderLayout.NORTH);
        JPanel main = new JPanel(new BorderLayout(14, 0));
        main.setOpaque(false);
        main.add(buildInputPanel(), BorderLayout.WEST);
        main.add(buildGridCard(), BorderLayout.CENTER);
        main.add(buildRightPanel(), BorderLayout.EAST);
        add(main, BorderLayout.CENTER);

        status.setText("Ready. Add at least 2 words to begin.");
        status.setFont(Theme.SMALL);
        status.setForeground(Theme.MUTED);
        status.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 0));
        add(status, BorderLayout.SOUTH);

        wordModel.addListDataListener(new ListDataListener() {
            @Override public void intervalAdded(ListDataEvent e) { updateWordCount(); }
            @Override public void intervalRemoved(ListDataEvent e) { updateWordCount(); }
            @Override public void contentsChanged(ListDataEvent e) { updateWordCount(); }
        });
        updateWordCount();

        setSize(1180, 720);
        setMinimumSize(new Dimension(980, 620));
        setLocationRelativeTo(null);
    }

    private void updateWordCount() {
        wordCount.setText("Words (" + wordModel.size() + ")");
        updateButtons();
    }

    private void updateButtons() {
        generateBtn.setEnabled(puzzle == null || !wordsSignature().equals(generatedWords));
        regenerateBtn.setEnabled(puzzle != null);
    }

    private String wordsSignature() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < wordModel.size(); i++) {
            WordEntry w = wordModel.get(i);
            sb.append(w.word).append('|').append(w.definition).append('\n');
        }
        return sb.toString();
    }

    private JPanel buildHeader() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        JLabel title = new JLabel("Crossword Generator");
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel subtitle = new JLabel("Signed in as " + username + ".  Add your words, generate a grid, then export it to Word or PDF.");
        subtitle.setFont(Theme.BASE);
        subtitle.setForeground(Theme.MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(title);
        p.add(Box.createVerticalStrut(2));
        p.add(subtitle);
        return p;
    }

    private JPanel buildInputPanel() {
        Theme.Card card = new Theme.Card(new BorderLayout(0, 10));
        card.setPreferredSize(new Dimension(320, 0));

        wordCount.setFont(Theme.HEADING);
        wordCount.setForeground(Theme.TEXT);
        wordCount.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel hint = new JLabel("<html>Type <b>a<b> <b>word</b> and press Enter or Add</html>");
        hint.setFont(Theme.SMALL);
        hint.setForeground(Theme.MUTED);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        Theme.styleField(wordField);
        JButton add = Theme.primaryButton("Add");
        JPanel inputRow = new JPanel(new BorderLayout(8, 0));
        inputRow.setOpaque(false);
        inputRow.add(wordField, BorderLayout.CENTER);
        inputRow.add(add, BorderLayout.EAST);
        inputRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        top.add(wordCount);
        top.add(Box.createVerticalStrut(2));
        top.add(hint);
        top.add(Box.createVerticalStrut(8));
        top.add(inputRow);

        Theme.styleCheck(useDefinitions);
        useDefinitions.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel defLabel = new JLabel("Definition");
        defLabel.setFont(Theme.SMALL);
        defLabel.setForeground(Theme.MUTED);
        defLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        Theme.styleField(definitionField);
        definitionField.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel defPanel = new JPanel();
        defPanel.setLayout(new BoxLayout(defPanel, BoxLayout.Y_AXIS));
        defPanel.setOpaque(false);
        defPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        defPanel.add(defLabel);
        defPanel.add(Box.createVerticalStrut(4));
        defPanel.add(definitionField);
        defPanel.setVisible(false);                
        top.add(Box.createVerticalStrut(6));
        top.add(useDefinitions);
        top.add(Box.createVerticalStrut(4));
        top.add(defPanel);
        card.add(top, BorderLayout.NORTH);
        useDefinitions.addActionListener(e -> {
            defPanel.setVisible(useDefinitions.isSelected());
            card.revalidate();
            card.repaint();
        });
        definitionField.addActionListener(e -> addWord());

        wordList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        wordList.setCellRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                                    boolean selected, boolean focus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, selected, false);
                WordEntry w = (WordEntry) value;
                String def = w.definition.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
                l.setText("<html><body style='width: 200px'><b>" + w.word + "</b>"
                        + (def.isEmpty() ? "" : "<br><font color='#4F46E5'><i>Definition: " + def + "</i></font>")
                        + "</body></html>");
                l.setFont(Theme.BASE);
                l.setForeground(Theme.TEXT);
                l.setBackground(selected ? Theme.PRIMARY_SOFT : Color.WHITE);
                l.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
                return l;
            }
        });
        JScrollPane listScroll = new JScrollPane(wordList);
        listScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        listScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        card.add(listScroll, BorderLayout.CENTER);

        JButton remove = Theme.secondaryButton("Remove selected");
        JButton clear = Theme.secondaryButton("Clear all");
        regenerateBtn.setEnabled(false);  
        JPanel row = new JPanel(new GridLayout(1, 2, 8, 0));
        row.setOpaque(false);
        row.add(remove);
        row.add(clear);
        JPanel bottom = new JPanel(new GridLayout(3, 1, 0, 8));
        bottom.setOpaque(false);
        bottom.add(row);
        bottom.add(generateBtn);
        bottom.add(regenerateBtn);
        card.add(bottom, BorderLayout.SOUTH);

        add.addActionListener(e -> addWord());
        wordField.addActionListener(e -> addWord());
        remove.addActionListener(e -> removeSelected());
        clear.addActionListener(e -> { wordModel.clear(); status.setText("Word list cleared."); });
        generateBtn.addActionListener(e -> generate());
        regenerateBtn.addActionListener(e -> regenerate());
        return card;
    }

    private JPanel buildGridCard() {
        Theme.Card card = new Theme.Card(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JScrollPane scroll = new JScrollPane(gridPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildRightPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(320, 0));

        Theme.Card cluesCard = new Theme.Card(new BorderLayout(0, 8));
        JLabel clueTitle = new JLabel("Clues");
        clueTitle.setFont(Theme.HEADING);
        clueTitle.setForeground(Theme.TEXT);
        clueArea.setEditable(false);
        clueArea.setLineWrap(true);
        clueArea.setWrapStyleWord(true);
        clueArea.setFont(Theme.BASE);
        clueArea.setForeground(Theme.TEXT);
        clueArea.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JScrollPane clueScroll = new JScrollPane(clueArea);
        clueScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        cluesCard.add(clueTitle, BorderLayout.NORTH);
        cluesCard.add(clueScroll, BorderLayout.CENTER);
        panel.add(cluesCard, BorderLayout.CENTER);

        Theme.Card exportCard = new Theme.Card(new BorderLayout(0, 10));
        JLabel exportTitle = new JLabel("View & Export");
        exportTitle.setFont(Theme.HEADING);
        exportTitle.setForeground(Theme.TEXT);
        Theme.styleCheck(showAnswers);
        Theme.styleCheck(answerKey);
        JLabel formatLabel = new JLabel("Format");
        formatLabel.setFont(Theme.BASE);
        formatLabel.setForeground(Theme.TEXT);
        formatBox.setFont(Theme.BASE);
        JPanel formatRow = new JPanel(new BorderLayout(10, 0));
        formatRow.setOpaque(false);
        formatRow.add(formatLabel, BorderLayout.WEST);
        formatRow.add(formatBox, BorderLayout.CENTER);

        JPanel options = new JPanel();
        options.setLayout(new BoxLayout(options, BoxLayout.Y_AXIS));
        options.setOpaque(false);
        showAnswers.setAlignmentX(Component.LEFT_ALIGNMENT);
        formatRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        answerKey.setAlignmentX(Component.LEFT_ALIGNMENT);
        options.add(showAnswers);
        options.add(Box.createVerticalStrut(8));
        options.add(formatRow);
        options.add(Box.createVerticalStrut(8));
        options.add(answerKey);

        JButton exportBtn = Theme.primaryButton("Export...");
        exportCard.add(exportTitle, BorderLayout.NORTH);
        exportCard.add(options, BorderLayout.CENTER);
        exportCard.add(exportBtn, BorderLayout.SOUTH);
        panel.add(exportCard, BorderLayout.SOUTH);

        showAnswers.addActionListener(e -> gridPanel.setShowAnswers(showAnswers.isSelected()));
        exportBtn.addActionListener(e -> exportPuzzle());
        return panel;
    }

    private void addWord() {
        try {
            WordEntry entry = WordEntry.parse(wordField.getText());
            if (useDefinitions.isSelected()) entry = entry.withDefinition(definitionField.getText());
            for (int i = 0; i < wordModel.size(); i++)
                if (wordModel.get(i).word.equals(entry.word))
                    throw new IllegalArgumentException("\"" + entry.word + "\" is already in the list.");
            wordModel.addElement(entry);
            wordField.setText("");
            definitionField.setText("");
            status.setText(wordModel.size() + " word(s) in the list.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot add word", JOptionPane.WARNING_MESSAGE);
        }
        wordField.requestFocusInWindow();
    }

    private void removeSelected() {
        int[] idx = wordList.getSelectedIndices();
        if (idx.length == 0) {
            JOptionPane.showMessageDialog(this, "Select one or more words to remove.", "Nothing selected",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        for (int i = idx.length - 1; i >= 0; i--) wordModel.remove(idx[i]);
        status.setText(wordModel.size() + " word(s) in the list.");
    }

    /** Makes the first crossword for a word list. It cannot re-make the same list: that is Regenerate. */
    private void generate() {
        if (puzzle != null && wordsSignature().equals(generatedWords)) {
            JOptionPane.showMessageDialog(this, "This crossword is already generated.\n"
                    + "Click Regenerate for a new layout, or change the word list to generate again.",
                    "Already generated", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        createPuzzle(false);
    }

    /** Same words, new layout. */
    private void regenerate() { createPuzzle(true); }

    /** Builds a crossword from the word list. When differentLayout is true it retries until the layout changes. */
    private void createPuzzle(boolean differentLayout) {
        List<WordEntry> entries = new ArrayList<>();
        for (int i = 0; i < wordModel.size(); i++) entries.add(wordModel.get(i));
        String old = puzzle == null ? null : signature(puzzle);
        Puzzle result;
        try {
            result = generator.generate(entries);
            for (int i = 0; differentLayout && old != null && i < 15 && signature(result).equals(old); i++) {
                result = generator.generate(entries);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot generate", JOptionPane.WARNING_MESSAGE);
            return;
        }
        boolean unchanged = differentLayout && old != null && signature(result).equals(old);
        puzzle = result;
        generatedWords = wordsSignature();
        updateButtons();
        gridPanel.setPuzzle(puzzle);
        gridPanel.setShowAnswers(showAnswers.isSelected());
        StringBuilder sb = new StringBuilder("ACROSS\n");
        appendClues(sb, puzzle.across);
        sb.append("\nDOWN\n");
        appendClues(sb, puzzle.down);
        clueArea.setText(sb.toString());
        clueArea.setCaretPosition(0);
        status.setText((differentLayout ? "Regenerated. " : "") + "Placed " + puzzle.placements.size() + " of "
                + entries.size() + " words. Grid: " + puzzle.rows + " x " + puzzle.cols + "."
                + (unchanged ? " No different layout was found for these words." : ""));
        if (!puzzle.unplaced.isEmpty()) {
            StringBuilder msg = new StringBuilder("These words could not be placed (no shared letters with the grid):\n");
            for (WordEntry w : puzzle.unplaced) msg.append("  - ").append(w.word).append('\n');
            msg.append("\nTry clicking Regenerate, or add words that share letters with them.");
            JOptionPane.showMessageDialog(this, msg.toString(), "Some words not placed", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void appendClues(StringBuilder sb, List<Placement> list) {
        for (Placement pl : list) {
            sb.append(pl.describe()).append('\n');
            if (!pl.entry.definition.isEmpty())
                sb.append("   Definition: ").append(pl.entry.definition).append('\n');
        }
    }

    private String signature(Puzzle p) {
        StringBuilder sb = new StringBuilder();
        for (Placement pl : p.placements) {
            sb.append(pl.entry.word).append(pl.row).append(',').append(pl.col).append(pl.horizontal ? 'H' : 'V').append(';');
        }
        return sb.toString();
    }

    private void exportPuzzle() {
        if (puzzle == null) {
            JOptionPane.showMessageDialog(this, "Generate a crossword first.", "Nothing to export",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int f = formatBox.getSelectedIndex();
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("crossword." + extensions[f]));
        chooser.setFileFilter(new FileNameExtensionFilter(descriptions[f], extensions[f]));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith("." + extensions[f]))
            file = new File(file.getParentFile(), file.getName() + "." + extensions[f]);
        if (file.exists() && JOptionPane.showConfirmDialog(this, file.getName() + " already exists. Replace it?",
                "Confirm overwrite", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            exporters[f].export(puzzle, file, answerKey.isSelected());
            status.setText("Saved: " + file.getAbsolutePath());
            JOptionPane.showMessageDialog(this, "Saved to:\n" + file.getAbsolutePath(), "Export complete",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not save the file. Is it open in another program, or is the folder read-only?\n\n"
                    + ex.getMessage(), "Export failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) { }
        SwingUtilities.invokeLater(() -> {
            LoginDialog login = new LoginDialog(null);
            login.setVisible(true);                       // blocks until the user logs in or closes it
            if (login.getUser() == null) System.exit(0);
            new CrosswordApp(login.getUser()).setVisible(true);
        });
    }
}
