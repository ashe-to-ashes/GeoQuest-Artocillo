
package crossword;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import crossword.Models.Placement;
import crossword.Models.Puzzle;


public class Exporters {

    private static final int GRID_HEIGHT_PT = 380;

    private Exporters() { }

    static void writeDocx(Puzzle p, File file, boolean answerKey) throws IOException {
        StringBuilder d = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<w:document xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\"><w:body>");
        d.append(para("Crossword Puzzle", true, 40)).append(table(p, false)).append(para("", false, 22));

        docxClues(d, p);

        if (answerKey) {
            d.append("<w:p><w:r><w:br w:type=\"page\"/></w:r></w:p>")
                    .append(para("Answer Key", true, 40)).append(table(p, true));

            if (p.hasDefinitions()) {       
                d.append(para("Across", true, 28));
                for (Placement pl : p.across) d.append(para(pl.describeAnswer(), false, 22));
                d.append(para("Down", true, 28));
                for (Placement pl : p.down) d.append(para(pl.describeAnswer(), false, 22));
            }
        }

        d.append("<w:sectPr><w:pgSz w:w=\"11906\" w:h=\"16838\"/><w:pgMar w:top=\"1134\" w:right=\"1134\" "
                + "w:bottom=\"1134\" w:left=\"1134\" w:header=\"708\" w:footer=\"708\" w:gutter=\"0\"/></w:sectPr>"
                + "</w:body></w:document>");

