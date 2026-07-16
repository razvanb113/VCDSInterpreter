package vcds;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;

import vcds.Model.*;
import vcds.FaultCodeDb.FaultInfo;

public class AppUI extends JFrame {

    private static final Color COLOR_BG = new Color(30, 30, 46);         
    private static final Color COLOR_SIDEBAR = new Color(17, 17, 27);    
    private static final Color COLOR_CARD = new Color(24, 24, 37);
    private static final Color COLOR_CARD_ALT = new Color(49, 50, 68);
    private static final Color COLOR_TEXT_PRIMARY = new Color(205, 214, 244);
    private static final Color COLOR_TEXT_MUTED = new Color(166, 173, 200);
    private static final Color COLOR_ACCENT = new Color(137, 180, 250);
    private static final Color COLOR_ACCENT_HOVER = new Color(180, 190, 254); // Lavender
    private static final Color COLOR_RED_BADGE = new Color(243, 139, 168);    // Soft Red (MIL)
    private static final Color COLOR_GREEN_BADGE = new Color(166, 227, 161);  // Soft Green (OK)
    private static final Color COLOR_YELLOW_BADGE = new Color(249, 226, 175); // Soft Yellow (Warning)
    
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font FONT_CODE = new Font("Consolas", Font.PLAIN, 12);

    private VcdsLog currentLog;
    private JList<VcdsModule> moduleList;
    private DefaultListModel<VcdsModule> listModel;
    private JPanel detailsViewport;
    private JLabel statusLabel;
    private JTextField searchField;

    public AppUI() {
        super("Interpretator Diagnostic VCDS & Diagnoză Auto");
        
        // Anti-aliasing configurations
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(COLOR_BG);
        setLayout(new BorderLayout());

        // Initialize UI components
        initSidebar();
        initMainDetailsArea();
        initStatusPanel();

        // Check and load default log.txt if it exists
        loadDefaultLogIfExists();
    }

