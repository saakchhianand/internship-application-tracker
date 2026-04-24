import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.util.List;

public class InternshipTracker extends JFrame {

    
    private static final String DB_URL = "jdbc:sqlite:applications.db";

    
    static final Color BG_DARK    = new Color( 13,  17,  23);
    static final Color BG_CARD    = new Color( 22,  27,  34);
    static final Color BG_INPUT   = new Color( 30,  37,  46);
    static final Color BORDER_CLR = new Color( 48,  54,  61);
    static final Color ACCENT     = new Color( 88, 166, 255);
    static final Color GREEN      = new Color( 63, 185,  80);
    static final Color AMBER      = new Color(210, 153,  34);
    static final Color PURPLE     = new Color(163,  96, 255);
    static final Color RED        = new Color(248,  81,  73);
    static final Color TEXT_PRI   = new Color(230, 237, 243);
    static final Color TEXT_SEC   = new Color(125, 133, 144);
    static final Color ROW_ALT    = new Color( 26,  32,  40);

    static final String[] STATUSES      = {"Applied","OA Received","Interviewing","Rejected","Offer"};
    static final Color[]  STATUS_COLORS = {ACCENT, AMBER, PURPLE, RED, GREEN};

    
    private JTextField     companyField, roleField, locationField, linkField, searchField;
    private JComboBox<String> statusBox, filterBox;
    private DefaultTableModel tableModel;
    private JTable         table;
    private JLabel         totalVal, appliedVal, oaVal, interviewVal, rejectedVal, offerVal;

  
    public InternshipTracker() {
        super("InternshipTracker  ·  Application Dashboard");
        setSize(1120, 700);
        setMinimumSize(new Dimension(920, 560));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initDatabase();

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_DARK);
        setContentPane(root);

        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildMain(),    BorderLayout.CENTER);

        loadData();
        refreshStats();
    }

   
    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(BG_CARD);
        side.setBorder(new MatteBorder(0, 0, 0, 1, BORDER_CLR));
        side.setPreferredSize(new Dimension(272, 0));

       
        JPanel logo = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 16));
        logo.setBackground(BG_CARD);
        logo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        logo.add(colorDot(GREEN)); logo.add(colorDot(AMBER)); logo.add(colorDot(RED));
        logo.add(Box.createHorizontalStrut(6));
        logo.add(lbl("InternTrack", 15, Font.BOLD, TEXT_PRI));
        side.add(logo);
        side.add(hRule());

       
        side.add(sectionHeader("OVERVIEW"));
        JPanel grid = new JPanel(new GridLayout(2, 3, 8, 8));
        grid.setBackground(BG_CARD);
        grid.setBorder(new EmptyBorder(0, 12, 10, 12));
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        totalVal     = addStatCard(grid, "Total",      ACCENT);
        appliedVal   = addStatCard(grid, "Applied",    ACCENT);
        oaVal        = addStatCard(grid, "OA",         AMBER);
        interviewVal = addStatCard(grid, "Interview",  PURPLE);
        rejectedVal  = addStatCard(grid, "Rejected",   RED);
        offerVal     = addStatCard(grid, "Offer",      GREEN);
        side.add(grid);
        side.add(hRule());

       
        side.add(sectionHeader("ADD APPLICATION"));
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 7));
        form.setBackground(BG_CARD);
        form.setBorder(new EmptyBorder(2, 12, 12, 12));
        form.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));

        companyField  = styledField("Company Name  *");
        roleField     = styledField("Role / Position  *");
        locationField = styledField("Location  (city or remote)");
        linkField     = styledField("Job Link  (URL)");
        statusBox     = new JComboBox<>(STATUSES);
        styleCombo(statusBox);

        JButton addBtn = styledButton("＋  Add Application", GREEN);
        addBtn.addActionListener(e -> addApplication());

        form.add(companyField); form.add(roleField);
        form.add(locationField); form.add(linkField);
        form.add(statusBox);
        form.add(Box.createVerticalStrut(2));
        form.add(addBtn);
        side.add(form);

        side.add(Box.createVerticalGlue());
        JLabel footer = lbl("B.Tech CSE  ·  Chandigarh University", 10, Font.PLAIN, TEXT_SEC);
        footer.setBorder(new EmptyBorder(8, 14, 10, 14));
        side.add(footer);
        return side;
    }

    private JLabel addStatCard(JPanel parent, String title, Color accent) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(BG_INPUT);
        card.setBorder(new CompoundBorder(
            new LineBorder(BORDER_CLR, 1, true),
            new EmptyBorder(6, 8, 6, 8)
        ));
        JLabel t = lbl(title,  9, Font.PLAIN, TEXT_SEC);
        JLabel v = lbl("0",   20, Font.BOLD,  accent);
        card.add(t, BorderLayout.NORTH);
        card.add(v, BorderLayout.CENTER);
        parent.add(card);
        return v;
    }

    private JPanel buildMain() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BG_DARK);

        
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setBackground(BG_CARD);
        bar.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, BORDER_CLR),
            new EmptyBorder(12, 18, 12, 18)
        ));
        bar.add(lbl("Application Dashboard", 17, Font.BOLD, TEXT_PRI), BorderLayout.WEST);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setBackground(BG_CARD);

        searchField = styledField("Search company or role…");
        searchField.setPreferredSize(new Dimension(190, 30));
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate (javax.swing.event.DocumentEvent e) { filterTable(); }
            public void removeUpdate (javax.swing.event.DocumentEvent e) { filterTable(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterTable(); }
        });

        filterBox = new JComboBox<>(new String[]{"All Status","Applied","OA Received","Interviewing","Rejected","Offer"});
        styleCombo(filterBox);
        filterBox.setPreferredSize(new Dimension(138, 30));
        filterBox.addActionListener(e -> filterTable());

        JButton editBtn    = styledButton("✎  Edit Status", AMBER);
        JButton delBtn     = styledButton("✕  Delete",      RED);
        JButton refreshBtn = styledButton("↻  Refresh",     BG_INPUT);

        editBtn.addActionListener   (e -> editStatusInline());
        delBtn.addActionListener    (e -> deleteSelected());
        refreshBtn.addActionListener(e -> { loadData(); refreshStats(); });

        controls.add(searchField); controls.add(filterBox);
        controls.add(refreshBtn); controls.add(editBtn); controls.add(delBtn);
        bar.add(controls, BorderLayout.EAST);
        main.add(bar, BorderLayout.NORTH);

        
        tableModel = new DefaultTableModel(
            new String[]{"#","Company","Role","Location","Status","Date Applied","Link"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel) {
            @Override public Component prepareRenderer(TableCellRenderer rend, int row, int col) {
                Component c = super.prepareRenderer(rend, row, col);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? BG_CARD : ROW_ALT);
                    c.setForeground(TEXT_PRI);
                } else {
                    c.setBackground(new Color(56, 80, 110));
                    c.setForeground(Color.WHITE);
                }
                return c;
            }
        };
        styleTable(table);
        table.getColumnModel().getColumn(4).setCellRenderer(new StatusBadgeRenderer());

        int[] widths = {38, 165, 160, 115, 115, 105, 150};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new EmptyBorder(14, 14, 14, 14));
        scroll.getViewport().setBackground(BG_DARK);
        scroll.setBackground(BG_DARK);
        scroll.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        main.add(scroll, BorderLayout.CENTER);

        
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 5));
        statusBar.setBackground(BG_CARD);
        statusBar.setBorder(new MatteBorder(1, 0, 0, 0, BORDER_CLR));
        statusBar.add(lbl(
            "Select a row · use ✎ Edit Status to update  ·  Search and filter narrow the table.",
            11, Font.PLAIN, TEXT_SEC));
        main.add(statusBar, BorderLayout.SOUTH);

        return main;
    }

    private void initDatabase() {
        try (Connection c = DriverManager.getConnection(DB_URL);
             Statement  s = c.createStatement()) {
            s.execute(
                "CREATE TABLE IF NOT EXISTS applications (" +
                "  id           INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  company      TEXT NOT NULL," +
                "  role         TEXT NOT NULL," +
                "  location     TEXT DEFAULT ''," +
                "  status       TEXT NOT NULL DEFAULT 'Applied'," +
                "  date_applied DATE DEFAULT CURRENT_DATE," +
                "  link         TEXT DEFAULT ''" +
                ")"
            );
        } catch (SQLException e) { showErr("DB init error: " + e.getMessage()); }
    }

    private void loadData() {
        tableModel.setRowCount(0);
        try (Connection c = DriverManager.getConnection(DB_URL);
             Statement  s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT * FROM applications ORDER BY id DESC")) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("company"),   rs.getString("role"),
                    rs.getString("location"),  rs.getString("status"),
                    rs.getString("date_applied"), rs.getString("link")
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
        filterTable();
    }

    private void addApplication() {
        String company  = companyField.getText().trim();
        String role     = roleField.getText().trim();
        String location = locationField.getText().trim();
        String link     = linkField.getText().trim();
        String status   = (String) statusBox.getSelectedItem();

        if (company.isEmpty() || role.isEmpty()) { showErr("Company and Role are required."); return; }

        try (Connection c = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = c.prepareStatement(
                "INSERT INTO applications(company,role,location,status,link) VALUES(?,?,?,?,?)")) {
            ps.setString(1,company); ps.setString(2,role); ps.setString(3,location);
            ps.setString(4,status);  ps.setString(5,link);
            ps.executeUpdate();
        } catch (SQLException e) { showErr("Insert error: " + e.getMessage()); return; }

        companyField.setText(""); roleField.setText(""); locationField.setText(""); linkField.setText("");
        loadData(); refreshStats();
        JOptionPane.showMessageDialog(this, "Application added ✓", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteSelected() {
        int vrow = table.getSelectedRow();
        if (vrow < 0) { showErr("Select a row to delete."); return; }
        int mrow = table.convertRowIndexToModel(vrow);
        int id   = Integer.parseInt(tableModel.getValueAt(mrow, 0).toString());
        String co = tableModel.getValueAt(mrow, 1).toString();
        if (JOptionPane.showConfirmDialog(this, "Delete application for \""+co+"\"?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE)
            != JOptionPane.YES_OPTION) return;

        try (Connection c = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = c.prepareStatement("DELETE FROM applications WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        } catch (SQLException e) { showErr("Delete error: " + e.getMessage()); return; }
        loadData(); refreshStats();
    }

    private void editStatusInline() {
        int vrow = table.getSelectedRow();
        if (vrow < 0) { showErr("Select a row to edit."); return; }
        int mrow = table.convertRowIndexToModel(vrow);
        int id   = Integer.parseInt(tableModel.getValueAt(mrow, 0).toString());

        JComboBox<String> picker = new JComboBox<>(STATUSES);
        picker.setSelectedItem(tableModel.getValueAt(mrow, 4).toString());
        if (JOptionPane.showConfirmDialog(this, picker, "Update Status",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;

        String newStatus = (String) picker.getSelectedItem();
        try (Connection c = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = c.prepareStatement("UPDATE applications SET status=? WHERE id=?")) {
            ps.setString(1, newStatus); ps.setInt(2, id); ps.executeUpdate();
        } catch (SQLException e) { showErr("Update error: " + e.getMessage()); return; }
        loadData(); refreshStats();
    }

    private void filterTable() {
        String raw    = searchField != null ? searchField.getText().trim() : "";
        String filter = filterBox   != null ? (String) filterBox.getSelectedItem() : "All Status";
        String safe   = raw.replaceAll("[\\(\\)\\[\\]\\{\\}\\*\\+\\?\\\\^\\$\\|\\.]", "\\\\$0");

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);
        sorter.setRowFilter(RowFilter.andFilter(List.of(
            RowFilter.regexFilter("(?i)" + safe, 1, 2),
            "All Status".equals(filter)
                ? RowFilter.regexFilter(".*", 4)
                : RowFilter.regexFilter("(?i)^" + filter.replace(" ", "\\s") + "$", 4)
        )));
    }

    private void refreshStats() {
        int[] counts = new int[STATUSES.length];
        try (Connection c = DriverManager.getConnection(DB_URL);
             Statement  s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT status, COUNT(*) n FROM applications GROUP BY status")) {
            while (rs.next()) {
                String st = rs.getString("status");
                for (int i = 0; i < STATUSES.length; i++)
                    if (STATUSES[i].equalsIgnoreCase(st)) { counts[i] = rs.getInt("n"); break; }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        JLabel[] vals = {appliedVal, oaVal, interviewVal, rejectedVal, offerVal};
        int total = 0;
        for (int i = 0; i < vals.length; i++) { vals[i].setText(String.valueOf(counts[i])); total += counts[i]; }
        totalVal.setText(String.valueOf(total));
    }

    static JLabel lbl(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", style, size));
        l.setForeground(color);
        return l;
    }

    private JLabel colorDot(Color c) {
        JLabel d = new JLabel("●");
        d.setForeground(c); d.setFont(new Font("Dialog", Font.PLAIN, 10));
        return d;
    }

    private JPanel hRule() {
        JPanel p = new JPanel();
        p.setBackground(BORDER_CLR);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        p.setPreferredSize(new Dimension(0, 1));
        return p;
    }

    private JPanel sectionHeader(String text) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 5));
        p.setBackground(BG_CARD);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        p.add(lbl(text, 10, Font.BOLD, TEXT_SEC));
        return p;
    }

    private JTextField styledField(String placeholder) {
        JTextField f = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !hasFocus()) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    g2.setColor(TEXT_SEC);
                    Insets ins = getInsets();
                    g2.drawString(placeholder, ins.left + 2, getHeight() / 2 + 5);
                }
            }
        };
        f.setBackground(BG_INPUT); f.setForeground(TEXT_PRI); f.setCaretColor(ACCENT);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        f.setBorder(new CompoundBorder(new LineBorder(BORDER_CLR, 1, true), new EmptyBorder(4,8,4,8)));
        f.setPreferredSize(new Dimension(0, 32));
        return f;
    }

    private void styleCombo(JComboBox<String> box) {
        box.setBackground(BG_INPUT); box.setForeground(TEXT_PRI);
        box.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        box.setBorder(new LineBorder(BORDER_CLR, 1, true));
        box.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(
                    JList<?> list, Object val, int idx, boolean sel, boolean focus) {
                super.getListCellRendererComponent(list, val, idx, sel, focus);
                setBackground(sel ? new Color(56,80,110) : BG_INPUT);
                setForeground(TEXT_PRI);
                setBorder(new EmptyBorder(4,10,4,10));
                return this;
            }
        });
    }

    private JButton styledButton(String text, Color bg) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed()  ? bg.darker() :
                            getModel().isRollover() ? bg.brighter() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 7, 7);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setForeground(Color.WHITE); b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setOpaque(false); b.setContentAreaFilled(false);
        b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(0, 32));
        return b;
    }

    private void styleTable(JTable t) {
        t.setBackground(BG_CARD); t.setForeground(TEXT_PRI);
        t.setSelectionBackground(new Color(56,80,110)); t.setSelectionForeground(Color.WHITE);
        t.setGridColor(BORDER_CLR); t.setRowHeight(36);
        t.setShowHorizontalLines(true); t.setShowVerticalLines(false);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFillsViewportHeight(true);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        JTableHeader h = t.getTableHeader();
        h.setBackground(new Color(28,33,40)); h.setForeground(TEXT_SEC);
        h.setFont(new Font("Segoe UI", Font.BOLD, 12));
        h.setBorder(new MatteBorder(0,0,1,0,BORDER_CLR));
        h.setReorderingAllowed(false);
    }

    private void showErr(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }


    static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int col) {
            String text = value != null ? value.toString() : "";
            Color pc = BORDER_CLR;
            for (int i = 0; i < STATUSES.length; i++)
                if (STATUSES[i].equalsIgnoreCase(text)) { pc = STATUS_COLORS[i]; break; }

            final Color pillColor = pc;
            Color rowBg = isSelected ? new Color(56,80,110) : (row % 2 == 0 ? BG_CARD : ROW_ALT);

            JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
            wrapper.setBackground(rowBg);

            JLabel pill = new JLabel(text) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(pillColor.getRed(), pillColor.getGreen(), pillColor.getBlue(), 38));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    g2.setColor(pillColor);
                    g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
                    super.paintComponent(g);
                }
            };
            pill.setForeground(pillColor);
            pill.setFont(new Font("Segoe UI", Font.BOLD, 11));
            pill.setOpaque(false);
            pill.setBorder(new EmptyBorder(3, 10, 3, 10));
            wrapper.add(pill);
            return wrapper;
        }
    }

    static class DarkScrollBarUI extends javax.swing.plaf.basic.BasicScrollBarUI {
        @Override protected void configureScrollBarColors() {
            thumbColor = new Color(70,78,89); trackColor = BG_DARK;
        }
        @Override protected JButton createDecreaseButton(int o) { return noBtn(); }
        @Override protected JButton createIncreaseButton(int o) { return noBtn(); }
        private JButton noBtn() {
            JButton b = new JButton(); b.setPreferredSize(new Dimension(0,0)); return b;
        }
        @Override protected void paintThumb(Graphics g, JComponent c, java.awt.Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fillRoundRect(r.x+2, r.y+2, r.width-4, r.height-4, 8, 8);
            g2.dispose();
        }
    }

   
    public static void main(String[] args) {
        try { Class.forName("org.sqlite.JDBC"); } catch (Exception e) { e.printStackTrace(); }

        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    UIManager.put("control",        BG_CARD);
                    UIManager.put("nimbusBase",     BG_DARK);
                    UIManager.put("nimbusBlueGrey", BG_INPUT);
                    UIManager.put("nimbusFocus",    ACCENT);
                    UIManager.put("text",           TEXT_PRI);
                    break;
                }
            }
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new InternshipTracker().setVisible(true));
    }
}