        try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(file))) {
            entry(zip, "[Content_Types].xml", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                    + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
                    + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
                    + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
                    + "<Override PartName=\"/word/document.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml\"/>"
                    + "</Types>");
            entry(zip, "_rels/.rels", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                    + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                    + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"word/document.xml\"/>"
                    + "</Relationships>");
            entry(zip, "word/document.xml", d.toString());
        }
    }

    private static void docxClues(StringBuilder d, Puzzle p) {
        d.append(para("Across", true, 28));
        docxClueList(d, p.across);
        d.append(para("Down", true, 28));
        docxClueList(d, p.down);
    }

    private static void docxClueList(StringBuilder d, List<Placement> list) {
        for (Placement pl : list) {
            d.append(para(pl.describe(), false, 22));
            if (!pl.entry.definition.isEmpty())
                d.append(para("   Definition: " + pl.entry.definition, false, 20));
        }
    }

    private static void pdfClues(List<String> lines, List<Placement> list) {
        for (Placement pl : list) {
            wrap(lines, pl.describe());
            if (!pl.entry.definition.isEmpty())
                wrap(lines, "   Definition: " + pl.entry.definition);
        }
    }

    private static void entry(ZipOutputStream zip, String name, String content) throws IOException {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(content.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    private static String table(Puzzle p, boolean letters) {
        int cell = Math.min(640, Math.min(9600 / p.cols, GRID_HEIGHT_PT * 20 / p.rows)); 
        int numSize = Math.max(6, (int) (cell * 0.03));         
        int letterSize = Math.max(10, (int) (cell * 0.06));
        StringBuilder sb = new StringBuilder("<w:tbl><w:tblPr><w:tblW w:w=\"0\" w:type=\"auto\"/><w:jc w:val=\"center\"/><w:tblBorders>");
        for (String side : new String[]{"top", "left", "bottom", "right", "insideH", "insideV"})
            sb.append("<w:").append(side).append(" w:val=\"single\" w:sz=\"6\" w:space=\"0\" w:color=\"000000\"/>");
        sb.append("</w:tblBorders><w:tblLayout w:type=\"fixed\"/><w:tblCellMar><w:left w:w=\"15\" w:type=\"dxa\"/>"
                + "<w:right w:w=\"15\" w:type=\"dxa\"/></w:tblCellMar></w:tblPr><w:tblGrid>");
        for (int c = 0; c < p.cols; c++) sb.append("<w:gridCol w:w=\"").append(cell).append("\"/>");
        sb.append("</w:tblGrid>");
        for (int r = 0; r < p.rows; r++) {
            sb.append("<w:tr><w:trPr><w:trHeight w:val=\"").append(cell).append("\" w:hRule=\"exact\"/></w:trPr>");
            for (int c = 0; c < p.cols; c++) {
                sb.append("<w:tc><w:tcPr><w:tcW w:w=\"").append(cell).append("\" w:type=\"dxa\"/>")
                        .append(p.isLetter(r, c) ? "" : "<w:shd w:val=\"clear\" w:color=\"auto\" w:fill=\"000000\"/>")
                        .append("</w:tcPr><w:p><w:pPr><w:spacing w:before=\"0\" w:after=\"0\" w:line=\"240\" w:lineRule=\"auto\"/></w:pPr>");
                if (p.isLetter(r, c)) {
                    if (p.numberAt(r, c) > 0) sb.append(run(String.valueOf(p.numberAt(r, c)), false, numSize));
                    if (letters) sb.append(run(String.valueOf(p.cells[r][c]), true, letterSize));
                }
                sb.append("</w:p></w:tc>");
            }
            sb.append("</w:tr>");
        }
        return sb.append("</w:tbl>").toString();
    }

    private static String para(String text, boolean bold, int size) {
        return "<w:p>" + (text.isEmpty() ? "" : run(text, bold, size)) + "</w:p>";
    }

    private static String run(String text, boolean bold, int size) {
        return "<w:r><w:rPr>" + (bold ? "<w:b/>" : "") + "<w:sz w:val=\"" + size + "\"/></w:rPr>"
                + "<w:t xml:space=\"preserve\">" + text.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;") + "</w:t></w:r>";
    }


    private static final int W = 595, H = 842, M = 50;

    static void writePdf(Puzzle p, File file, boolean answerKey) throws IOException {
        List<String> pages = new ArrayList<>();

        StringBuilder page = new StringBuilder();
        text(page, "F2", 22, M, H - 60, "Crossword Puzzle");
        double bottom = grid(page, p, false);
        List<String> lines = new ArrayList<>();
        lines.add("#Across");
        pdfClues(lines, p.across);

        lines.add("");
        lines.add("#Down");
        pdfClues(lines, p.down);

        paginate(pages, lines, page, (int) bottom - 30);

        if (answerKey) {
            page = new StringBuilder();
            text(page, "F2", 22, M, H - 60, "Answer Key");
            bottom = grid(page, p, true);
            List<String> defs = new ArrayList<>();
            if (p.hasDefinitions()) {
                defs.add("#Definitions - Across");
                for (Placement pl : p.across) wrap(defs, pl.describeAnswer());
                defs.add("");
                defs.add("#Definitions - Down");
                for (Placement pl : p.down) wrap(defs, pl.describeAnswer());
            }
            paginate(pages, defs, page, (int) bottom - 30);
        }
        try (FileOutputStream out = new FileOutputStream(file)) { out.write(build(pages)); }
    }

    private static void paginate(List<String> pages, List<String> lines, StringBuilder page, int y) {
        for (String line : lines) {
            if (y < M) { pages.add(page.toString()); page = new StringBuilder(); y = H - 60; }
            boolean head = line.startsWith("#");
            text(page, head ? "F2" : "F1", head ? 16 : 11, M, y, head ? line.substring(1) : line);
            y -= head ? 22 : 15;
        }
        pages.add(page.toString());
    }

    private static double grid(StringBuilder sb, Puzzle p, boolean letters) {
        int top = H - 90;
        double cell = Math.min(32.0, Math.min((W - 2.0 * M) / p.cols, (double) GRID_HEIGHT_PT / p.rows));
        double left = (W - cell * p.cols) / 2.0;
        sb.append("0.8 w\n");
        for (int r = 0; r < p.rows; r++)
            for (int c = 0; c < p.cols; c++) {
                double x = left + c * cell, y = top - (r + 1) * cell;
                sb.append(String.format(Locale.US, "0 g %.2f %.2f %.2f %.2f re %s\n", x, y, cell, cell,
                        p.isLetter(r, c) ? "S" : "f"));
                if (!p.isLetter(r, c)) continue;
                if (p.numberAt(r, c) > 0)
                    text(sb, "F1", cell * 0.30, x + 1.5, y + cell * 0.7 - 0.5, String.valueOf(p.numberAt(r, c)));
                if (letters)
                    text(sb, "F2", cell * 0.6, x + cell * 0.5 - cell * 0.6 * 0.33, y + cell * 0.22,
                            String.valueOf(p.cells[r][c]));
            }
        return top - p.rows * cell;
    }

    private static void text(StringBuilder sb, String font, double size, double x, double y, String s) {
        StringBuilder e = new StringBuilder();
        for (char ch : s.toCharArray()) {
            if (ch < 32 || ch > 126) ch = '?';
            if (ch == '(' || ch == ')' || ch == '\\') e.append('\\');
            e.append(ch);
        }
        sb.append(String.format(Locale.US, "BT 0 g /%s %.2f Tf %.2f %.2f Td (%s) Tj ET\n", font, size, x, y, e));
    }

    private static void wrap(List<String> out, String s) {
        String prefix = "";
        while (s.length() > 95) {
            int cut = s.lastIndexOf(' ', 95);
            if (cut <= 0) cut = 95;
            out.add(prefix + s.substring(0, cut));
            s = s.substring(cut).trim();
            prefix = "     ";
        }
        out.add(prefix + s);
    }

    private static byte[] build(List<String> pages) throws IOException {
        int n = pages.size(), total = 4 + n * 2;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int[] off = new int[total + 1];
        put(out, "%PDF-1.4\n");
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < n; i++) kids.append(5 + 2 * i).append(" 0 R ");
        String[] fixed = {
            "<< /Type /Catalog /Pages 2 0 R >>",
            "<< /Type /Pages /Kids [" + kids + "] /Count " + n + " >>",
            "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>",
            "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>"};
        for (int i = 0; i < 4; i++) { off[i + 1] = out.size(); put(out, (i + 1) + " 0 obj\n" + fixed[i] + "\nendobj\n"); }
        for (int i = 0; i < n; i++) {
            int po = 5 + 2 * i, co = 6 + 2 * i;
            byte[] content = pages.get(i).getBytes(StandardCharsets.ISO_8859_1);
            off[po] = out.size();
            put(out, po + " 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + W + " " + H
                    + "] /Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents " + co + " 0 R >>\nendobj\n");
            off[co] = out.size();
            put(out, co + " 0 obj\n<< /Length " + content.length + " >>\nstream\n");
            out.write(content);
            put(out, "\nendstream\nendobj\n");
        }
        int xref = out.size();
        put(out, "xref\n0 " + (total + 1) + "\n0000000000 65535 f \n");
        for (int i = 1; i <= total; i++) put(out, String.format(Locale.US, "%010d 00000 n \n", off[i]));
        put(out, "trailer\n<< /Size " + (total + 1) + " /Root 1 0 R >>\nstartxref\n" + xref + "\n%%EOF\n");
        return out.toByteArray();
    }

    private static void put(ByteArrayOutputStream out, String s) throws IOException {
        out.write(s.getBytes(StandardCharsets.ISO_8859_1));
    }
}

