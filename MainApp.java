import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MainApp extends JFrame {
    private QuizManager manager;

    // ==================== 现代 SaaS / EdTech 色彩系统 ====================
    private static final Color SIDEBAR_BG     = new Color(15, 23, 42);      // 深石板黑 #0F172A
    private static final Color SIDEBAR_HOVER  = new Color(30, 41, 59);      // 侧边悬停 #1E293B
    private static final Color CANVAS_BG      = new Color(248, 250, 252);   // 极浅灰白画布 #F8FAFC
    private static final Color CARD_BG        = Color.WHITE;                // 纯白卡片
    private static final Color BORDER_SUBTLE  = new Color(226, 232, 240);   // 细边框 #E2E8F0

    private static final Color PRIMARY        = new Color(79, 70, 229);     // 主题靛蓝 #4F46E5
    private static final Color PRIMARY_HOVER  = new Color(67, 56, 202);     // 靛蓝悬停 #4338CA
    private static final Color PRIMARY_SOFT   = new Color(238, 242, 255);   // 浅靛蓝底 #EEF2FF

    private static final Color EMERALD        = new Color(16, 185, 129);    // 翠绿 #10B981
    private static final Color EMERALD_HOVER  = new Color(5, 150, 105);
    private static final Color EMERALD_SOFT   = new Color(209, 250, 229);

    private static final Color ROSE           = new Color(225, 29, 72);     // 玫红 #E11D48
    private static final Color ROSE_HOVER     = new Color(190, 18, 60);
    private static final Color ROSE_SOFT      = new Color(255, 228, 230);

    private static final Color AMBER          = new Color(217, 119, 6);     // 琥珀金 #D97706
    private static final Color AMBER_SOFT     = new Color(254, 243, 199);

    private static final Color TEXT_PRIMARY   = new Color(15, 23, 42);      // 主文字 #0F172A
    private static final Color TEXT_SECONDARY = new Color(100, 116, 139);   // 次文字 #64748B

    // 测验运行时状态（严格使用纯数组）
    private Question[] currentQuiz;
    private String[] userAnswers;
    private int currentIndex = 0;

    // 导航与页面容器
    private CardLayout cardLayout;
    private JPanel pageContainer;
    private SidebarNavButton navQuiz, navBank, navHistory;
    private JLabel lblPageTitle, lblPageSubtitle;
    private JLabel lblKpiBank, lblKpiAttempts, lblKpiAvgScore;

    // 测验页面组件
    private JTextField txtStudentName;
    private JComboBox<String> cmbSubject;
    private JLabel lblQuestionCounter, lblQuestionBadge;
    private JTextArea txtPrompt;
    private JPanel optionsPanel, dotIndicatorPanel;
    private OptionCard[] optionCards;
    private ModernButton btnPrev, btnNext, btnSubmit;

    // 题库与成绩表格
    private DefaultTableModel bankModel, historyModel;
    private JTable bankTable;

    public MainApp() {
        manager = new QuizManager();
        setTitle("Smart Quiz & AI Study Tutor — FOP Track 1");
        setSize(1080, 720);
        setMinimumSize(new Dimension(960, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 1. 左侧现代导航栏
        add(createSidebar(), BorderLayout.WEST);

        // 2. 右侧主工作区（顶部KPI栏 + 卡片内容区）
        JPanel rightWorkspace = new JPanel(new BorderLayout());
        rightWorkspace.setBackground(CANVAS_BG);
        rightWorkspace.add(createTopHeader(), BorderLayout.NORTH);

        cardLayout = new CardLayout();
        pageContainer = new JPanel(cardLayout);
        pageContainer.setBackground(CANVAS_BG);
        pageContainer.setBorder(new EmptyBorder(16, 28, 24, 28));

        pageContainer.add(createQuizPage(), "QUIZ");
        pageContainer.add(createBankPage(), "BANK");
        pageContainer.add(createHistoryPage(), "HISTORY");

        rightWorkspace.add(pageContainer, BorderLayout.CENTER);
        add(rightWorkspace, BorderLayout.CENTER);

        refreshAllData();
        navigateTo("QUIZ");
    }

    // ==================== 1. 左侧边栏 ====================
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setBorder(new EmptyBorder(24, 16, 20, 16));

        // 品牌 Logo 区
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brandPanel.setOpaque(false);

        JPanel logoIcon = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(PRIMARY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
                FontMetrics fm = g2.getFontMetrics();
                String s = "Q";
                g2.drawString(s, (getWidth() - fm.stringWidth(s)) / 2, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        logoIcon.setPreferredSize(new Dimension(38, 38));
        logoIcon.setOpaque(false);

        JPanel brandText = new JPanel(new GridLayout(2, 1));
        brandText.setOpaque(false);
        JLabel appTitle = new JLabel("SmartQuiz AI");
        appTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        appTitle.setForeground(Color.WHITE);
        JLabel appSub = new JLabel("Study Tutor • Track 1");
        appSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        appSub.setForeground(new Color(148, 163, 184));
        brandText.add(appTitle);
        brandText.add(appSub);

        brandPanel.add(logoIcon);
        brandPanel.add(brandText);
        sidebar.add(brandPanel, BorderLayout.NORTH);

        // 导航菜单列表
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setOpaque(false);
        menuPanel.setBorder(new EmptyBorder(32, 0, 0, 0));

        JLabel menuSection = new JLabel("  WORKSPACE");
        menuSection.setFont(new Font("Segoe UI", Font.BOLD, 10));
        menuSection.setForeground(new Color(100, 116, 139));
        menuSection.setAlignmentX(Component.LEFT_ALIGNMENT);
        menuPanel.add(menuSection);
        menuPanel.add(Box.createVerticalStrut(10));

        navQuiz = new SidebarNavButton("Take Practice Quiz", "✎");
        navBank = new SidebarNavButton("Question Bank", "☰");
        navHistory = new SidebarNavButton("Score History", "★");

        navQuiz.addActionListener(e -> navigateTo("QUIZ"));
        navBank.addActionListener(e -> navigateTo("BANK"));
        navHistory.addActionListener(e -> navigateTo("HISTORY"));

        menuPanel.add(navQuiz);
        menuPanel.add(Box.createVerticalStrut(6));
        menuPanel.add(navBank);
        menuPanel.add(Box.createVerticalStrut(6));
        menuPanel.add(navHistory);

        sidebar.add(menuPanel, BorderLayout.CENTER);

        // 底部系统状态卡片
        RoundedPanel statusBox = new RoundedPanel(12, new Color(30, 41, 59), new Color(51, 65, 85));
        statusBox.setLayout(new GridLayout(3, 1, 0, 3));
        statusBox.setBorder(new EmptyBorder(12, 14, 12, 14));

        JLabel st1 = new JLabel("● System Ready");
        st1.setFont(new Font("Segoe UI", Font.BOLD, 11));
        st1.setForeground(EMERALD);
        JLabel st2 = new JLabel("Storage: Plain Arrays + .txt");
        st2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        st2.setForeground(new Color(203, 213, 225));
        JLabel st3 = new JLabel("AI Tutor: Active");
        st3.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        st3.setForeground(new Color(148, 163, 184));

        statusBox.add(st1);
        statusBox.add(st2);
        statusBox.add(st3);
        sidebar.add(statusBox, BorderLayout.SOUTH);

        return sidebar;
    }

    private void navigateTo(String page) {
        cardLayout.show(pageContainer, page);
        navQuiz.setActive("QUIZ".equals(page));
        navBank.setActive("BANK".equals(page));
        navHistory.setActive("HISTORY".equals(page));

        if ("QUIZ".equals(page)) {
            lblPageTitle.setText("Practice Quiz & AI Tutor");
            lblPageSubtitle.setText("Test your knowledge and get instant AI explanations for mistakes");
        } else if ("BANK".equals(page)) {
            lblPageTitle.setText("Question Bank Manager");
            lblPageSubtitle.setText("Add or remove MCQ and True/False questions persisted in questions.txt");
        } else {
            lblPageTitle.setText("Performance & Score History");
            lblPageSubtitle.setText("Track completed quiz sessions loaded from results.txt");
        }
    }

    // ==================== 2. 顶部标题与实时 KPI 栏 ====================
    private JPanel createTopHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CANVAS_BG);
        header.setBorder(new EmptyBorder(22, 28, 6, 28));

        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 2));
        titles.setOpaque(false);
        lblPageTitle = new JLabel("Practice Quiz & AI Tutor");
        lblPageTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblPageTitle.setForeground(TEXT_PRIMARY);

        lblPageSubtitle = new JLabel("Test your knowledge and get instant AI explanations for mistakes");
        lblPageSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblPageSubtitle.setForeground(TEXT_SECONDARY);

        titles.add(lblPageTitle);
        titles.add(lblPageSubtitle);
        header.add(titles, BorderLayout.WEST);

        // 右侧 3 个紧凑 KPI 胶囊
        JPanel kpiRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 2));
        kpiRow.setOpaque(false);

        lblKpiBank = new JLabel("0 Questions");
        lblKpiAttempts = new JLabel("0 Attempts");
        lblKpiAvgScore = new JLabel("Avg: --%");

        kpiRow.add(createKpiBadge("BANK", lblKpiBank, PRIMARY, PRIMARY_SOFT));
        kpiRow.add(createKpiBadge("SESSIONS", lblKpiAttempts, EMERALD, EMERALD_SOFT));
        kpiRow.add(createKpiBadge("ACCURACY", lblKpiAvgScore, AMBER, AMBER_SOFT));

        header.add(kpiRow, BorderLayout.EAST);
        return header;
    }

    private JPanel createKpiBadge(String tag, JLabel valueLabel, Color accent, Color bg) {
        RoundedPanel badge = new RoundedPanel(12, CARD_BG, BORDER_SUBTLE);
        badge.setLayout(new BorderLayout(8, 0));
        badge.setBorder(new EmptyBorder(8, 12, 8, 14));

        JLabel tagLbl = new JLabel(tag);
        tagLbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        tagLbl.setForeground(accent);
        tagLbl.setOpaque(true);
        tagLbl.setBackground(bg);
        tagLbl.setBorder(new EmptyBorder(3, 7, 3, 7));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        valueLabel.setForeground(TEXT_PRIMARY);

        badge.add(tagLbl, BorderLayout.WEST);
        badge.add(valueLabel, BorderLayout.CENTER);
        return badge;
    }

    // ==================== 3. 页面一：学生测验 ====================
    private JPanel createQuizPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);

        // 顶部配置卡片
        RoundedPanel setupCard = new RoundedPanel(16, CARD_BG, BORDER_SUBTLE);
        setupCard.setLayout(new BorderLayout(16, 0));
        setupCard.setBorder(new EmptyBorder(14, 20, 14, 20));

        JPanel leftBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftBar.setOpaque(false);

        leftBar.add(createLabel("Student Name:", Font.BOLD, 13, TEXT_PRIMARY));
        txtStudentName = createInput("Student1", 12);
        leftBar.add(txtStudentName);

        leftBar.add(createLabel("Subject:", Font.BOLD, 13, TEXT_PRIMARY));
        cmbSubject = new JComboBox<>(new String[]{"All", "Java", "Math", "Science"});
        cmbSubject.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbSubject.setBackground(Color.WHITE);
        cmbSubject.setPreferredSize(new Dimension(120, 34));
        leftBar.add(cmbSubject);

        ModernButton btnStart = new ModernButton("Start Quiz", PRIMARY, PRIMARY_HOVER, Color.WHITE);
        btnStart.addActionListener(e -> startQuiz());
        leftBar.add(btnStart);

        setupCard.add(leftBar, BorderLayout.WEST);

        // 右侧题目圆点进度指示器
        dotIndicatorPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 6));
        dotIndicatorPanel.setOpaque(false);
        setupCard.add(dotIndicatorPanel, BorderLayout.EAST);

        page.add(setupCard, BorderLayout.NORTH);

        // 中央题目大卡片
        RoundedPanel quizCard = new RoundedPanel(18, CARD_BG, BORDER_SUBTLE);
        quizCard.setLayout(new BorderLayout(0, 18));
        quizCard.setBorder(new EmptyBorder(24, 28, 24, 28));

        // 题头元数据栏
        JPanel metaRow = new JPanel(new BorderLayout());
        metaRow.setOpaque(false);

        lblQuestionBadge = new JLabel("READY TO BEGIN");
        lblQuestionBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblQuestionBadge.setForeground(PRIMARY);
        lblQuestionBadge.setOpaque(true);
        lblQuestionBadge.setBackground(PRIMARY_SOFT);
        lblQuestionBadge.setBorder(new EmptyBorder(5, 10, 5, 10));

        lblQuestionCounter = new JLabel("0 / 0");
        lblQuestionCounter.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblQuestionCounter.setForeground(TEXT_SECONDARY);

        metaRow.add(lblQuestionBadge, BorderLayout.WEST);
        metaRow.add(lblQuestionCounter, BorderLayout.EAST);

        txtPrompt = new JTextArea("Choose a subject from the bar above and click 'Start Quiz' to begin.");
        txtPrompt.setFont(new Font("Segoe UI", Font.BOLD, 18));
        txtPrompt.setForeground(TEXT_PRIMARY);
        txtPrompt.setOpaque(false);
        txtPrompt.setEditable(false);
        txtPrompt.setLineWrap(true);
        txtPrompt.setWrapStyleWord(true);
        txtPrompt.setBorder(new EmptyBorder(10, 0, 4, 0));

        JPanel topBlock = new JPanel(new BorderLayout());
        topBlock.setOpaque(false);
        topBlock.add(metaRow, BorderLayout.NORTH);
        topBlock.add(txtPrompt, BorderLayout.CENTER);
        quizCard.add(topBlock, BorderLayout.NORTH);

        // 动态选项区
        optionsPanel = new JPanel(new GridLayout(4, 1, 0, 12));
        optionsPanel.setOpaque(false);
        quizCard.add(optionsPanel, BorderLayout.CENTER);

        page.add(quizCard, BorderLayout.CENTER);

        // 底部导航与交卷栏
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);

        JPanel stepBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        stepBtns.setOpaque(false);
        btnPrev = new ModernButton("← Previous", new Color(226, 232, 240), new Color(203, 213, 225), TEXT_PRIMARY);
        btnNext = new ModernButton("Next →", new Color(226, 232, 240), new Color(203, 213, 225), TEXT_PRIMARY);
        btnPrev.setEnabled(false);
        btnNext.setEnabled(false);
        btnPrev.addActionListener(e -> moveQuestion(-1));
        btnNext.addActionListener(e -> moveQuestion(1));
        stepBtns.add(btnPrev);
        stepBtns.add(btnNext);

        btnSubmit = new ModernButton("Submit & Analyze with AI ✓", EMERALD, EMERALD_HOVER, Color.WHITE);
        btnSubmit.setEnabled(false);
        btnSubmit.addActionListener(e -> submitQuiz());

        footer.add(stepBtns, BorderLayout.WEST);
        footer.add(btnSubmit, BorderLayout.EAST);
        page.add(footer, BorderLayout.SOUTH);

        return page;
    }

    private void startQuiz() {
        String subject = (String) cmbSubject.getSelectedItem();
        try {
            currentQuiz = manager.getQuestionsBySubject(subject);
            userAnswers = new String[currentQuiz.length];
            currentIndex = 0;
            btnSubmit.setEnabled(true);
            renderQuestion();
        } catch (EmptyQuizException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "EmptyQuizException", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void renderQuestion() {
        Question q = currentQuiz[currentIndex];
        int total = currentQuiz.length;

        lblQuestionBadge.setText(q.getSubject().toUpperCase() + "  •  " + q.getQuestionType() + "  •  " + q.getPoints() + " PTS");
        lblQuestionCounter.setText("Question " + (currentIndex + 1) + " of " + total);
        txtPrompt.setText(q.getPrompt());

        refreshProgressDots();

        optionsPanel.removeAll();
        String saved = userAnswers[currentIndex];

        if (q instanceof MCQQuestion) {
            optionsPanel.setLayout(new GridLayout(4, 1, 0, 12));
            String[] opts = ((MCQQuestion) q).getOptions();
            String[] keys = {"A", "B", "C", "D"};
            optionCards = new OptionCard[4];

            for (int i = 0; i < 4; i++) {
                String k = keys[i];
                OptionCard card = new OptionCard(k, opts[i], k.equalsIgnoreCase(saved));
                card.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        selectOption(k);
                    }
                });
                optionCards[i] = card;
                optionsPanel.add(card);
            }
        } else {
            optionsPanel.setLayout(new GridLayout(2, 1, 0, 14));
            String[] vals = {"True", "False"};
            String[] badges = {"T", "F"};
            optionCards = new OptionCard[2];

            for (int i = 0; i < 2; i++) {
                String v = vals[i];
                OptionCard card = new OptionCard(badges[i], v, v.equalsIgnoreCase(saved));
                card.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        selectOption(v);
                    }
                });
                optionCards[i] = card;
                optionsPanel.add(card);
            }
        }

        btnPrev.setEnabled(currentIndex > 0);
        btnNext.setEnabled(currentIndex < total - 1);

        optionsPanel.revalidate();
        optionsPanel.repaint();
    }

    private void selectOption(String value) {
        userAnswers[currentIndex] = value;
        for (int i = 0; i < optionCards.length; i++) {
            boolean match = optionCards[i].getOptionValue().equalsIgnoreCase(value)
                    || optionCards[i].getBadgeText().equalsIgnoreCase(value);
            optionCards[i].setSelected(match);
        }
        refreshProgressDots();
    }

    private void refreshProgressDots() {
        dotIndicatorPanel.removeAll();
        if (currentQuiz == null) return;

        for (int i = 0; i < currentQuiz.length; i++) {
            final int idx = i;
            boolean isCurrent = (i == currentIndex);
            boolean isAnswered = (userAnswers[i] != null && !userAnswers[i].isEmpty());

            Color bg = isCurrent ? PRIMARY : (isAnswered ? EMERALD_SOFT : new Color(226, 232, 240));
            Color fg = isCurrent ? Color.WHITE : (isAnswered ? EMERALD_HOVER : TEXT_SECONDARY);

            JLabel dot = new JLabel(String.valueOf(i + 1), SwingConstants.CENTER) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(bg);
                    g2.fillOval(0, 0, getWidth(), getHeight());
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            dot.setPreferredSize(new Dimension(26, 26));
            dot.setFont(new Font("Segoe UI", Font.BOLD, 11));
            dot.setForeground(fg);
            dot.setCursor(new Cursor(Cursor.HAND_CURSOR));
            dot.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    currentIndex = idx;
                    renderQuestion();
                }
            });
            dotIndicatorPanel.add(dot);
        }
        dotIndicatorPanel.revalidate();
        dotIndicatorPanel.repaint();
    }

    private void moveQuestion(int delta) {
        int next = currentIndex + delta;
        if (next >= 0 && next < currentQuiz.length) {
            currentIndex = next;
            renderQuestion();
        }
    }

    private void submitQuiz() {
        try {
            for (int i = 0; i < currentQuiz.length; i++) {
                if (userAnswers[i] == null || userAnswers[i].isEmpty()) {
                    throw new UnansweredQuestionException("Question " + (i + 1) + " is still unanswered. Please select an option for every question.");
                }
            }

            int score = 0, total = 0;
            Question[] wrongQs = new Question[currentQuiz.length];
            String[] wrongAns = new String[currentQuiz.length];
            int wrongCount = 0;

            for (int i = 0; i < currentQuiz.length; i++) {
                total += currentQuiz[i].getPoints();
                if (currentQuiz[i].checkAnswer(userAnswers[i])) {
                    score += currentQuiz[i].getPoints();
                } else {
                    wrongQs[wrongCount] = currentQuiz[i];
                    wrongAns[wrongCount] = userAnswers[i];
                    wrongCount++;
                }
            }

            String student = txtStudentName.getText().trim().isEmpty() ? "Student" : txtStudentName.getText().trim();
            String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            manager.recordAttempt(new QuizAttempt(student, (String) cmbSubject.getSelectedItem(), score, total, time));
            refreshAllData();

            showCustomResultDialog(score, total, wrongQs, wrongAns, wrongCount);

        } catch (UnansweredQuestionException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "UnansweredQuestionException", JOptionPane.WARNING_MESSAGE);
        }
    }

    // ==================== 定制高颜值测验结果 & AI 辅导弹窗 ====================
    private void showCustomResultDialog(int score, int total, Question[] wrongQs, String[] wrongAns, int wrongCount) {
        JDialog dialog = new JDialog(this, "Quiz Assessment & AI Study Tutor", true);
        dialog.setSize(640, wrongCount == 0 ? 320 : 560);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(CANVAS_BG);
        dialog.setLayout(new BorderLayout());

        // 顶部成绩横幅
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(SIDEBAR_BG);
        banner.setBorder(new EmptyBorder(20, 24, 20, 24));

        int pct = total == 0 ? 0 : (int) Math.round((score * 100.0) / total);
        JLabel title = new JLabel(wrongCount == 0 ? "Perfect Score Achieved!" : "Quiz Completed — AI Analysis Ready");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Score: " + score + " / " + total + " pts (" + pct + "%)   •   Mistakes: " + wrongCount);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(wrongCount == 0 ? EMERALD : new Color(253, 224, 71));

        JPanel bannerText = new JPanel(new GridLayout(2, 1, 0, 4));
        bannerText.setOpaque(false);
        bannerText.add(title);
        bannerText.add(sub);
        banner.add(bannerText, BorderLayout.CENTER);
        dialog.add(banner, BorderLayout.NORTH);

        // 中央错题 AI 解析列表
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(CANVAS_BG);
        body.setBorder(new EmptyBorder(16, 20, 16, 20));

        if (wrongCount == 0) {
            RoundedPanel congrats = new RoundedPanel(14, CARD_BG, BORDER_SUBTLE);
            congrats.setLayout(new BorderLayout());
            congrats.setBorder(new EmptyBorder(24, 24, 24, 24));
            JLabel msg = new JLabel("<html><b>Flawless performance!</b> You answered every question correctly. No remediation needed.</html>");
            msg.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            congrats.add(msg, BorderLayout.CENTER);
            body.add(congrats);
        } else {
            for (int i = 0; i < wrongCount; i++) {
                RoundedPanel itemCard = new RoundedPanel(14, CARD_BG, BORDER_SUBTLE);
                itemCard.setLayout(new BorderLayout(0, 10));
                itemCard.setBorder(new EmptyBorder(16, 18, 16, 18));
                itemCard.setAlignmentX(Component.LEFT_ALIGNMENT);

                JLabel qLbl = new JLabel("<html><b>Q" + (i + 1) + ": " + wrongQs[i].getPrompt() + "</b></html>");
                qLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                qLbl.setForeground(TEXT_PRIMARY);

                JPanel compareRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
                compareRow.setOpaque(false);
                compareRow.add(createPill("Your Answer: " + wrongAns[i], ROSE, ROSE_SOFT));
                compareRow.add(createPill("Correct: " + wrongQs[i].getCorrectAnswer(), EMERALD_HOVER, EMERALD_SOFT));

                String aiText = AITutorService.explainWrongAnswer(wrongQs[i], wrongAns[i]);
                JTextArea aiArea = new JTextArea(aiText);
                aiArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                aiArea.setForeground(TEXT_PRIMARY);
                aiArea.setBackground(PRIMARY_SOFT);
                aiArea.setBorder(new EmptyBorder(10, 12, 10, 12));
                aiArea.setLineWrap(true);
                aiArea.setWrapStyleWord(true);
                aiArea.setEditable(false);

                JPanel topPart = new JPanel(new BorderLayout(0, 8));
                topPart.setOpaque(false);
                topPart.add(qLbl, BorderLayout.NORTH);
                topPart.add(compareRow, BorderLayout.CENTER);

                itemCard.add(topPart, BorderLayout.NORTH);
                itemCard.add(aiArea, BorderLayout.CENTER);

                body.add(itemCard);
                body.add(Box.createVerticalStrut(12));
            }
        }

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        dialog.add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 12));
        bottom.setBackground(CANVAS_BG);
        ModernButton closeBtn = new ModernButton("Done", PRIMARY, PRIMARY_HOVER, Color.WHITE);
        closeBtn.addActionListener(e -> dialog.dispose());
        bottom.add(closeBtn);
        dialog.add(bottom, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private JLabel createPill(String text, Color fg, Color bg) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(fg);
        lbl.setOpaque(true);
        lbl.setBackground(bg);
        lbl.setBorder(new EmptyBorder(4, 10, 4, 10));
        return lbl;
    }

    // ==================== 4. 页面二：题库管理 ====================
    private JPanel createBankPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);

        // 表格卡片
        RoundedPanel tableCard = new RoundedPanel(16, CARD_BG, BORDER_SUBTLE);
        tableCard.setLayout(new BorderLayout(0, 12));
        tableCard.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel tableHeaderRow = new JPanel(new BorderLayout());
        tableHeaderRow.setOpaque(false);
        tableHeaderRow.add(createLabel("Active Question Repository", Font.BOLD, 15, TEXT_PRIMARY), BorderLayout.WEST);

        ModernButton btnDelete = new ModernButton("Delete Selected", ROSE, ROSE_HOVER, Color.WHITE);
        tableHeaderRow.add(btnDelete, BorderLayout.EAST);
        tableCard.add(tableHeaderRow, BorderLayout.NORTH);

        bankModel = new DefaultTableModel(new String[]{"ID", "Type", "Subject", "Points", "Question Prompt", "Answer"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        bankTable = createPolishedTable(bankModel);
        bankTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        bankTable.getColumnModel().getColumn(1).setPreferredWidth(75);
        bankTable.getColumnModel().getColumn(2).setPreferredWidth(95);
        bankTable.getColumnModel().getColumn(3).setPreferredWidth(65);
        bankTable.getColumnModel().getColumn(4).setPreferredWidth(420);
        bankTable.getColumnModel().getColumn(5).setPreferredWidth(85);

        // 胶囊徽章渲染器
        bankTable.getColumnModel().getColumn(1).setCellRenderer(new BadgeCellRenderer());
        bankTable.getColumnModel().getColumn(2).setCellRenderer(new BadgeCellRenderer());

        JScrollPane scroll = new JScrollPane(bankTable);
        scroll.setBorder(new LineBorder(BORDER_SUBTLE, 1));
        tableCard.add(scroll, BorderLayout.CENTER);
        page.add(tableCard, BorderLayout.CENTER);

        // 底部新增表单卡片
        RoundedPanel formCard = new RoundedPanel(16, CARD_BG, BORDER_SUBTLE);
        formCard.setLayout(new BorderLayout(0, 12));
        formCard.setBorder(new EmptyBorder(18, 20, 18, 20));
        formCard.add(createLabel("+ Create New Question", Font.BOLD, 14, PRIMARY), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 4, 14, 12));
        grid.setOpaque(false);

        JTextField fId = createInput("Q05", 8);
        JComboBox<String> fType = new JComboBox<>(new String[]{"MCQ", "TF"});
        fType.setBackground(Color.WHITE);
        JTextField fSub = createInput("Java", 8);
        JTextField fPts = createInput("10", 8);
        JTextField fPrompt = createInput("", 16);
        JTextField fOpts = createInput("OptA;OptB;OptC;OptD", 16);
        JTextField fAns = createInput("A", 8);

        // 智能联动：选择 TF 时自动禁用选项栏
        fType.addActionListener(e -> {
            boolean isMcq = "MCQ".equals(fType.getSelectedItem());
            fOpts.setEnabled(isMcq);
            fOpts.setBackground(isMcq ? Color.WHITE : CANVAS_BG);
            fAns.setText(isMcq ? "A" : "True");
        });

        grid.add(labeledField("Question ID", fId));
        grid.add(labeledField("Question Type", fType));
        grid.add(labeledField("Subject", fSub));
        grid.add(labeledField("Points", fPts));
        grid.add(labeledField("Question Prompt", fPrompt));
        grid.add(labeledField("MCQ Options (; separated)", fOpts));
        grid.add(labeledField("Correct Answer (A-D / True-False)", fAns));

        ModernButton btnAdd = new ModernButton("Save to Question Bank", PRIMARY, PRIMARY_HOVER, Color.WHITE);
        grid.add(labeledField("Action", btnAdd));

        formCard.add(grid, BorderLayout.CENTER);
        page.add(formCard, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> {
            try {
                int pts = Integer.parseInt(fPts.getText().trim());
                String type = (String) fType.getSelectedItem();
                Question q;
                if ("MCQ".equals(type)) {
                    String[] opts = fOpts.getText().split(";");
                    if (opts.length != 4) {
                        throw new InvalidQuestionFormatException("MCQ must contain exactly 4 options separated by ';'.");
                    }
                    q = new MCQQuestion(fId.getText().trim(), fSub.getText().trim(), fPrompt.getText().trim(), opts, fAns.getText().trim(), pts);
                } else {
                    q = new TrueFalseQuestion(fId.getText().trim(), fSub.getText().trim(), fPrompt.getText().trim(), fAns.getText().trim(), pts);
                }
                manager.addQuestion(q);
                refreshAllData();
                fPrompt.setText("");
                JOptionPane.showMessageDialog(this, "Question saved to questions.txt!", "Saved", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Points must be a valid integer.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            } catch (InvalidQuestionFormatException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "InvalidQuestionFormatException", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnDelete.addActionListener(e -> {
            int row = bankTable.getSelectedRow();
            if (row >= 0) {
                String id = (String) bankModel.getValueAt(row, 0);
                manager.deleteQuestion(id);
                refreshAllData();
            } else {
                JOptionPane.showMessageDialog(this, "Please select a row to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });

        return page;
    }

    // ==================== 5. 页面三：历史成绩 ====================
    private JPanel createHistoryPage() {
        RoundedPanel card = new RoundedPanel(16, CARD_BG, BORDER_SUBTLE);
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(20, 22, 20, 22));

        card.add(createLabel("Completed Quiz Sessions (results.txt)", Font.BOLD, 16, TEXT_PRIMARY), BorderLayout.NORTH);

        historyModel = new DefaultTableModel(new String[]{"Student Name", "Subject", "Score Earned", "Total Points", "Completed At"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = createPolishedTable(historyModel);
        table.getColumnModel().getColumn(1).setCellRenderer(new BadgeCellRenderer());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(BORDER_SUBTLE, 1));
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    // ==================== 6. 数据刷新（纯数组遍历） ====================
    private void refreshAllData() {
        Question[] questions = manager.getAllQuestions();
        QuizAttempt[] attempts = manager.getAllAttempts();

        // 1. 刷新题库表格
        bankModel.setRowCount(0);
        for (int i = 0; i < questions.length; i++) {
            bankModel.addRow(new Object[]{
                    questions[i].getId(), questions[i].getQuestionType(),
                    questions[i].getSubject(), questions[i].getPoints(),
                    questions[i].getPrompt(), questions[i].getCorrectAnswer()
            });
        }

        // 2. 动态同步学科下拉框（用纯数组去重，严禁使用 Set/List）
        String[] tempSubjects = new String[questions.length + 4];
        int subCount = 0;
        tempSubjects[subCount++] = "All";
        tempSubjects[subCount++] = "Java";
        tempSubjects[subCount++] = "Math";
        tempSubjects[subCount++] = "Science";

        for (int i = 0; i < questions.length; i++) {
            String s = questions[i].getSubject();
            boolean exists = false;
            for (int j = 0; j < subCount; j++) {
                if (tempSubjects[j].equalsIgnoreCase(s)) {
                    exists = true;
                    break;
                }
            }
            if (!exists && subCount < tempSubjects.length) {
                tempSubjects[subCount++] = s;
            }
        }
        String currentSelected = (String) cmbSubject.getSelectedItem();
        cmbSubject.removeAllItems();
        for (int i = 0; i < subCount; i++) {
            cmbSubject.addItem(tempSubjects[i]);
        }
        if (currentSelected != null) cmbSubject.setSelectedItem(currentSelected);

        // 3. 刷新成绩表格与 KPI
        historyModel.setRowCount(0);
        int earnedSum = 0, possibleSum = 0;
        for (int i = 0; i < attempts.length; i++) {
            earnedSum += attempts[i].getScore();
            possibleSum += attempts[i].getTotalPoints();
            historyModel.addRow(new Object[]{
                    attempts[i].getStudentName(), attempts[i].getSubject(),
                    attempts[i].getScore(), attempts[i].getTotalPoints(),
                    attempts[i].getTimestamp()
            });
        }

        lblKpiBank.setText(questions.length + " Questions");
        lblKpiAttempts.setText(attempts.length + " Sessions");
        if (possibleSum > 0) {
            int avg = (int) Math.round((earnedSum * 100.0) / possibleSum);
            lblKpiAvgScore.setText("Avg: " + avg + "%");
        } else {
            lblKpiAvgScore.setText("Avg: --%");
        }
    }

    // ==================== 7. 通用 UI 工具方法 ====================
    private JLabel createLabel(String text, int style, int size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", style, size));
        l.setForeground(color);
        return l;
    }

    private JTextField createInput(String def, int cols) {
        JTextField tf = new JTextField(def, cols);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setForeground(TEXT_PRIMARY);
        tf.setBorder(new CompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
        return tf;
    }

    private JPanel labeledField(String title, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        p.add(createLabel(title, Font.BOLD, 11, TEXT_SECONDARY), BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private JTable createPolishedTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setRowHeight(36);
        t.setGridColor(BORDER_SUBTLE);
        t.setShowVerticalLines(false);
        t.setSelectionBackground(PRIMARY_SOFT);
        t.setSelectionForeground(TEXT_PRIMARY);

        JTableHeader h = t.getTableHeader();
        h.setFont(new Font("Segoe UI", Font.BOLD, 12));
        h.setBackground(CANVAS_BG);
        h.setForeground(TEXT_SECONDARY);
        h.setPreferredSize(new Dimension(0, 38));
        h.setBorder(new MatteBorder(0, 0, 1, 0, BORDER_SUBTLE));
        return t;
    }

    // ==================== 8. 自绘高质感 Swing 组件类 ====================

    // 圆角抗锯齿卡片面板
    static class RoundedPanel extends JPanel {
        private int radius;
        private Color bg, borderColor;

        public RoundedPanel(int radius, Color bg, Color borderColor) {
            this.radius = radius;
            this.bg = bg;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // 现代扁平圆角按钮（带悬停变色）
    static class ModernButton extends JButton {
        private Color normalBg, hoverBg, currentBg;

        public ModernButton(String text, Color bg, Color hover, Color fg) {
            super(text);
            this.normalBg = bg;
            this.hoverBg = hover;
            this.currentBg = bg;
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setForeground(fg);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorder(new EmptyBorder(9, 18, 9, 18));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) { currentBg = hoverBg; repaint(); }
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    currentBg = normalBg; repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isEnabled() ? currentBg : new Color(203, 213, 225));
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // 侧边栏导航按钮
    static class SidebarNavButton extends JButton {
        private boolean active = false;

        public SidebarNavButton(String text, String iconSymbol) {
            super("  " + iconSymbol + "   " + text);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setHorizontalAlignment(SwingConstants.LEFT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setPreferredSize(new Dimension(200, 42));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorder(new EmptyBorder(0, 12, 0, 12));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setForeground(new Color(148, 163, 184));
        }

        public void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Color.WHITE : new Color(148, 163, 184));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g2.setColor(PRIMARY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            } else if (getModel().isRollover()) {
                g2.setColor(SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // 带圆形字母徽章的互动答题选项卡
    static class OptionCard extends JPanel {
        private String badgeText, optionValue;
        private boolean selected, hovered;

        public OptionCard(String badgeText, String optionValue, boolean selected) {
            this.badgeText = badgeText;
            this.optionValue = optionValue;
            this.selected = selected;
            setOpaque(false);
            setLayout(new BorderLayout(16, 0));
            setBorder(new EmptyBorder(12, 18, 12, 18));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            JLabel circleBadge = new JLabel(badgeText, SwingConstants.CENTER) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(OptionCard.this.selected ? PRIMARY : new Color(226, 232, 240));
                    g2.fillOval(0, 0, getWidth(), getHeight());
                    g2.dispose();
                    setForeground(OptionCard.this.selected ? Color.WHITE : TEXT_PRIMARY);
                    super.paintComponent(g);
                }
            };
            circleBadge.setPreferredSize(new Dimension(32, 32));
            circleBadge.setFont(new Font("Segoe UI", Font.BOLD, 13));

            JLabel textLbl = new JLabel(optionValue);
            textLbl.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            textLbl.setForeground(TEXT_PRIMARY);

            add(circleBadge, BorderLayout.WEST);
            add(textLbl, BorderLayout.CENTER);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override
                public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        public void setSelected(boolean selected) {
            this.selected = selected;
            repaint();
        }

        public String getBadgeText() { return badgeText; }
        public String getOptionValue() { return optionValue; }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(selected ? PRIMARY_SOFT : (hovered ? CANVAS_BG : Color.WHITE));
            g2.fill(new RoundRectangle2D.Double(1, 1, getWidth() - 2, getHeight() - 2, 14, 14));

            g2.setStroke(new BasicStroke(selected ? 2f : 1f));
            g2.setColor(selected ? PRIMARY : (hovered ? new Color(148, 163, 184) : BORDER_SUBTLE));
            g2.draw(new RoundRectangle2D.Double(1, 1, getWidth() - 2, getHeight() - 2, 14, 14));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // 表格胶囊标签渲染器
    static class BadgeCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            String text = value == null ? "" : value.toString();
            JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
            wrapper.setBackground(isSelected ? PRIMARY_SOFT : Color.WHITE);

            JLabel pill = new JLabel(text);
            pill.setFont(new Font("Segoe UI", Font.BOLD, 11));
            pill.setOpaque(true);
            pill.setBorder(new EmptyBorder(3, 9, 3, 9));

            if ("MCQ".equalsIgnoreCase(text)) {
                pill.setForeground(PRIMARY);
                pill.setBackground(PRIMARY_SOFT);
            } else if ("TF".equalsIgnoreCase(text)) {
                pill.setForeground(AMBER);
                pill.setBackground(AMBER_SOFT);
            } else {
                pill.setForeground(EMERALD_HOVER);
                pill.setBackground(EMERALD_SOFT);
            }
            wrapper.add(pill);
            return wrapper;
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new MainApp().setVisible(true));
    }
}