import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * ScrapeLang Docs Viewer
 *
 * Lädt /ScrapeLang-Gesamtdokumentation-v7.0.md aus dem Classpath.
 * Alternativ wird ./resources/ScrapeLang-Gesamtdokumentation-v7.0.md gelesen.
 *
 * Start:
 *   javac -encoding UTF-8 ScrapeLangDocsViewer.java
 *   java ScrapeLangDocsViewer
 */
public class Main extends JFrame {
    private static final String DOC_RESOURCE = "All.md";
    private static final String DOC_FILE = "All.md";

    private final JTextField scratchSearch = new JTextField();
    private final JTextField meaningSearch = new JTextField();
    private final JTextField scrapeSearch = new JTextField();
    private final DefaultListModel<DocSection> resultModel = new DefaultListModel<>();
    private final JList<DocSection> resultList = new JList<>(resultModel);
    private final JEditorPane viewer = new JEditorPane();
    private final JLabel status = new JLabel("Dokumentation wird geladen …");
    private final List<DocSection> sections = new ArrayList<>();
    private String markdown = "";

    public Main() {
        super("ScrapeLang – Dokumentations-Viewer");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 680));
        setSize(1280, 820);
        setLocationRelativeTo(null);
        buildUi();
        loadDocumentation();
        installSearchListeners();
        runSearch();
    }

    private void buildUi() {
        setLayout(new BorderLayout(10, 10));

        JPanel searchPanel = new JPanel(new GridBagLayout());
        searchPanel.setBorder(new EmptyBorder(12, 14, 8, 14));
        searchPanel.setBackground(new Color(245, 247, 250));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 5, 3, 5);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        addSearchRow(searchPanel, c, 0, "Scratch-Begriff / Block", scratchSearch,
                "z. B. Wenn grüne Flagge angeklickt wird, sage Hallo");
        addSearchRow(searchPanel, c, 1, "Umschreibung / Bedeutung", meaningSearch,
                "z. B. Figur soll sich bewegen und danach etwas sagen");
        addSearchRow(searchPanel, c, 2, "ScrapeLang-Syntax", scrapeSearch,
                "z. B. onFlagClicked, move(10), say(...)");

        JButton clear = new JButton("Leeren");
        clear.addActionListener(e -> {
            scratchSearch.setText("");
            meaningSearch.setText("");
            scrapeSearch.setText("");
            runSearch();
        });
        c.gridx = 2; c.gridy = 3; c.weightx = 0;
        searchPanel.add(clear, c);

        JLabel hint = new JLabel("Du kannst eines oder mehrere Felder ausfüllen. Treffer werden nach Relevanz sortiert.");
        hint.setForeground(new Color(85, 95, 110));
        c.gridx = 0; c.gridy = 3; c.gridwidth = 2; c.weightx = 1;
        searchPanel.add(hint, c);

        add(searchPanel, BorderLayout.NORTH);

        resultList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultList.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        resultList.setFixedCellHeight(34);
        resultList.setBorder(new EmptyBorder(6, 6, 6, 6));
        resultList.setCellRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean selected, boolean focus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, selected, focus);
                if (value instanceof DocSection) {
                    DocSection s = (DocSection) value;
                    label.setText(s.title);
                    label.setToolTipText(s.preview());
                    label.setBorder(new EmptyBorder(4, 8, 4, 8));
                }
                return label;
            }
        });
        resultList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showSelectedSection();
        });

        viewer.setEditable(false);
        viewer.setContentType("text/html");
        viewer.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
        viewer.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        viewer.setBackground(Color.WHITE);
        viewer.setBorder(new EmptyBorder(18, 22, 18, 22));

        JScrollPane left = new JScrollPane(resultList);
        left.setPreferredSize(new Dimension(310, 500));
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, new JScrollPane(viewer));
        split.setResizeWeight(0.27);
        split.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 12));
        add(split, BorderLayout.CENTER);

        status.setBorder(new EmptyBorder(4, 14, 8, 14));
        status.setForeground(new Color(80, 90, 105));
        add(status, BorderLayout.SOUTH);
    }

    private void addSearchRow(JPanel panel, GridBagConstraints c, int row, String label,
                              JTextField field, String placeholder) {
        c.gridx = 0; c.gridy = row; c.weightx = 0; c.gridwidth = 1;
        JLabel l = new JLabel(label);
        l.setFont(l.getFont().deriveFont(Font.BOLD));
        panel.add(l, c);
        c.gridx = 1; c.weightx = 1; c.gridwidth = 2;
        field.setToolTipText(placeholder);
        field.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        panel.add(field, c);
    }

    private void loadDocumentation() {
        try (InputStream in = getClass().getResourceAsStream(DOC_RESOURCE)) {
            if (in != null) {
                markdown = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            } else {
                File file = new File(DOC_FILE);
                if (!file.isFile()) {
                    throw new FileNotFoundException("Weder Classpath-Ressource " + DOC_RESOURCE
                            + " noch Datei " + file.getAbsolutePath() + " gefunden.");
                }
                markdown = java.nio.file.Files.readString(file.toPath(), StandardCharsets.UTF_8);
            }
            parseSections();
            status.setText("Dokumentation geladen · " + sections.size() + " Abschnitte · "
                    + markdown.length() + " Zeichen");
        } catch (Exception ex) {
            status.setText("Fehler beim Laden der Dokumentation.");
            viewer.setText(html("<h2>Dokumentation nicht gefunden</h2><p>" + escape(ex.getMessage())
                    + "</p><p>Lege die Datei unter <code>src/main/resources/"
                    + new File(DOC_RESOURCE).getName() + "</code> ab.</p>"));
        }
    }

    private void parseSections() {
        sections.clear();
        String[] lines = markdown.split("\\R", -1);
        StringBuilder body = new StringBuilder();
        String title = "Dokumentation";
        int level = 1;
        for (String line : lines) {
            Matcher m = Pattern.compile("^(#{1,6})\\s+(.+?)\\s*$").matcher(line);
            if (m.matches()) {
                if (body.length() > 0) {
                    sections.add(new DocSection(title, level, body.toString()));
                    body.setLength(0);
                }
                level = m.group(1).length();
                title = m.group(2).trim();
                body.append(line).append('\n');
            } else {
                body.append(line).append('\n');
            }
        }
        if (body.length() > 0) sections.add(new DocSection(title, level, body.toString()));
        if (sections.isEmpty()) sections.add(new DocSection("Gesamtdokumentation", 1, markdown));
    }

    private void installSearchListeners() {
        DocumentListener listener = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { runSearch(); }
            public void removeUpdate(DocumentEvent e) { runSearch(); }
            public void changedUpdate(DocumentEvent e) { runSearch(); }
        };
        scratchSearch.getDocument().addDocumentListener(listener);
        meaningSearch.getDocument().addDocumentListener(listener);
        scrapeSearch.getDocument().addDocumentListener(listener);
    }

    private void runSearch() {
        if (sections.isEmpty()) return;
        String scratch = normalize(scratchSearch.getText());
        String meaning = normalize(meaningSearch.getText());
        String scrape = normalize(scrapeSearch.getText());
        if (scratch.isBlank() && meaning.isBlank() && scrape.isBlank()) {
            resultModel.clear();
            for (DocSection s : sections) resultModel.addElement(s);
            status.setText("Alle " + sections.size() + " Dokumentationsabschnitte");
            if (!sections.isEmpty() && resultList.getSelectedIndex() < 0) resultList.setSelectedIndex(0);
            return;
        }

        List<ScoredSection> scored = new ArrayList<>();
        for (DocSection s : sections) {
            String title = normalize(s.title);
            String content = normalize(s.text);
            int score = scoreQuery(scratch, title, content, 5)
                      + scoreQuery(meaning, title, content, 3)
                      + scoreQuery(scrape, title, content, 6);
            if (score > 0) scored.add(new ScoredSection(s, score));
        }
        scored.sort((a, b) -> Integer.compare(b.score, a.score));
        resultModel.clear();
        for (ScoredSection item : scored) resultModel.addElement(item.section);
        status.setText(scored.size() + " passende Abschnitte von " + sections.size()
                + " · Suche über Titel und Inhalt");
        if (!scored.isEmpty()) resultList.setSelectedIndex(0);
        else viewer.setText(html("<h2>Keine Treffer</h2><p>Probiere einen allgemeineren Scratch-Begriff, "
                + "eine andere Umschreibung oder den ScrapeLang-Namen des Blocks.</p>"));
    }

    private int scoreQuery(String query, String title, String content, int weight) {
        if (query.isBlank()) return 0;
        int score = 0;
        for (String term : query.split("\\s+")) {
            if (term.length() < 2) continue;
            if (title.contains(term)) score += weight * 5;
            if (content.contains(term)) score += weight;
        }
        if (title.contains(query)) score += weight * 8;
        if (content.contains(query)) score += weight * 3;
        return score;
    }

    private void showSelectedSection() {
        DocSection s = resultList.getSelectedValue();
        if (s == null) return;
        viewer.setText(markdownToHtml(s.text));
        viewer.setCaretPosition(0);
    }

    private static String normalize(String s) {
        return s.toLowerCase(Locale.ROOT).replace('ä','a').replace('ö','o')
                .replace('ü','u').replace("ß","ss").trim();
    }

    private static String markdownToHtml(String md) {
        StringBuilder out = new StringBuilder();
        out.append("<html><head><style>")
           .append("body{font-family:Segoe UI,Arial,sans-serif;font-size:14px;color:#202633;line-height:1.5;}")
           .append("h1{font-size:25px;color:#18243a;border-bottom:1px solid #dce2ea;padding-bottom:8px;}")
           .append("h2{font-size:21px;color:#243b5a;margin-top:22px;}h3{font-size:17px;color:#345;}")
           .append("code{font-family:Consolas,monospace;background:#eef2f6;padding:2px 4px;}")
           .append("pre{font-family:Consolas,monospace;background:#f2f5f8;padding:10px;border:1px solid #dce2ea;}")
           .append("blockquote{color:#596579;border-left:3px solid #9aabc0;padding-left:12px;}")
           .append("li{margin:4px 0;} table{border-collapse:collapse;}td,th{border:1px solid #cbd3dd;padding:5px;}")
           .append("</style></head><body>");
        boolean inCode = false, inList = false;
        StringBuilder code = new StringBuilder();
        for (String line : md.split("\\R")) {
            if (line.trim().startsWith("```")) {
                if (!inCode) { if (inList) { out.append("</ul>"); inList=false; } inCode=true; code.setLength(0); }
                else { out.append("<pre>").append(escape(code.toString())).append("</pre>"); inCode=false; }
                continue;
            }
            if (inCode) { code.append(line).append('\n'); continue; }
            String t = line.trim();
            if (t.isEmpty()) { if (inList) { out.append("</ul>"); inList=false; } continue; }
            Matcher h = Pattern.compile("^(#{1,6})\\s+(.+)$").matcher(t);
            if (h.matches()) {
                if (inList) { out.append("</ul>"); inList=false; }
                int n = Math.min(6, h.group(1).length());
                out.append("<h").append(n).append(">").append(inline(h.group(2))).append("</h").append(n).append(">");
            } else if (t.startsWith("- ") || t.startsWith("* ")) {
                if (!inList) { out.append("<ul>"); inList=true; }
                out.append("<li>").append(inline(t.substring(2))).append("</li>");
            } else if (t.startsWith(">")) {
                if (inList) { out.append("</ul>"); inList=false; }
                out.append("<blockquote>").append(inline(t.substring(1).trim())).append("</blockquote>");
            } else if (t.matches("[-*_]{3,}")) {
                out.append("<hr>");
            } else {
                if (inList) { out.append("</ul>"); inList=false; }
                out.append("<p>").append(inline(t)).append("</p>");
            }
        }
        if (inCode) out.append("<pre>").append(escape(code.toString())).append("</pre>");
        if (inList) out.append("</ul>");
        return out.append("</body></html>").toString();
    }

    private static String inline(String s) {
        String x = escape(s);
        x = x.replaceAll("`([^`]+)`", "<code>$1</code>");
        x = x.replaceAll("\\*\\*(.+?)\\*\\*", "<b>$1</b>");
        x = x.replaceAll("\\*(.+?)\\*", "<i>$1</i>");
        return x;
    }

    private static String html(String body) {
        return "<html><body style='font-family:Segoe UI,Arial;padding:18px'>" + body + "</body></html>";
    }
    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
                .replace("\"","&quot;").replace("'","&#39;");
    }

    private static final class DocSection {
        final String title, text;
        final int level;
        DocSection(String title, int level, String text) { this.title=title; this.level=level; this.text=text; }
        String preview() { return text.replaceAll("\\s+"," ").substring(0, Math.min(180, text.replaceAll("\\s+"," ").length())); }
        public String toString() { return title; }
    }
    private static final class ScoredSection {
        final DocSection section; final int score;
        ScoredSection(DocSection section, int score) { this.section=section; this.score=score; }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
