package GUI;

import abilities.Ability;
import effects.StatusEffect;
import model.Character;
import model.Warrior;
import model.Mage;
import model.Archer;
import multiplayer.Player;
import util.CharacterFactory;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Single-file GUI wrapper for the existing OOP Battle Arena.
 * All existing classes remain untouched — this is purely presentation layer.
 */
public class BattleArenaGUI extends JFrame {

    // === COLOR PALETTE ===
    private static final Color DARK_BG      = new Color(18, 18, 28);
    private static final Color PANEL_BG     = new Color(28, 28, 42);
    private static final Color ACCENT_GOLD  = new Color(212, 175, 55);
    private static final Color ACCENT_RED   = new Color(200, 60, 60);
    private static final Color ACCENT_BLUE  = new Color(80, 140, 220);
    private static final Color ACCENT_GREEN = new Color(60, 180, 100);
    private static final Color TEXT_LIGHT   = new Color(220, 220, 230);
    private static final Color TEXT_DIM     = new Color(140, 140, 160);
    private static final Color HP_GREEN     = new Color(60, 180, 80);
    private static final Color HP_YELLOW    = new Color(220, 200, 60);
    private static final Color HP_RED       = new Color(220, 60, 60);
    private static final Color MP_BLUE      = new Color(80, 140, 220);

    // === FONTS ===
    private final Font titleFont  = new Font("Georgia", Font.BOLD, 42);
    private final Font headerFont = new Font("Georgia", Font.BOLD, 24);
    private final Font bodyFont   = new Font("Segoe UI", Font.PLAIN, 16);
    private final Font smallFont  = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font logFont    = new Font("Consolas", Font.PLAIN, 14);

    // === CARD LAYOUT SCREENS ===
    private final CardLayout cards;
    private final JPanel cardPanel;
    private JPanel menuPanel, selectPanel, battlePanel, victoryPanel;

    // === GAME STATE ===
    private Player p1, p2;
    private boolean aiMode;
    private int round = 0;
    private boolean battleOver = false;
    private boolean waitingForInput = false;
    private boolean p1Turn = true;
    private static final int MAX_ROUNDS = 20;

    // === BATTLE UI ===
    private JLabel roundLabel, turnIndicator;
    private CharacterDisplay leftDisplay, rightDisplay;
    private JTextPane battleLog;
    private StyledDocument logDoc;
    private JPanel actionPanel;
    private List<JButton> abilityButtons;
    private JButton attackBtn;

    // === SELECTION STATE ===
    private int currentPlayer = 1;
    private int selectedClassIndex = -1; // 0=Warrior, 1=Mage, 2=Archer
    private JTextField nameField, charNameField;
    private JLabel selectTitle;
    private JPanel[] classCards = new JPanel[3];
    private Color[] classColors = {new Color(180,60,60), new Color(60,100,180), new Color(60,150,80)};
    private String[] classNames = {"warrior", "mage", "archer"};

    public BattleArenaGUI() {
        setTitle("⚔ Battle Arena ⚔");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(DARK_BG);

        cards = new CardLayout();
        cardPanel = new JPanel(cards);
        cardPanel.setBackground(DARK_BG);

        buildMenuScreen();
        buildSelectScreen();
        buildBattleScreen();
        buildVictoryScreen();

        cardPanel.add(menuPanel, "MENU");
        cardPanel.add(selectPanel, "SELECT");
        cardPanel.add(battlePanel, "BATTLE");
        cardPanel.add(victoryPanel, "VICTORY");

        add(cardPanel);
        showMenu();
    }