    private void initSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(COLOR_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(320, 0));
        sidebar.setLayout(new BorderLayout());
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, COLOR_CARD_ALT));

        // Sidebar Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(COLOR_SIDEBAR);
        headerPanel.setLayout(new GridBagLayout());
        headerPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;

        // Logo Title
        JLabel titleLabel = new JLabel("INTERPRETATOR VCDS", new VectorIcon(24, COLOR_ACCENT, VectorIcon.Type.WRENCH), JLabel.LEFT);
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(COLOR_TEXT_PRIMARY);
        titleLabel.setIconTextGap(10);
        headerPanel.add(titleLabel, gbc);

        // Subtitle
        gbc.gridy++;
        gbc.insets = new Insets(5, 0, 15, 0);
        JLabel subtitle = new JLabel("Utilitar Diagnoză și Depanare Auto");
        subtitle.setFont(FONT_BODY);
        subtitle.setForeground(COLOR_TEXT_MUTED);
        headerPanel.add(subtitle, gbc);

        // Buttons Container
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 5, 0);
        ModernButton btnLoadFile = new ModernButton("Încarcă Fișier Log", new VectorIcon(14, COLOR_SIDEBAR, VectorIcon.Type.DOCUMENT));
        btnLoadFile.addActionListener(e -> chooseAndLoadLogFile());
        headerPanel.add(btnLoadFile, gbc);

        gbc.gridy++;
        ModernButton btnPaste = new ModernButton("Lipește din Clipboard", new VectorIcon(14, COLOR_SIDEBAR, VectorIcon.Type.CLIPBOARD));
        btnPaste.addActionListener(e -> pasteFromClipboard());
        headerPanel.add(btnPaste, gbc);

        // Manual search container
        gbc.gridy++;
        gbc.insets = new Insets(15, 0, 0, 0);
        JPanel searchContainer = new JPanel(new BorderLayout(5, 0));
        searchContainer.setBackground(COLOR_SIDEBAR);
        
        searchField = new JTextField();
        searchField.setBackground(COLOR_CARD);
        searchField.setForeground(COLOR_TEXT_PRIMARY);
        searchField.setCaretColor(COLOR_TEXT_PRIMARY);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_CARD_ALT, 1),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        searchField.setFont(FONT_BODY);
        searchField.setToolTipText("Caută cod eroare manual (ex: P2015, 7859)");
        
        // Placeholder-like tooltip
        searchField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                searchField.selectAll();
            }
        });
        
        searchField.addActionListener(e -> performManualSearch());

        ModernButton btnSearch = new ModernButton("", new VectorIcon(14, COLOR_SIDEBAR, VectorIcon.Type.SEARCH));
        btnSearch.setPreferredSize(new Dimension(36, 30));
        btnSearch.addActionListener(e -> performManualSearch());

        searchContainer.add(searchField, BorderLayout.CENTER);
        searchContainer.add(btnSearch, BorderLayout.EAST);
        
        headerPanel.add(searchContainer, gbc);

        sidebar.add(headerPanel, BorderLayout.NORTH);

        // Modules List Panel
        JPanel listContainer = new JPanel(new BorderLayout());
        listContainer.setBackground(COLOR_SIDEBAR);
        listContainer.setBorder(new EmptyBorder(0, 15, 15, 15));

        JLabel modulesHeader = new JLabel("MODULE DETECTATE");
        modulesHeader.setFont(new Font("Segoe UI", Font.BOLD, 11));
        modulesHeader.setForeground(COLOR_TEXT_MUTED);
        modulesHeader.setBorder(new EmptyBorder(5, 5, 8, 5));
        listContainer.add(modulesHeader, BorderLayout.NORTH);

        listModel = new DefaultListModel<>();
        moduleList = new JList<>(listModel);
        moduleList.setBackground(COLOR_CARD);
        moduleList.setForeground(COLOR_TEXT_PRIMARY);
        moduleList.setFont(FONT_BODY_BOLD);
        moduleList.setSelectionBackground(COLOR_ACCENT);
        moduleList.setSelectionForeground(COLOR_SIDEBAR);
        moduleList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        moduleList.setFixedCellHeight(40);
        moduleList.setBorder(BorderFactory.createLineBorder(COLOR_CARD_ALT, 1));
        
        // Custom cell renderer to look nice
        moduleList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                VcdsModule m = (VcdsModule) value;
                label.setBorder(new EmptyBorder(0, 10, 0, 10));
                label.setText("<html><body style='width: 220px;'><b>Adresa " + m.address + "</b>: " + m.name + " (" + m.faultCodes.size() + " erori)</body></html>");
                if (isSelected) {
                    label.setBackground(COLOR_ACCENT);
                    label.setForeground(COLOR_SIDEBAR);
                } else {
                    label.setBackground(COLOR_CARD);
                    label.setForeground(COLOR_TEXT_PRIMARY);
                }
                return label;
            }
        });

        moduleList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                VcdsModule selected = moduleList.getSelectedValue();
                if (selected != null) {
                    showModuleDetails(selected);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(moduleList);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(COLOR_SIDEBAR);
        listContainer.add(scrollPane, BorderLayout.CENTER);

        sidebar.add(listContainer, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
    }

    private void initMainDetailsArea() {
        detailsViewport = new JPanel(new BorderLayout());
        detailsViewport.setBackground(COLOR_BG);
        detailsViewport.setBorder(new EmptyBorder(20, 20, 20, 20));

        showWelcomeScreen();

        add(detailsViewport, BorderLayout.CENTER);
    }

    private void initStatusPanel() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBackground(COLOR_SIDEBAR);
        statusPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_CARD_ALT),
            new EmptyBorder(6, 15, 6, 15)
        ));

        statusLabel = new JLabel("Pregătit. Încarcă un fișier log pentru a începe.");
        statusLabel.setFont(FONT_BODY);
        statusLabel.setForeground(COLOR_TEXT_MUTED);
        statusPanel.add(statusLabel, BorderLayout.WEST);

        JLabel infoLabel = new JLabel("Versiune interpretator v1.0.0 (Offline)");
        infoLabel.setFont(FONT_BODY);
        infoLabel.setForeground(COLOR_TEXT_MUTED);
        statusPanel.add(infoLabel, BorderLayout.EAST);

        add(statusPanel, BorderLayout.SOUTH);
    }

    private void showWelcomeScreen() {
        detailsViewport.removeAll();
        
        JPanel welcomeCard = new RoundedPanel(16, COLOR_CARD);
        welcomeCard.setLayout(new GridBagLayout());
        welcomeCard.setBorder(new EmptyBorder(40, 40, 40, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 20, 0);

        JLabel bigIcon = new JLabel(new VectorIcon(80, COLOR_ACCENT, VectorIcon.Type.WRENCH));
        welcomeCard.add(bigIcon, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 10, 0);
        JLabel welcomeTitle = new JLabel("Interpretator Diagnostic VCDS", JLabel.CENTER);
        welcomeTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        welcomeTitle.setForeground(COLOR_TEXT_PRIMARY);
        welcomeCard.add(welcomeTitle, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 30, 0);
        JLabel welcomeDesc = new JLabel("<html><center>Încarcă un fișier de tip log exportat din aplicația VAG-COM / VCDS sau lipește codul de erori din clipboard.<br>Aplicația va aranja datele într-un format prietenos și îți va oferi îndrumări de reparații offline.</center></html>", JLabel.CENTER);
        welcomeDesc.setFont(FONT_SUBTITLE);
        welcomeDesc.setForeground(COLOR_TEXT_MUTED);
        welcomeCard.add(welcomeDesc, gbc);

        // Features panel
        gbc.gridy++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JPanel featuresPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        featuresPanel.setBackground(COLOR_CARD);
        
        featuresPanel.add(createFeatureItem("Analiză Completă", "Citește detalii despre modul, coduri VAG/OBD și parametrii înregistrați.", VectorIcon.Type.DOCUMENT));
        featuresPanel.add(createFeatureItem("Sfat Depanare", "Oferă sfaturi de reparație, simptome și cauze posibile.", VectorIcon.Type.SHIELD));
        featuresPanel.add(createFeatureItem("Căutare Rapidă", "Poți căuta coduri de eroare direct în caseta de căutare pentru sfaturi rapide.", VectorIcon.Type.SEARCH));

        welcomeCard.add(featuresPanel, gbc);

        detailsViewport.add(welcomeCard, BorderLayout.CENTER);
        detailsViewport.revalidate();
        detailsViewport.repaint();
    }

    private JPanel createFeatureItem(String title, String desc, VectorIcon.Type iconType) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(COLOR_CARD_ALT);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_CARD_ALT, 1),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        // Using RoundedPanel wrapper for aesthetic beauty
        JPanel roundedWrap = new RoundedPanel(10, COLOR_CARD_ALT);
        roundedWrap.setLayout(new BorderLayout(0, 8));
        roundedWrap.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JLabel iconLbl = new JLabel(new VectorIcon(24, COLOR_ACCENT, iconType));
        iconLbl.setHorizontalAlignment(JLabel.CENTER);
        
        JLabel titleLbl = new JLabel(title, JLabel.CENTER);
        titleLbl.setFont(FONT_SUBTITLE);
        titleLbl.setForeground(COLOR_TEXT_PRIMARY);

        JLabel descLbl = new JLabel("<html><center>" + desc + "</center></html>", JLabel.CENTER);
        descLbl.setFont(FONT_BODY);
        descLbl.setForeground(COLOR_TEXT_MUTED);

        roundedWrap.add(iconLbl, BorderLayout.NORTH);
        roundedWrap.add(titleLbl, BorderLayout.CENTER);
        roundedWrap.add(descLbl, BorderLayout.SOUTH);
        
        return roundedWrap;
    }

    private void chooseAndLoadLogFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Fișiere text VCDS (*.txt)", "txt"));
        fileChooser.setCurrentDirectory(new File("."));
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            try {
                byte[] bytes = Files.readAllBytes(selectedFile.toPath());
                String content = LogParser.decodeContent(bytes);
                loadLogContent(content, selectedFile.getName());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Eroare la citirea fișierului: " + ex.getMessage(), "Eroare", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void pasteFromClipboard() {
        try {
            String data = (String) Toolkit.getDefaultToolkit().getSystemClipboard().getData(DataFlavor.stringFlavor);
            if (data != null && !data.trim().isEmpty()) {
                loadLogContent(data, "Clipboard");
            } else {
                JOptionPane.showMessageDialog(this, "Clipboard-ul este gol sau nu conține text valid.", "Avertisment", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Nu s-a putut prelua textul din clipboard: " + ex.getMessage(), "Eroare", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadLogContent(String content, String sourceName) {
        currentLog = LogParser.parse(content);
        listModel.clear();
        
        for (VcdsModule m : currentLog.modules) {
            listModel.addElement(m);
        }

        if (currentLog.modules.isEmpty()) {
            statusLabel.setText("Log încărcat din " + sourceName + ", dar nu au fost identificate module auto valide.");
            JOptionPane.showMessageDialog(this, "Nu au fost găsite module în logul furnizat. Asigură-te că fișierul este un raport de diagnoză VCDS valid.", "Informare", JOptionPane.INFORMATION_MESSAGE);
            showWelcomeScreen();
        } else {
            statusLabel.setText("Log încărcat cu succes din " + sourceName + ". " + currentLog.modules.size() + " module găsite.");
            // Select first module automatically
            moduleList.setSelectedIndex(0);
        }
    }

    private void loadDefaultLogIfExists() {
        File f = new File("log.txt");
        if (f.exists()) {
            try {
                byte[] bytes = Files.readAllBytes(f.toPath());
                String content = LogParser.decodeContent(bytes);
                loadLogContent(content, f.getName());
            } catch (Exception e) {
                // Ignore silent errors on startup auto-load
            }
        }
    }

    private void performManualSearch() {
        String code = searchField.getText().trim();
        if (code.isEmpty()) return;

        moduleList.clearSelection();
        showManualSearchResult(code);
    }

    public static void openWebpage(String url) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new java.net.URI(url));
            } else {
                Runtime.getRuntime().exec("rundll32 url.dll,FileProtocolHandler " + url);
            }
        } catch (Exception e) {
            System.err.println("Eroare la deschiderea link-ului: " + e.getMessage());
        }
    }

    private void showManualSearchResult(String code) {
        detailsViewport.removeAll();

        // Perform lookup
        FaultInfo info = FaultCodeDb.getAdvice(code, "Căutare manuală: " + code);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 15));
        mainPanel.setBackground(COLOR_BG);

        // Header Panel for search result
        JPanel headerCard = new RoundedPanel(12, COLOR_CARD);
        headerCard.setLayout(new BorderLayout(15, 0));
        headerCard.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel iconLbl = new JLabel(new VectorIcon(24, COLOR_ACCENT, VectorIcon.Type.SEARCH));
        headerCard.add(iconLbl, BorderLayout.WEST);

        JPanel headerTextPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        headerTextPanel.setBackground(COLOR_CARD);
        
        JLabel mainTitle = new JLabel("REZULTAT CĂUTARE MANUALĂ: " + code.toUpperCase());
        mainTitle.setFont(FONT_TITLE);
        mainTitle.setForeground(COLOR_TEXT_PRIMARY);
        
        JLabel subTitle = new JLabel("Căutare în baza de cunoștințe offline a interpretatorului");
        subTitle.setFont(FONT_BODY);
        subTitle.setForeground(COLOR_TEXT_MUTED);

        headerTextPanel.add(mainTitle);
        headerTextPanel.add(subTitle);
        headerCard.add(headerTextPanel, BorderLayout.CENTER);

        mainPanel.add(headerCard, BorderLayout.NORTH);

        // Details Panel with Tabs
        JTabbedPane resultTabs = new JTabbedPane();
        resultTabs.setFont(FONT_BODY_BOLD);
        resultTabs.setBackground(COLOR_CARD);
        resultTabs.setForeground(COLOR_TEXT_PRIMARY);

        // Tab 1: Offline Advice
        JPanel adviceCard = createAdvicePanel(info);
        JScrollPane adviceScroll = new JScrollPane(adviceCard);
        adviceScroll.setBorder(null);
        adviceScroll.getViewport().setBackground(COLOR_CARD);
        resultTabs.addTab("Ghid Diagnoză Offline", adviceScroll);

        // Tab 2: Ross-Tech & Web Search
        JPanel webPanel = new JPanel(new GridBagLayout());
        webPanel.setBackground(COLOR_CARD);
        webPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints wGbc = new GridBagConstraints();
        wGbc.fill = GridBagConstraints.HORIZONTAL;
        wGbc.gridx = 0;
        wGbc.gridy = 0;
        wGbc.weightx = 1.0;
        wGbc.insets = new Insets(10, 0, 10, 0);

        JLabel webTitle = new JLabel("INTEGRARE CĂUTARE ONLINE WIKI", new VectorIcon(16, COLOR_ACCENT, VectorIcon.Type.SEARCH), JLabel.LEFT);
        webTitle.setFont(FONT_SUBTITLE);
        webTitle.setForeground(COLOR_ACCENT);
        webTitle.setIconTextGap(8);
        webPanel.add(webTitle, wGbc);

        wGbc.gridy++;
        String cleanCodeOnly = code.trim().toUpperCase();
        cleanCodeOnly = cleanCodeOnly.replaceAll("[^a-zA-Z0-9]", "");

        String wikiUrl = "http://wiki.ross-tech.com/wiki/index.php?search=" + cleanCodeOnly;
        
        String queryStr = "";
        try {
            queryStr = java.net.URLEncoder.encode("VCDS " + cleanCodeOnly + " " + info.title, "UTF-8");
        } catch (Exception ex) {
            queryStr = "VCDS+" + cleanCodeOnly;
        }
        String googleUrl = "https://www.google.com/search?q=" + queryStr;

        JLabel explanationLabel = new JLabel("<html><body style='width: 520px;'>"
            + "Ross-Tech Wiki este baza oficială de cunoștințe utilizată de mecanicii auto pentru interpretarea codurilor VCDS/VAG.<br><br>"
            + "<b>Link Căutare Ross-Tech Wiki:</b> <font color='#89b4fa'><u>" + wikiUrl + "</u></font><br>"
            + "<b>Link Căutare Google Directă:</b> <font color='#89b4fa'><u>" + "https://www.google.com/search?q=VCDS+" + cleanCodeOnly + "</u></font><br><br>"
            + "<i>Notă Tehnică Student: Deoarece Swing (JEditorPane) nu suportă redarea standardelor web moderne (HTML5/CSS3/JS), "
            + "redarea directă a site-ului Ross-Tech Wiki în interiorul aplicației ar fi degradată. "
            + "Sistemul deleagă navigarea către browserul dvs. nativ prin API-ul <code>java.awt.Desktop</code>.</i>"
            + "</body></html>");
        explanationLabel.setFont(FONT_BODY);
        explanationLabel.setForeground(COLOR_TEXT_PRIMARY);
        webPanel.add(explanationLabel, wGbc);

        wGbc.gridy++;
        wGbc.insets = new Insets(20, 0, 5, 0);
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonRow.setBackground(COLOR_CARD);

        final String finalWikiUrl = wikiUrl;
        ModernButton btnWiki = new ModernButton("Deschide în Ross-Tech Wiki 🌐", new VectorIcon(14, COLOR_SIDEBAR, VectorIcon.Type.DOCUMENT));
        btnWiki.addActionListener(e -> openWebpage(finalWikiUrl));
        buttonRow.add(btnWiki);

        final String finalGoogleUrl = googleUrl;
        ModernButton btnGoogle = new ModernButton("Caută pe Google 🔍", new VectorIcon(14, COLOR_SIDEBAR, VectorIcon.Type.SEARCH));
        btnGoogle.addActionListener(e -> openWebpage(finalGoogleUrl));
        buttonRow.add(btnGoogle);

        webPanel.add(buttonRow, wGbc);

        wGbc.gridy++;
        wGbc.weighty = 1.0;
        webPanel.add(Box.createGlue(), wGbc);

        JScrollPane webScroll = new JScrollPane(webPanel);
        webScroll.setBorder(null);
        webScroll.getViewport().setBackground(COLOR_CARD);
        resultTabs.addTab("Căutare Online & Ross-Tech", webScroll);

        mainPanel.add(resultTabs, BorderLayout.CENTER);

        detailsViewport.add(mainPanel, BorderLayout.CENTER);
        detailsViewport.revalidate();
        detailsViewport.repaint();
        
        statusLabel.setText("Afișare rezultat manual pentru codul: " + code);
    }

    private void showModuleDetails(VcdsModule module) {
        detailsViewport.removeAll();

        // 1. Module Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(COLOR_BG);
        headerPanel.setBorder(new EmptyBorder(0, 0, 10, 0));

        JLabel titleLabel = new JLabel("Adresa " + module.address + ": " + module.name, JLabel.LEFT);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(COLOR_TEXT_PRIMARY);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        String faultCountText = module.faultCodes.size() == 1 ? "1 eroare detectată" : module.faultCodes.size() + " erori detectate";
        if (module.faultCodes.isEmpty()) faultCountText = "Sistem operațional (Fără erori)";
        JLabel countLabel = new JLabel(faultCountText, JLabel.RIGHT);
        countLabel.setFont(FONT_SUBTITLE);
        countLabel.setForeground(module.faultCodes.isEmpty() ? COLOR_GREEN_BADGE : COLOR_RED_BADGE);
        headerPanel.add(countLabel, BorderLayout.EAST);

        // 2. Tabbed Pane for Module details
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(FONT_BODY_BOLD);
        tabbedPane.setBackground(COLOR_CARD);
        tabbedPane.setForeground(COLOR_TEXT_PRIMARY);

        // Tab 1: Module Specs Table
        tabbedPane.addTab("Hardware / Software ECU", createEcuSpecsPanel(module));

        // Tab 2: Error Codes Split Pane (or Operational message)
        if (module.faultCodes.isEmpty()) {
            JPanel cleanPanel = new JPanel(new GridBagLayout());
            cleanPanel.setBackground(COLOR_CARD);
            
            JLabel successIcon = new JLabel(new VectorIcon(48, COLOR_GREEN_BADGE, VectorIcon.Type.SHIELD));
            JLabel lblClean = new JLabel("STATUS ECU: OPERAȚIONALĂ (Nicio eroare detectată)");
            lblClean.setFont(FONT_SUBTITLE);
            lblClean.setForeground(COLOR_GREEN_BADGE);
            
            JLabel lblDesc = new JLabel("Sistemul de autodiagnoză nu a identificat coduri de eroare (DTC) stocate în memoria EEPROM.");
            lblDesc.setFont(FONT_BODY);
            lblDesc.setForeground(COLOR_TEXT_MUTED);

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0; gbc.gridy = 0; gbc.insets = new Insets(10, 10, 15, 10);
            cleanPanel.add(successIcon, gbc);
            gbc.gridy++; gbc.insets = new Insets(5, 10, 5, 10);
            cleanPanel.add(lblClean, gbc);
            gbc.gridy++;
            cleanPanel.add(lblDesc, gbc);
            
            tabbedPane.addTab("Coduri de Eroare (0)", cleanPanel);
        } else {
            tabbedPane.addTab("Coduri de Eroare (" + module.faultCodes.size() + ")", createFaultCodesPanel(module));
        }

        // Tab 3: Raw log
        tabbedPane.addTab("Date Log Brut (Raw)", createRawLogPanel(module));

        // Assemble
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(COLOR_BG);
        centerPanel.add(headerPanel, BorderLayout.NORTH);
        centerPanel.add(tabbedPane, BorderLayout.CENTER);

        detailsViewport.add(centerPanel, BorderLayout.CENTER);
        detailsViewport.revalidate();
        detailsViewport.repaint();
    }

    private JPanel createEcuSpecsPanel(VcdsModule module) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(COLOR_CARD);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("DATE DE IDENTIFICARE MODUL CONTROLER (ECU)", new VectorIcon(14, COLOR_ACCENT, VectorIcon.Type.SHIELD), JLabel.LEFT);
        title.setFont(FONT_SUBTITLE);
        title.setForeground(COLOR_ACCENT);
        title.setIconTextGap(8);
        title.setBorder(new EmptyBorder(0, 0, 10, 0));
        panel.add(title, BorderLayout.NORTH);

        String[] columnNames = {"Identificator Sistem (ECU)", "Valoare Raportată"};
        Object[][] data = {
            {"Adresă Modul", "Adresa " + module.address},
            {"Denumire Modul", module.name},
            {"Cod Piesă (Part Number)", module.partNumber.isEmpty() ? "Nespecificat" : module.partNumber},
            {"Hardware (HW)", module.hw.isEmpty() ? "Nespecificat" : module.hw},
            {"Componentă (Versiune Software)", module.component.isEmpty() ? "Nespecificată" : module.component},
            {"Codare Software (Coding)", module.coding.isEmpty() ? "Nespecificată" : module.coding},
            {"Cod Atelier (WSC)", module.shop.isEmpty() ? "Nespecificat" : module.shop},
            {"Set date ASAM", module.asam.isEmpty() ? "Nespecificat" : module.asam},
            {"Fișier ROD de diagnoză", module.rod.isEmpty() ? "Nespecificat" : module.rod},
            {"Identificator Securitate VCID", module.vcid.isEmpty() ? "Nespecificat" : module.vcid}
        };

        JTable table = new JTable(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        table.setBackground(COLOR_CARD);
        table.setForeground(COLOR_TEXT_PRIMARY);
        table.setFont(FONT_BODY);
        table.setRowHeight(28);
        table.setGridColor(COLOR_CARD_ALT);
        table.setShowGrid(true);
        table.getTableHeader().setBackground(COLOR_SIDEBAR);
        table.getTableHeader().setForeground(COLOR_TEXT_PRIMARY);
        table.getTableHeader().setFont(FONT_BODY_BOLD);
        table.setSelectionBackground(COLOR_ACCENT);
        table.setSelectionForeground(COLOR_SIDEBAR);

        table.getColumnModel().getColumn(0).setPreferredWidth(220);
        table.getColumnModel().getColumn(0).setMaxWidth(300);
        table.getColumnModel().getColumn(1).setPreferredWidth(500);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_CARD_ALT, 1));
        scroll.getViewport().setBackground(COLOR_CARD);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFaultCodesPanel(VcdsModule module) {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(COLOR_BG);

        DefaultListModel<FaultCode> faultListModel = new DefaultListModel<>();
        for (FaultCode fc : module.faultCodes) {
            faultListModel.addElement(fc);
        }

        JList<FaultCode> faultJList = new JList<>(faultListModel);
        faultJList.setBackground(COLOR_SIDEBAR);
        faultJList.setForeground(COLOR_TEXT_PRIMARY);
        faultJList.setFont(FONT_BODY_BOLD);
        faultJList.setSelectionBackground(COLOR_ACCENT);
        faultJList.setSelectionForeground(COLOR_SIDEBAR);
        faultJList.setFixedCellHeight(40);
        
        faultJList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                FaultCode fc = (FaultCode) value;
                String codeStr = (!fc.obdCode.isEmpty()) ? fc.obdCode : fc.vagCode;
                label.setText("  " + codeStr + " - " + (fc.title.length() > 22 ? fc.title.substring(0, 20) + "..." : fc.title));
                label.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_CARD_ALT));
                if (isSelected) {
                    label.setBackground(COLOR_ACCENT);
                    label.setForeground(COLOR_SIDEBAR);
                } else {
                    label.setBackground(COLOR_SIDEBAR);
                    label.setForeground(COLOR_TEXT_PRIMARY);
                }
                return label;
            }
        });

        JScrollPane listScroll = new JScrollPane(faultJList);
        listScroll.setPreferredSize(new Dimension(200, 0));
        listScroll.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, COLOR_CARD_ALT));

        JPanel detailContainer = new JPanel(new BorderLayout());
        detailContainer.setBackground(COLOR_CARD);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, listScroll, detailContainer);
        splitPane.setDividerLocation(200);
        splitPane.setBorder(null);
        mainPanel.add(splitPane, BorderLayout.CENTER);

        faultJList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                FaultCode selected = faultJList.getSelectedValue();
                if (selected != null) {
                    updateFaultDetailsPanel(detailContainer, selected);
                }
            }
        });

        if (!module.faultCodes.isEmpty()) {
            faultJList.setSelectedIndex(0);
        }

        return mainPanel;
    }

    private void updateFaultDetailsPanel(JPanel container, FaultCode fc) {
        container.removeAll();

        JPanel panel = new JPanel();
        panel.setBackground(COLOR_CARD);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(15, 20, 15, 20));

        // 1. Fault Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(COLOR_CARD);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        JPanel codePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        codePanel.setBackground(COLOR_CARD);

        String codeStr = (!fc.obdCode.isEmpty()) ? fc.obdCode : fc.vagCode;
        JLabel lblCode = new JLabel(codeStr);
        lblCode.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblCode.setForeground(COLOR_RED_BADGE);
        codePanel.add(lblCode);

        if (!fc.vagCode.isEmpty() && !fc.obdCode.isEmpty()) {
            JLabel lblVag = new JLabel("(VAG " + fc.vagCode + ")");
            lblVag.setFont(FONT_BODY_BOLD);
            lblVag.setForeground(COLOR_TEXT_MUTED);
            codePanel.add(lblVag);
        }

        if (!fc.status.isEmpty()) {
            BadgeLabel badge = new BadgeLabel(fc.status, COLOR_RED_BADGE);
            codePanel.add(badge);
        }
        header.add(codePanel, BorderLayout.WEST);

        JLabel lblTitle = new JLabel(fc.title, JLabel.RIGHT);
        lblTitle.setFont(FONT_SUBTITLE);
        lblTitle.setForeground(COLOR_TEXT_PRIMARY);
        header.add(lblTitle, BorderLayout.EAST);

        panel.add(header);
        panel.add(Box.createVerticalStrut(10));
        panel.add(new JSeparator(JSeparator.HORIZONTAL));
        panel.add(Box.createVerticalStrut(10));

        // 2. Tabbed pane inside for: Diagnoză, Freeze Frame, Ross-Tech
        JTabbedPane subTabs = new JTabbedPane();
        subTabs.setFont(FONT_BODY_BOLD);
        subTabs.setBackground(COLOR_CARD);
        subTabs.setForeground(COLOR_TEXT_PRIMARY);

        // Sub-tab 1: Diagnoză Expert
        JPanel diagnosisPanel = new JPanel();
        diagnosisPanel.setBackground(COLOR_CARD);
        diagnosisPanel.setLayout(new BoxLayout(diagnosisPanel, BoxLayout.Y_AXIS));
        diagnosisPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        FaultInfo advice = FaultCodeDb.getAdvice(codeStr, fc.title);

        JLabel sectionTitle1 = new JLabel("DESCRIERE PIESĂ ȘI DEFECT:", new VectorIcon(12, COLOR_ACCENT, VectorIcon.Type.SHIELD), JLabel.LEFT);
        sectionTitle1.setFont(new Font("Segoe UI", Font.BOLD, 11));
        sectionTitle1.setForeground(COLOR_ACCENT);
        sectionTitle1.setIconTextGap(6);
        diagnosisPanel.add(sectionTitle1);
        diagnosisPanel.add(Box.createVerticalStrut(5));

        JLabel explanationText = new JLabel("<html><body style='width: 480px;'>" + advice.explanation + "</body></html>");
        explanationText.setFont(FONT_BODY);
        explanationText.setForeground(COLOR_TEXT_PRIMARY);
        diagnosisPanel.add(explanationText);
        diagnosisPanel.add(Box.createVerticalStrut(15));

        if (!advice.symptoms.isEmpty()) {
            JLabel sectionTitle2 = new JLabel("SIMPTOME COMUNE ÎN BORD / MERS:", new VectorIcon(12, COLOR_YELLOW_BADGE, VectorIcon.Type.WARNING), JLabel.LEFT);
            sectionTitle2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            sectionTitle2.setForeground(COLOR_YELLOW_BADGE);
            sectionTitle2.setIconTextGap(6);
            diagnosisPanel.add(sectionTitle2);
            diagnosisPanel.add(Box.createVerticalStrut(5));

            for (String symptom : advice.symptoms) {
                JLabel item = new JLabel("<html><body style='width: 460px;'>• " + symptom + "</body></html>");
                item.setFont(FONT_BODY);
                item.setForeground(COLOR_TEXT_MUTED);
                item.setBorder(new EmptyBorder(1, 10, 2, 0));
                diagnosisPanel.add(item);
            }
            diagnosisPanel.add(Box.createVerticalStrut(15));
        }

        if (!advice.causes.isEmpty()) {
            JLabel sectionTitle3 = new JLabel("CAUZE POSIBILE A DETECTĂRII:", new VectorIcon(12, COLOR_RED_BADGE, VectorIcon.Type.WARNING), JLabel.LEFT);
            sectionTitle3.setFont(new Font("Segoe UI", Font.BOLD, 11));
            sectionTitle3.setForeground(COLOR_RED_BADGE);
            sectionTitle3.setIconTextGap(6);
            diagnosisPanel.add(sectionTitle3);
            diagnosisPanel.add(Box.createVerticalStrut(5));

            for (String cause : advice.causes) {
                JLabel item = new JLabel("<html><body style='width: 460px;'>• " + cause + "</body></html>");
                item.setFont(FONT_BODY);
                item.setForeground(COLOR_TEXT_MUTED);
                item.setBorder(new EmptyBorder(1, 10, 2, 0));
                diagnosisPanel.add(item);
            }
            diagnosisPanel.add(Box.createVerticalStrut(15));
        }

        if (!advice.solutions.isEmpty()) {
            JLabel sectionTitle4 = new JLabel("RECOMANDĂRI DE DEPANARE ȘI REPARAȚIE (GHID PAS CU PAS):", new VectorIcon(12, COLOR_GREEN_BADGE, VectorIcon.Type.WRENCH), JLabel.LEFT);
            sectionTitle4.setFont(new Font("Segoe UI", Font.BOLD, 11));
            sectionTitle4.setForeground(COLOR_GREEN_BADGE);
            sectionTitle4.setIconTextGap(6);
            diagnosisPanel.add(sectionTitle4);
            diagnosisPanel.add(Box.createVerticalStrut(8));

            JPanel solBox = new RoundedPanel(8, COLOR_CARD_ALT);
            solBox.setLayout(new BoxLayout(solBox, BoxLayout.Y_AXIS));
            solBox.setBorder(new EmptyBorder(12, 15, 12, 15));

            int stepNum = 1;
            for (String sol : advice.solutions) {
                JLabel item = new JLabel("<html><body style='width: 440px;'><b>Pasul " + (stepNum++) + ":</b> " + sol + "</body></html>");
                item.setFont(FONT_BODY);
                item.setForeground(COLOR_TEXT_PRIMARY);
                item.setBorder(new EmptyBorder(3, 0, 5, 0));
                solBox.add(item);
            }
            diagnosisPanel.add(solBox);
        }

        JScrollPane diagScroll = new JScrollPane(diagnosisPanel);
        diagScroll.setBorder(null);
        diagScroll.getViewport().setBackground(COLOR_CARD);
        subTabs.addTab("Diagnoză & Ghid Depanare", diagScroll);

        // Sub-tab 2: Freeze Frame (JTable)
        JPanel ffPanel = new JPanel(new BorderLayout());
        ffPanel.setBackground(COLOR_CARD);
        ffPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        if (fc.freezeFrame.isEmpty()) {
            JLabel noFf = new JLabel("Nu s-au înregistrat parametri adiționali (Freeze Frame) pentru această eroare.", JLabel.CENTER);
            noFf.setFont(FONT_BODY);
            noFf.setForeground(COLOR_TEXT_MUTED);
            ffPanel.add(noFf, BorderLayout.CENTER);
        } else {
            String[] ffColumns = {"Parametru Diagnostic (Freeze Frame)", "Valoare Măsurată"};
            Object[][] ffData = new Object[fc.freezeFrame.size()][2];
            int idx = 0;
            for (Map.Entry<String, String> entry : fc.freezeFrame.entrySet()) {
                ffData[idx][0] = entry.getKey();
                ffData[idx][1] = entry.getValue();
                idx++;
            }
            JTable ffTable = new JTable(ffData, ffColumns) {
                @Override
                public boolean isCellEditable(int row, int column) { return false; }
            };
            ffTable.setBackground(COLOR_CARD);
            ffTable.setForeground(COLOR_TEXT_PRIMARY);
            ffTable.setFont(FONT_BODY);
            ffTable.setRowHeight(24);
            ffTable.setGridColor(COLOR_CARD_ALT);
            ffTable.setShowGrid(true);
            ffTable.getTableHeader().setBackground(COLOR_SIDEBAR);
            ffTable.getTableHeader().setForeground(COLOR_TEXT_PRIMARY);
            ffTable.getTableHeader().setFont(FONT_BODY_BOLD);
            ffTable.setSelectionBackground(COLOR_ACCENT);
            ffTable.setSelectionForeground(COLOR_SIDEBAR);

            JScrollPane ffScroll = new JScrollPane(ffTable);
            ffScroll.setBorder(BorderFactory.createLineBorder(COLOR_CARD_ALT, 1));
            ffScroll.getViewport().setBackground(COLOR_CARD);
            ffPanel.add(ffScroll, BorderLayout.CENTER);
        }
        subTabs.addTab("Date Cadru Înghețat (Freeze Frame)", ffPanel);

        // Sub-tab 3: Integrare Ross-Tech Wiki & Căutare Online
        JPanel webPanel = new JPanel(new GridBagLayout());
        webPanel.setBackground(COLOR_CARD);
        webPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints wGbc = new GridBagConstraints();
        wGbc.fill = GridBagConstraints.HORIZONTAL;
        wGbc.gridx = 0;
        wGbc.gridy = 0;
        wGbc.weightx = 1.0;
        wGbc.insets = new Insets(10, 0, 10, 0);

        JLabel webTitle = new JLabel("INTERFAȚĂ DIAGNOZĂ ȘI CĂUTARE ONLINE WIKI", new VectorIcon(16, COLOR_ACCENT, VectorIcon.Type.SEARCH), JLabel.LEFT);
        webTitle.setFont(FONT_SUBTITLE);
        webTitle.setForeground(COLOR_ACCENT);
        webTitle.setIconTextGap(8);
        webPanel.add(webTitle, wGbc);

        wGbc.gridy++;
        String cleanCodeOnly = codeStr.contains(" ") ? codeStr.split(" ")[0] : codeStr;
        cleanCodeOnly = cleanCodeOnly.replaceAll("[^a-zA-Z0-9]", "");

        String wikiUrl = "http://wiki.ross-tech.com/wiki/index.php?search=" + cleanCodeOnly;
        
        String queryStr = "";
        try {
            queryStr = java.net.URLEncoder.encode("VCDS " + cleanCodeOnly + " " + fc.title, "UTF-8");
        } catch (Exception ex) {
            queryStr = "VCDS+" + cleanCodeOnly;
        }
        String googleUrl = "https://www.google.com/search?q=" + queryStr;

        JLabel explanationLabel = new JLabel("<html><body style='width: 520px;'>"
            + "Ross-Tech Wiki este baza oficială de cunoștințe utilizată de mecanicii auto pentru interpretarea codurilor VCDS/VAG.<br><br>"
            + "<b>Link Căutare Ross-Tech Wiki:</b> <font color='#89b4fa'><u>" + wikiUrl + "</u></font><br>"
            + "<b>Link Căutare Google Directă:</b> <font color='#89b4fa'><u>" + "https://www.google.com/search?q=VCDS+" + cleanCodeOnly + "</u></font><br><br>"
            + "<i>Notă Tehnică Student: Deoarece Swing (JEditorPane) nu suportă redarea standardelor web moderne (HTML5/CSS3/JS), "
            + "redarea directă a site-ului Ross-Tech Wiki în interiorul aplicației ar fi degradată. "
            + "Sistemul a fost programat pentru a delega navigarea către browserul dvs. nativ prin API-ul <code>java.awt.Desktop</code>.</i>"
            + "</body></html>");
        explanationLabel.setFont(FONT_BODY);
        explanationLabel.setForeground(COLOR_TEXT_PRIMARY);
        webPanel.add(explanationLabel, wGbc);

        wGbc.gridy++;
        wGbc.insets = new Insets(20, 0, 5, 0);
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonRow.setBackground(COLOR_CARD);

        final String finalWikiUrl = wikiUrl;
        ModernButton btnWiki = new ModernButton("Deschide în Ross-Tech Wiki 🌐", new VectorIcon(14, COLOR_SIDEBAR, VectorIcon.Type.DOCUMENT));
        btnWiki.addActionListener(e -> openWebpage(finalWikiUrl));
        buttonRow.add(btnWiki);

        final String finalGoogleUrl = googleUrl;
        ModernButton btnGoogle = new ModernButton("Caută pe Google 🔍", new VectorIcon(14, COLOR_SIDEBAR, VectorIcon.Type.SEARCH));
        btnGoogle.addActionListener(e -> openWebpage(finalGoogleUrl));
        buttonRow.add(btnGoogle);

        webPanel.add(buttonRow, wGbc);

        wGbc.gridy++;
        wGbc.weighty = 1.0;
        webPanel.add(Box.createGlue(), wGbc);

        JScrollPane webScroll = new JScrollPane(webPanel);
        webScroll.setBorder(null);
        webScroll.getViewport().setBackground(COLOR_CARD);
        subTabs.addTab("Căutare Online & Ross-Tech", webScroll);

        container.add(subTabs, BorderLayout.CENTER);
        container.revalidate();
        container.repaint();
    }

    private JPanel createRawLogPanel(VcdsModule module) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(COLOR_CARD);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("DATE BRUTE EXPORTATE (RAW VCDS LOG MODULE TEXT)", new VectorIcon(14, COLOR_ACCENT, VectorIcon.Type.DOCUMENT), JLabel.LEFT);
        title.setFont(FONT_SUBTITLE);
        title.setForeground(COLOR_ACCENT);
        title.setIconTextGap(8);
        title.setBorder(new EmptyBorder(0, 0, 10, 0));
        panel.add(title, BorderLayout.NORTH);

        JTextArea rawArea = new JTextArea(module.rawText);
        rawArea.setBackground(COLOR_SIDEBAR);
        rawArea.setForeground(COLOR_TEXT_MUTED);
        rawArea.setFont(FONT_CODE);
        rawArea.setEditable(false);
        rawArea.setCaretColor(COLOR_TEXT_PRIMARY);
        rawArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_CARD_ALT, 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JScrollPane scroll = new JScrollPane(rawArea);
        scroll.setBorder(null);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createAdvicePanel(FaultInfo advice) {
        JPanel panel = new JPanel();
        panel.setBackground(COLOR_CARD);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(0, 10, 0, 0));

        // 1. Explanation
        JLabel sectionTitle1 = new JLabel("DESCRIERE PIESĂ ȘI DEFECT:", new VectorIcon(12, COLOR_ACCENT, VectorIcon.Type.SHIELD), JLabel.LEFT);
        sectionTitle1.setFont(new Font("Segoe UI", Font.BOLD, 11));
        sectionTitle1.setForeground(COLOR_ACCENT);
        sectionTitle1.setIconTextGap(6);
        panel.add(sectionTitle1);
        panel.add(Box.createVerticalStrut(5));

        JLabel explanationText = new JLabel("<html><body style='width: 480px;'>" + advice.explanation + "</body></html>");
        explanationText.setFont(FONT_BODY);
        explanationText.setForeground(COLOR_TEXT_PRIMARY);
        panel.add(explanationText);
        panel.add(Box.createVerticalStrut(15));

        // 2. Symptoms
        if (!advice.symptoms.isEmpty()) {
            JLabel sectionTitle2 = new JLabel("SIMPTOME COMUNE ÎN BORD / MERS:", new VectorIcon(12, COLOR_YELLOW_BADGE, VectorIcon.Type.WARNING), JLabel.LEFT);
            sectionTitle2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            sectionTitle2.setForeground(COLOR_YELLOW_BADGE);
            sectionTitle2.setIconTextGap(6);
            panel.add(sectionTitle2);
            panel.add(Box.createVerticalStrut(5));

            for (String symptom : advice.symptoms) {
                JLabel item = new JLabel("<html><body style='width: 460px;'>• " + symptom + "</body></html>");
                item.setFont(FONT_BODY);
                item.setForeground(COLOR_TEXT_MUTED);
                item.setBorder(new EmptyBorder(1, 10, 2, 0));
                panel.add(item);
            }
            panel.add(Box.createVerticalStrut(15));
        }

        // 3. Causes
        if (!advice.causes.isEmpty()) {
            JLabel sectionTitle3 = new JLabel("CAUZE POSIBILE A DETECTĂRII:", new VectorIcon(12, COLOR_RED_BADGE, VectorIcon.Type.WARNING), JLabel.LEFT);
            sectionTitle3.setFont(new Font("Segoe UI", Font.BOLD, 11));
            sectionTitle3.setForeground(COLOR_RED_BADGE);
            sectionTitle3.setIconTextGap(6);
            panel.add(sectionTitle3);
            panel.add(Box.createVerticalStrut(5));

            for (String cause : advice.causes) {
                JLabel item = new JLabel("<html><body style='width: 460px;'>• " + cause + "</body></html>");
                item.setFont(FONT_BODY);
                item.setForeground(COLOR_TEXT_MUTED);
                item.setBorder(new EmptyBorder(1, 10, 2, 0));
                panel.add(item);
            }
            panel.add(Box.createVerticalStrut(15));
        }

        // 4. Solutions (Action steps - Highlighted Card)
        if (!advice.solutions.isEmpty()) {
            JLabel sectionTitle4 = new JLabel("RECOMANDĂRI DE DEPANARE ȘI REPARAȚIE (GHID PAS CU PAS):", new VectorIcon(12, COLOR_GREEN_BADGE, VectorIcon.Type.WRENCH), JLabel.LEFT);
            sectionTitle4.setFont(new Font("Segoe UI", Font.BOLD, 11));
            sectionTitle4.setForeground(COLOR_GREEN_BADGE);
            sectionTitle4.setIconTextGap(6);
            panel.add(sectionTitle4);
            panel.add(Box.createVerticalStrut(8));

            JPanel solBox = new RoundedPanel(8, COLOR_CARD_ALT);
            solBox.setLayout(new BoxLayout(solBox, BoxLayout.Y_AXIS));
            solBox.setBorder(new EmptyBorder(12, 15, 12, 15));
            solBox.setMaximumSize(new Dimension(550, Integer.MAX_VALUE));

            int stepNum = 1;
            for (String sol : advice.solutions) {
                JLabel item = new JLabel("<html><body style='width: 440px;'><b>Pasul " + (stepNum++) + ":</b> " + sol + "</body></html>");
                item.setFont(FONT_BODY);
                item.setForeground(COLOR_TEXT_PRIMARY);
                item.setBorder(new EmptyBorder(3, 0, 5, 0));
                solBox.add(item);
            }
            panel.add(solBox);
        }

        return panel;
    }

    // Custom Flat Rounded Panel subclass
    public static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color bgColor;

        public RoundedPanel(int radius, Color bgColor) {
            this.radius = radius;
            this.bgColor = bgColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Dimension arcs = new Dimension(radius, radius);
            int width = getWidth();
            int height = getHeight();
            Graphics2D graphics = (Graphics2D) g.create();
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            graphics.setColor(bgColor);
            graphics.fillRoundRect(0, 0, width, height, arcs.width, arcs.height);
            graphics.dispose();
        }
    }

    // Custom Flat Modern Button
    public static class ModernButton extends JButton {
        private final Color normalColor = COLOR_ACCENT;
        private final Color hoverColor = COLOR_ACCENT_HOVER;

        public ModernButton(String text, Icon icon) {
            super(text, icon);
            setFont(FONT_BODY_BOLD);
            setForeground(COLOR_SIDEBAR);
            setBackground(normalColor);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setIconTextGap(8);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            // Custom hover effects
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    setBackground(hoverColor);
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    setBackground(normalColor);
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Custom Badge Label
    public static class BadgeLabel extends JLabel {
        private final Color badgeColor;

        public BadgeLabel(String text, Color color) {
            super(text.toUpperCase());
            this.badgeColor = color;
            setFont(new Font("Segoe UI", Font.BOLD, 9));
            setForeground(COLOR_SIDEBAR);
            setBorder(new EmptyBorder(3, 8, 3, 8));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(badgeColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Vector Icon Renderer to avoid dependency on physical image assets
    public static class VectorIcon implements Icon {
        public enum Type { WRENCH, DOCUMENT, CLIPBOARD, SEARCH, SHIELD, WARNING }

        private final int size;
        private final Color color;
        private final Type type;

        public VectorIcon(int size, Color color, Type type) {
            this.size = size;
            this.color = color;
            this.type = type;
        }

        @Override
        public int getIconWidth() { return size; }
        @Override
        public int getIconHeight() { return size; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.translate(x, y);

            switch (type) {
                case WRENCH:
                    g2.setStroke(new BasicStroke(size / 6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(size / 4, size * 3 / 4, size * 3 / 4, size / 4);
                    g2.fillOval(size * 5 / 8, size / 8, size / 4, size / 4);
                    // Draw a cut in the circle to make it look like a wrench
                    g2.setColor(COLOR_SIDEBAR);
                    g2.drawLine(size * 3 / 4, size / 8, size * 7 / 8, size / 4);
                    break;
                case DOCUMENT:
                    g2.setStroke(new BasicStroke(size / 8f));
                    g2.drawRoundRect(2, 2, size - 4, size - 4, size / 6, size / 6);
                    g2.drawLine(size / 4, size / 3, size * 3 / 4, size / 3);
                    g2.drawLine(size / 4, size / 2, size * 3 / 4, size / 2);
                    g2.drawLine(size / 4, size * 2 / 3, size * 3 / 4, size * 2 / 3);
                    break;
                case CLIPBOARD:
                    g2.setStroke(new BasicStroke(size / 10f));
                    g2.drawRect(size / 4, size / 4, size / 2, size * 2 / 3);
                    g2.fillRect(size / 3, size / 10, size / 3, size / 6);
                    break;
                case SEARCH:
                    g2.setStroke(new BasicStroke(size / 8f));
                    int r = size * 3 / 5;
                    g2.drawOval(1, 1, r, r);
                    g2.drawLine(r - 2, r - 2, size - 2, size - 2);
                    break;
                case SHIELD:
                    int[] px = { size / 2, size - 2, size - 2, size / 2, 2, 2 };
                    int[] py = { 2, 4, size * 2 / 3, size - 2, size * 2 / 3, 4 };
                    g2.fillPolygon(px, py, 6);
                    break;
                case WARNING:
                    int[] tx = { size / 2, 2, size - 2 };
                    int[] ty = { 2, size - 2, size - 2 };
                    g2.setStroke(new BasicStroke(size / 10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawPolygon(tx, ty, 3);
                    // Point
                    g2.fillRect(size / 2 - 1, size / 3 + 1, 2, size / 3);
                    g2.fillOval(size / 2 - 1, size * 3 / 4, 2, 2);
                    break;
            }
            g2.dispose();
        }
    }
}