    // ==================== MENU SCREEN ====================
    private void buildMenuScreen() {
        menuPanel = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, DARK_BG, 0, getHeight(), new Color(25, 20, 35));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(212, 175, 55, 40));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRect(30, 30, getWidth() - 60, getHeight() - 60);
                g2.setColor(new Color(212, 175, 55, 20));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRect(40, 40, getWidth() - 80, getHeight() - 80);
            }
        };
        menuPanel.setBackground(DARK_BG);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(20, 0, 20, 0);

        final float[] glow = {0f};
        JLabel title = new JLabel("⚔  BATTLE ARENA  ⚔", SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int glowAlpha = (int)(80 + 60 * Math.sin(glow[0]));
                g2.setColor(new Color(212, 175, 55, glowAlpha));
                g2.setFont(titleFont);
                FontMetrics fm = g2.getFontMetrics();
                String text = getText();
                int x = (getWidth() - fm.stringWidth(text)) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                for (int i = 4; i > 0; i--) {
                    g2.setColor(new Color(212, 175, 55, glowAlpha / (i + 1)));
                    g2.drawString(text, x - i, y);
                    g2.drawString(text, x + i, y);
                }
                g2.setColor(ACCENT_GOLD);
                g2.drawString(text, x, y);
                g2.dispose();
            }
        };
        title.setFont(titleFont);
        title.setPreferredSize(new Dimension(600, 80));
        gbc.gridy = 0;
        menuPanel.add(title, gbc);

        Timer glowTimer = new Timer(50, e -> {
            glow[0] += 0.15f;
            title.repaint();
        });
        glowTimer.start();

        JLabel subtitle = new JLabel("Multiplayer OOP Battle Game", SwingConstants.CENTER);
        subtitle.setFont(bodyFont);
        subtitle.setForeground(TEXT_DIM);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 60, 0);
        menuPanel.add(subtitle, gbc);

        JPanel btnPanel = new JPanel(new GridLayout(3, 1, 0, 20));
        btnPanel.setOpaque(false);
        btnPanel.add(createStyledButton("⚔  Player vs AI", ACCENT_GOLD, () -> { aiMode = true; showSelect(); }));
        btnPanel.add(createStyledButton("⚔  Player vs Player", ACCENT_BLUE, () -> { aiMode = false; showSelect(); }));
        btnPanel.add(createStyledButton("✖  Exit", ACCENT_RED, () -> System.exit(0)));

        gbc.gridy = 2;
        gbc.insets = new Insets(20, 0, 20, 0);
        menuPanel.add(btnPanel, gbc);
    }

    // ==================== CHARACTER SELECT ====================
    private void buildSelectScreen() {
        selectPanel = new JPanel(new BorderLayout());
        selectPanel.setBackground(DARK_BG);
        selectPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        selectTitle = new JLabel("Player 1 — Choose Your Fighter", SwingConstants.CENTER);
        selectTitle.setFont(titleFont);
        selectTitle.setForeground(ACCENT_GOLD);
        selectPanel.add(selectTitle, BorderLayout.NORTH);

        JPanel cardsHolder = new JPanel(new GridLayout(1, 3, 25, 0));
        cardsHolder.setOpaque(false);
        cardsHolder.setBorder(BorderFactory.createEmptyBorder(30, 0, 20, 0));

        classCards[0] = createCharCard("WARRIOR", "⚔", classColors[0], 150, 60, 22, 12, 8, "Iron Will", 0);
        classCards[1] = createCharCard("MAGE", "🔥", classColors[1], 90, 120, 30, 4, 12, "Mana Flow", 1);
        classCards[2] = createCharCard("ARCHER", "🏹", classColors[2], 110, 80, 25, 7, 18, "Quick Reflexes", 2);

        for (JPanel card : classCards) cardsHolder.add(card);
        selectPanel.add(cardsHolder, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setOpaque(false);

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        inputPanel.setOpaque(false);
        nameField = createStyledTextField(15);
        charNameField = createStyledTextField(15);
        inputPanel.add(makeLabel("Player Name:"));
        inputPanel.add(nameField);
        inputPanel.add(makeLabel("Character Name:"));
        inputPanel.add(charNameField);
        bottom.add(inputPanel);

        JPanel confirmPanel = new JPanel();
        confirmPanel.setOpaque(false);
        confirmPanel.add(createStyledButton("✓ CONFIRM SELECTION", ACCENT_GREEN, () -> confirmSelection()));
        bottom.add(confirmPanel);

        JPanel backPanel = new JPanel();
        backPanel.setOpaque(false);
        JButton backBtn = new JButton("← Back to Menu");
        backBtn.setFont(smallFont);
        backBtn.setForeground(TEXT_DIM);
        backBtn.setBackground(DARK_BG);
        backBtn.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        backBtn.setFocusPainted(false);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> showMenu());
        backPanel.add(backBtn);
        bottom.add(backPanel);

        selectPanel.add(bottom, BorderLayout.SOUTH);
    }

    private JPanel createCharCard(String className, String emoji, Color themeColor,
                                   int hp, int mp, int atk, int def, int spd, String passive, int index) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean selected = (selectedClassIndex == index);
                Color bg = selected ? themeColor.darker() : PANEL_BG;
                GradientPaint gp = new GradientPaint(0, 0, bg, 0, getHeight(), bg.darker());
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                Color borderColor = selected ? themeColor.brighter() : new Color(80, 80, 100);
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(selected ? 3f : 2f));
                g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 20, 20);
                if (selected) {
                    g2.setColor(new Color(themeColor.getRed(), themeColor.getGreen(), themeColor.getBlue(), 40));
                    g2.setStroke(new BasicStroke(8f));
                    g2.drawRoundRect(4, 4, getWidth() - 8, getHeight() - 8, 20, 20);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setPreferredSize(new Dimension(280, 380));
        card.setOpaque(false);
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                selectedClassIndex = index;
                for (JPanel c : classCards) c.repaint();
            }
        });

        JPanel inner = new JPanel(new BorderLayout());
        inner.setOpaque(false);
        inner.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        JLabel nameLabel = new JLabel(className, SwingConstants.CENTER);
        nameLabel.setFont(new Font("Georgia", Font.BOLD, 26));
        nameLabel.setForeground(Color.WHITE);
        inner.add(nameLabel, BorderLayout.NORTH);

        JLabel emojiLabel = new JLabel(emoji, SwingConstants.CENTER);
        emojiLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 72));
        inner.add(emojiLabel, BorderLayout.CENTER);

        JPanel statsPanel = new JPanel(new GridLayout(6, 1, 0, 4));
        statsPanel.setOpaque(false);
        statsPanel.add(makeStatLabel("❤ HP: " + hp));
        statsPanel.add(makeStatLabel("💧 MP: " + mp));
        statsPanel.add(makeStatLabel("⚔ ATK: " + atk));
        statsPanel.add(makeStatLabel("🛡 DEF: " + def));
        statsPanel.add(makeStatLabel("💨 SPD: " + spd));
        statsPanel.add(makeStatLabel("✦ Passive: " + passive));
        inner.add(statsPanel, BorderLayout.SOUTH);

        card.add(inner);
        return card;
    }

    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(bodyFont);
        lbl.setForeground(TEXT_DIM);
        return lbl;
    }

    private JLabel makeStatLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(smallFont);
        lbl.setForeground(new Color(200, 200, 210));
        return lbl;
    }

    private JTextField createStyledTextField(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setFont(bodyFont);
        tf.setBackground(PANEL_BG);
        tf.setForeground(TEXT_LIGHT);
        tf.setCaretColor(TEXT_LIGHT);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT_GOLD, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        return tf;
    }

    private void confirmSelection() {
        if (selectedClassIndex < 0) {
            JOptionPane.showMessageDialog(this, "Select a character class!", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String name = nameField.getText().trim();
        String charName = charNameField.getText().trim();
        if (name.isEmpty() || charName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter both names!", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String classType = classNames[selectedClassIndex];

        if (currentPlayer == 1) {
            p1 = new Player("P1", name);
            p1.assignCharacter(CharacterFactory.create(classType, charName));

            if (aiMode) {
                String[] classes = {"warrior", "mage", "archer"};
                String aiClass = classes[(int)(Math.random() * 3)];
                p2 = new Player("AI", "CPU");
                p2.assignCharacter(CharacterFactory.create(aiClass, "Shadow_" + aiClass));
                showBattle();
            } else {
                currentPlayer = 2;
                selectTitle.setText("Player 2 — Choose Your Fighter");
                selectedClassIndex = -1;
                for (JPanel c : classCards) c.repaint();
                nameField.setText("");
                charNameField.setText("");
            }
        } else {
            p2 = new Player("P2", name);
            p2.assignCharacter(CharacterFactory.create(classType, charName));
            showBattle();
        }
    }

    // ==================== BATTLE SCREEN ====================
    private void buildBattleScreen() {
        battlePanel = new JPanel(new BorderLayout());
        battlePanel.setBackground(DARK_BG);
        battlePanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        roundLabel = new JLabel("ROUND 1", SwingConstants.CENTER);
        roundLabel.setFont(new Font("Georgia", Font.BOLD, 28));
        roundLabel.setForeground(ACCENT_GOLD);
        topPanel.add(roundLabel, BorderLayout.CENTER);

        turnIndicator = new JLabel("⚔ BATTLE READY ⚔", SwingConstants.CENTER);
        turnIndicator.setFont(headerFont);
        turnIndicator.setForeground(TEXT_DIM);
        topPanel.add(turnIndicator, BorderLayout.SOUTH);
        topPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        battlePanel.add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setOpaque(false);

        JPanel charsPanel = new JPanel(new GridLayout(1, 2, 30, 0));
        charsPanel.setOpaque(false);
        leftDisplay = new CharacterDisplay();
        rightDisplay = new CharacterDisplay();
        charsPanel.add(leftDisplay);
        charsPanel.add(rightDisplay);
        centerPanel.add(charsPanel, BorderLayout.NORTH);

        battleLog = new JTextPane();
        battleLog.setEditable(false);
        battleLog.setBackground(new Color(22, 22, 32));
        battleLog.setFont(logFont);
        logDoc = battleLog.getStyledDocument();

        JScrollPane logScroll = new JScrollPane(battleLog);
        logScroll.setPreferredSize(new Dimension(0, 200));
        logScroll.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 80), 1),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        centerPanel.add(logScroll, BorderLayout.CENTER);
        battlePanel.add(centerPanel, BorderLayout.CENTER);

        actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        actionPanel.setOpaque(false);
        actionPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        battlePanel.add(actionPanel, BorderLayout.SOUTH);
    }

    public void startBattle() {
        round = 0;
        battleOver = false;
        waitingForInput = false;
        p1Turn = true;

        leftDisplay.setCharacter(p1.getCharacter(), p1.getUsername());
        rightDisplay.setCharacter(p2.getCharacter(), p2.getUsername());

        battleLog.setText("");
        logBattle("⚔ BATTLE START: " + p1.getCharacter().getName() + " vs " + p2.getCharacter().getName() + " ⚔", "gold");
        logBattle("", "normal");

        buildActionButtons();
        setButtonsEnabled(false);

        Timer startTimer = new Timer(800, e -> {
            ((Timer)e.getSource()).stop();
            nextRound();
        });
        startTimer.setRepeats(false);
        startTimer.start();
    }

    private void nextRound() {
        if (battleOver || round >= MAX_ROUNDS) { endBattle(); return; }
        round++;
        roundLabel.setText("ROUND " + round);
        logBattle("── ROUND " + round + " ──", "header");

        Character c1 = p1.getCharacter();
        Character c2 = p2.getCharacter();

        c1.accumulateActionPoints();
        c2.accumulateActionPoints();

        resolveSpeedBonus(c1, c2);
        if (checkBattleOver()) return;

        logBattle("[PASSIVES]", "header");
        c1.applyPassive(c2);
        c2.applyPassive(c1);
        updateDisplays();
        if (checkBattleOver()) return;

        logBattle("[STATUS EFFECTS]", "header");
        c1.tickEffects();
        c2.tickEffects();
        updateDisplays();
        if (checkBattleOver()) return;

        c1.getAbilities().forEach(Ability::tickCooldown);
        c2.getAbilities().forEach(Ability::tickCooldown);
        updateDisplays();

        p1Turn = true;
        startPlayerTurn(p1, p2);
    }

    private void resolveSpeedBonus(Character c1, Character c2) {
        if (c1.hasExtraAction()) {
            c1.consumeActionPoints();
            logBattle("[SPEED BONUS] " + c1.getName() + " acts first!", "speed");
            performBasicAttack(c1, c2);
        }
        if (c2.hasExtraAction() && c2.isAlive()) {
            c2.consumeActionPoints();
            logBattle("[SPEED BONUS] " + c2.getName() + " also gets a speed action!", "speed");
            performBasicAttack(c2, c1);
        }
    }

    private void startPlayerTurn(Player player, Player opponent) {
        Character self = player.getCharacter();
        Character opp = opponent.getCharacter();

        if (!self.isAlive()) {
            if (p1Turn) { p1Turn = false; startPlayerTurn(p2, p1); }
            else { endBattle(); }
            return;
        }

        if (effects.StunEffect.isStunned(self)) {
            logBattle(self.getName() + " is STUNNED and cannot act!", "stun");
            if (p1Turn) { p1Turn = false; delayThen(() -> startPlayerTurn(p2, p1), 600); }
            else { delayThen(() -> nextRound(), 600); }
            return;
        }

        turnIndicator.setText("⚔ " + player.getUsername().toUpperCase() + "'S TURN ⚔");
        turnIndicator.setForeground(p1Turn ? ACCENT_BLUE : ACCENT_RED);

        if (p1Turn || !aiMode) {
            waitingForInput = true;
            updateActionButtons(self);
            setButtonsEnabled(true);
        } else {
            setButtonsEnabled(false);
            delayThen(() -> performAiTurn(player, opponent), 1000);
        }
    }

    private void performPlayerAction(int actionIndex) {
        if (!waitingForInput || battleOver) return;
        waitingForInput = false;
        setButtonsEnabled(false);

        Character self = p1Turn ? p1.getCharacter() : p2.getCharacter();
        Character opponent = p1Turn ? p2.getCharacter() : p1.getCharacter();

        if (actionIndex == 0) {
            logBattle(self.getName() + " uses Basic Attack!", "action");
            performBasicAttack(self, opponent);
        } else {
            Ability ability = self.getAbilities().get(actionIndex - 1);
            if (ability.isReady() && self.getMana() >= ability.getManaCost()) {
                logBattle(self.getName() + " uses " + ability.getName() + "!", "ability");
                Character target = ability.getTargetType() == Ability.TargetType.SELF ? self : opponent;
                ability.use(self, target);
            } else {
                logBattle("Ability unavailable! Basic attack instead.", "warning");
                performBasicAttack(self, opponent);
            }
        }

        updateDisplays();
        if (checkBattleOver()) return;

        if (p1Turn) { p1Turn = false; delayThen(() -> startPlayerTurn(p2, p1), 800); }
        else { delayThen(() -> nextRound(), 800); }
    }

    private void performAiTurn(Player ai, Player opponent) {
        Character self = ai.getCharacter();
        Character opp = opponent.getCharacter();

        List<Ability> ready = new ArrayList<>();
        for (Ability a : self.getAbilities()) {
            if (a.isReady() && self.getMana() >= a.getManaCost()) ready.add(a);
        }

        if (!ready.isEmpty() && Math.random() < 0.70) {
            Ability pick = ready.get(new Random().nextInt(ready.size()));
            Character target = pick.getTargetType() == Ability.TargetType.SELF ? self : opp;
            logBattle(self.getName() + " uses " + pick.getName() + "!", "ability");
            pick.use(self, target);
        } else {
            logBattle(self.getName() + " uses Basic Attack!", "action");
            performBasicAttack(self, opp);
        }

        updateDisplays();
        if (checkBattleOver()) return;
        delayThen(() -> nextRound(), 800);
    }

    private void performBasicAttack(Character attacker, Character defender) {
        boolean crit = Math.random() < 0.15;
        int dmg = crit ? (int)(attacker.getAttackPower() * 1.5) : attacker.getAttackPower();
        if (crit) logBattle("★ CRITICAL HIT!", "crit");
        logBattle(attacker.getName() + " attacks " + defender.getName() + " for " + dmg + " damage!", "attack");
        defender.takeDamage(dmg);
    }

    private boolean checkBattleOver() {
        updateDisplays();
        if (!p1.getCharacter().isAlive() || !p2.getCharacter().isAlive() || round >= MAX_ROUNDS) {
            endBattle();
            return true;
        }
        return false;
    }

    private void endBattle() {
        battleOver = true;
        setButtonsEnabled(false);
        turnIndicator.setText("⚔ BATTLE OVER ⚔");
        turnIndicator.setForeground(ACCENT_GOLD);

        Player winner, loser;
        if (!p1.getCharacter().isAlive()) { winner = p2; loser = p1; }
        else if (!p2.getCharacter().isAlive()) { winner = p1; loser = p2; }
        else {
            double hp1 = (double) p1.getCharacter().getHp() / p1.getCharacter().getMaxHp();
            double hp2 = (double) p2.getCharacter().getHp() / p2.getCharacter().getMaxHp();
            winner = hp1 >= hp2 ? p1 : p2;
            loser = winner == p1 ? p2 : p1;
            logBattle("Round limit reached — winner by HP %!", "header");
        }

        winner.recordWin();
        loser.recordLoss();
        logBattle("", "normal");
        logBattle("🏆 WINNER: " + winner.getUsername() + " (" + winner.getCharacter().getName() + ") 🏆", "victory");

        delayThen(() -> showVictory(winner, loser, round), 2000);
    }

    private void delayThen(Runnable action, int ms) {
        Timer t = new Timer(ms, e -> { ((Timer)e.getSource()).stop(); action.run(); });
        t.setRepeats(false);
        t.start();
    }

    // ==================== UI HELPERS ====================
    private void buildActionButtons() {
        actionPanel.removeAll();
        abilityButtons = new ArrayList<>();

        attackBtn = createStyledButton("⚔ Basic Attack", new Color(140, 140, 160), () -> performPlayerAction(0));
        attackBtn.setPreferredSize(new Dimension(180, 50));
        actionPanel.add(attackBtn);

        for (int i = 0; i < 3; i++) {
            final int idx = i + 1;
            JButton btn = createStyledButton("", ACCENT_GOLD, () -> performPlayerAction(idx));
            btn.setPreferredSize(new Dimension(180, 50));
            btn.setEnabled(false);
            abilityButtons.add(btn);
            actionPanel.add(btn);
        }

        actionPanel.revalidate();
        actionPanel.repaint();
    }

    private void updateActionButtons(Character c) {
        List<Ability> abilities = c.getAbilities();
        for (int i = 0; i < abilityButtons.size(); i++) {
            if (i < abilities.size()) {
                Ability a = abilities.get(i);
                String text = a.getName();
                if (a.getCurrentCooldown() > 0) text += " [CD:" + a.getCurrentCooldown() + "]";
                abilityButtons.get(i).setText(text);
                boolean avail = a.isReady() && c.getMana() >= a.getManaCost();
                abilityButtons.get(i).setEnabled(avail);
                abilityButtons.get(i).setForeground(avail ? Color.WHITE : new Color(120, 120, 130));
            }
        }
    }

    private void setButtonsEnabled(boolean enabled) {
        attackBtn.setEnabled(enabled);
        for (JButton btn : abilityButtons) {
            if (!enabled) btn.setEnabled(false);
        }
    }

    private void updateDisplays() {
        leftDisplay.update();
        rightDisplay.update();
    }

    private void logBattle(String text, String style) {
        try {
            SimpleAttributeSet attrs = new SimpleAttributeSet();
            Color color = TEXT_LIGHT;
            boolean bold = false;

            switch (style) {
                case "gold": color = ACCENT_GOLD; bold = true; break;
                case "header": color = new Color(180, 160, 120); bold = true; break;
                case "speed": color = new Color(120, 200, 220); break;
                case "stun": color = new Color(220, 200, 80); break;
                case "action": color = new Color(200, 200, 220); break;
                case "ability": color = ACCENT_BLUE; bold = true; break;
                case "attack": color = new Color(220, 160, 160); break;
                case "crit": color = ACCENT_RED; bold = true; break;
                case "warning": color = new Color(220, 180, 80); break;
                case "victory": color = ACCENT_GOLD; bold = true; break;
                case "normal": color = TEXT_LIGHT; break;
            }

            StyleConstants.setForeground(attrs, color);
            if (bold) StyleConstants.setBold(attrs, true);
            StyleConstants.setFontFamily(attrs, "Consolas");
            StyleConstants.setFontSize(attrs, 14);

            logDoc.insertString(logDoc.getLength(), text + "\n", attrs);
            battleLog.setCaretPosition(logDoc.getLength());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ==================== VICTORY SCREEN ====================
    private JLabel victoryTitle, victoryChar, victoryStats;

    private void buildVictoryScreen() {
        victoryPanel = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, DARK_BG, 0, getHeight(), new Color(30, 25, 40));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(212, 175, 55, 30));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRect(50, 50, getWidth() - 100, getHeight() - 100);
            }
        };
        victoryPanel.setBackground(DARK_BG);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(15, 0, 15, 0);

        victoryTitle = new JLabel("🏆 VICTORY! 🏆", SwingConstants.CENTER);
        victoryTitle.setFont(new Font("Georgia", Font.BOLD, 48));
        victoryTitle.setForeground(ACCENT_GOLD);
        victoryTitle.setPreferredSize(new Dimension(700, 70));
        gbc.gridy = 0;
        victoryPanel.add(victoryTitle, gbc);

        victoryChar = new JLabel("", SwingConstants.CENTER);
        victoryChar.setFont(headerFont);
        victoryChar.setForeground(Color.WHITE);
        gbc.gridy = 1;
        victoryPanel.add(victoryChar, gbc);

        victoryStats = new JLabel("", SwingConstants.CENTER);
        victoryStats.setFont(bodyFont);
        victoryStats.setForeground(TEXT_DIM);
        victoryStats.setPreferredSize(new Dimension(500, 120));
        gbc.gridy = 2;
        victoryPanel.add(victoryStats, gbc);

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(createStyledButton("🔄 Rematch", ACCENT_GREEN, () -> {
            resetForRematch(p1.getCharacter());
            resetForRematch(p2.getCharacter());
            showBattle();
        }));
        btnPanel.add(createStyledButton("🏠 Main Menu", ACCENT_BLUE, () -> showMenu()));

        gbc.gridy = 3;
        gbc.insets = new Insets(30, 0, 15, 0);
        victoryPanel.add(btnPanel, gbc);
    }

    private void resetForRematch(Character c) {
        c.heal(c.getMaxHp());
        c.restoreMana(c.getMaxMana());
        c.getActiveEffects().clear();
    }

    // ==================== NAVIGATION ====================
    public void showMenu()     { cards.show(cardPanel, "MENU"); currentPlayer = 1; selectedClassIndex = -1; }
    public void showSelect()   {
        cards.show(cardPanel, "SELECT");
        selectTitle.setText("Player 1 — Choose Your Fighter");
        selectedClassIndex = -1;
        for (JPanel c : classCards) c.repaint();
        nameField.setText("");
        charNameField.setText("");
    }
    public void showBattle()   { cards.show(cardPanel, "BATTLE"); startBattle(); }
    public void showVictory(Player winner, Player loser, int rounds) {
        victoryTitle.setText("🏆 " + winner.getUsername().toUpperCase() + " WINS! 🏆");
        victoryChar.setText(winner.getCharacter().getName() + " the " + winner.getCharacter().getClass().getSimpleName());
        victoryStats.setText(String.format(
            "<html><center>" +
            "Rounds Played: %d<br>" +
            "Winner HP: %d/%d | Level: %d<br>" +
            "Loser HP: %d/%d | Level: %d<br>" +
            "Total Matches: W:%d L:%d vs W:%d L:%d" +
            "</center></html>",
            rounds,
            winner.getCharacter().getHp(), winner.getCharacter().getMaxHp(), winner.getCharacter().getLevel(),
            loser.getCharacter().getHp(), loser.getCharacter().getMaxHp(), loser.getCharacter().getLevel(),
            winner.getWins(), winner.getLosses(), loser.getWins(), loser.getLosses()
        ));
        cards.show(cardPanel, "VICTORY");
    }

    // ==================== UTILITY COMPONENTS ====================
    private JButton createStyledButton(String text, Color baseColor, Runnable action) {
        JButton btn = new JButton(text) {
            boolean hovering = false;
            {
                setFont(headerFont);
                setForeground(Color.WHITE);
                setFocusPainted(false);
                setBorderPainted(false);
                setContentAreaFilled(false);
                setCursor(new Cursor(Cursor.HAND_CURSOR));
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hovering = true; repaint(); }
                    @Override public void mouseExited(MouseEvent e) { hovering = false; repaint(); }
                });
                addActionListener(e -> action.run());
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = hovering ? baseColor.brighter() : baseColor;
                GradientPaint gp = new GradientPaint(0, 0, c, 0, getHeight(), c.darker());
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(c.brighter());
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 20, 20);
                g2.setColor(new Color(0, 0, 0, 60));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setPreferredSize(new Dimension(350, 65));
        return btn;
    }

    // ==================== CHARACTER DISPLAY ====================
    class CharacterDisplay extends JPanel {
        private Character character;
        private String playerName;
        private JLabel nameLabel, classLabel, hpLabel, mpLabel, levelLabel, effectsLabel, avatarLabel;
        private JProgressBar hpBar, mpBar;

        public CharacterDisplay() {
            setLayout(new BorderLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

            JPanel inner = new JPanel();
            inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
            inner.setOpaque(false);

            avatarLabel = new JLabel("?", SwingConstants.CENTER);
            avatarLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80));
            avatarLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            inner.add(avatarLabel);
            inner.add(Box.createVerticalStrut(5));

            nameLabel = new JLabel("???", SwingConstants.CENTER);
            nameLabel.setFont(new Font("Georgia", Font.BOLD, 22));
            nameLabel.setForeground(Color.WHITE);
            nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            inner.add(nameLabel);

            classLabel = new JLabel("???", SwingConstants.CENTER);
            classLabel.setFont(smallFont);
            classLabel.setForeground(TEXT_DIM);
            classLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            inner.add(classLabel);
            inner.add(Box.createVerticalStrut(15));

            JPanel hpPanel = new JPanel(new BorderLayout(5, 0));
            hpPanel.setOpaque(false);
            hpPanel.setMaximumSize(new Dimension(300, 30));
            hpLabel = new JLabel("HP: 0/0");
            hpLabel.setFont(smallFont);
            hpLabel.setForeground(TEXT_LIGHT);
            hpPanel.add(hpLabel, BorderLayout.NORTH);
            hpBar = new JProgressBar(0, 100);
            hpBar.setStringPainted(false);
            hpBar.setBorderPainted(false);
            hpBar.setPreferredSize(new Dimension(280, 18));
            hpBar.setUI(new GradientBarUI(HP_GREEN));
            hpPanel.add(hpBar, BorderLayout.CENTER);
            inner.add(hpPanel);
            inner.add(Box.createVerticalStrut(8));

            JPanel mpPanel = new JPanel(new BorderLayout(5, 0));
            mpPanel.setOpaque(false);
            mpPanel.setMaximumSize(new Dimension(300, 30));
            mpLabel = new JLabel("MP: 0/0");
            mpLabel.setFont(smallFont);
            mpLabel.setForeground(TEXT_LIGHT);
            mpPanel.add(mpLabel, BorderLayout.NORTH);
            mpBar = new JProgressBar(0, 100);
            mpBar.setStringPainted(false);
            mpBar.setBorderPainted(false);
            mpBar.setPreferredSize(new Dimension(280, 18));
            mpBar.setUI(new GradientBarUI(MP_BLUE));
            mpPanel.add(mpBar, BorderLayout.CENTER);
            inner.add(mpPanel);
            inner.add(Box.createVerticalStrut(8));

            levelLabel = new JLabel("LVL 1 | SPD 0");
            levelLabel.setFont(smallFont);
            levelLabel.setForeground(TEXT_DIM);
            levelLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            inner.add(levelLabel);
            inner.add(Box.createVerticalStrut(5));

            effectsLabel = new JLabel("", SwingConstants.CENTER);
            effectsLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
            effectsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            inner.add(effectsLabel);

            add(inner, BorderLayout.CENTER);
        }

        public void setCharacter(Character c, String pName) {
            this.character = c;
            this.playerName = pName;
            String emoji = c instanceof Warrior ? "⚔" : c instanceof Mage ? "🔥" : "🏹";
            avatarLabel.setText(emoji);
            nameLabel.setText(c.getName());
            classLabel.setText(pName + " — " + c.getClass().getSimpleName());
            update();
        }

        public void update() {
            if (character == null) return;
            int hpPct = (int)((double) character.getHp() / character.getMaxHp() * 100);
            int mpPct = (int)((double) character.getMana() / character.getMaxMana() * 100);
            hpBar.setValue(hpPct);
            mpBar.setValue(mpPct);
            hpLabel.setText(String.format("HP: %d/%d", character.getHp(), character.getMaxHp()));
            mpLabel.setText(String.format("MP: %d/%d", character.getMana(), character.getMaxMana()));
            levelLabel.setText(String.format("LVL %d | SPD %d | ATK %d | DEF %d",
                    character.getLevel(), character.getSpeed(),
                    character.getAttackPower(), character.getDefense()));

            Color hpColor = hpPct > 50 ? HP_GREEN : hpPct > 20 ? HP_YELLOW : HP_RED;
            hpBar.setUI(new GradientBarUI(hpColor));

            StringBuilder eff = new StringBuilder();
            for (var e : character.getActiveEffects()) eff.append(e.getName()).append(" ");
            effectsLabel.setText(eff.toString());
            effectsLabel.setForeground(character.getActiveEffects().isEmpty() ? TEXT_DIM : ACCENT_GOLD);

            if (!character.isAlive()) {
                nameLabel.setText("☠ " + character.getName());
                nameLabel.setForeground(ACCENT_RED);
            }
        }
    }

    class GradientBarUI extends javax.swing.plaf.basic.BasicProgressBarUI {
        private Color barColor;
        public GradientBarUI(Color barColor) { this.barColor = barColor; }
        @Override protected void paintDeterminate(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Insets b = progressBar.getInsets();
            int w = progressBar.getWidth() - (b.right + b.left);
            int h = progressBar.getHeight() - (b.top + b.bottom);
            if (w <= 0 || h <= 0) return;
            int full = getAmountFull(b, w, h);
            g2.setColor(new Color(40, 40, 55));
            g2.fillRoundRect(b.left, b.top, w, h, 10, 10);
            if (full > 0) {
                GradientPaint gp = new GradientPaint(b.left, b.top, barColor.brighter(),
                        b.left, b.top + h, barColor);
                g2.setPaint(gp);
                g2.fillRoundRect(b.left, b.top, full, h, 10, 10);
            }
            g2.dispose();
        }
    }

    // ==================== MAIN ====================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new BattleArenaGUI().setVisible(true);
        });
    }
}