import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.Random;

/**
 * Ventana principal del juego.
 * Contiene:
 *   - BackgammonPanel: tablero visual
 *   - Panel lateral:   info del turno, dado, marcador, log, botón de tirada
 */
public class BackgammonGUI extends JFrame {

    // ── Colores de la UI ──────────────────────────────────────
    private static final Color C_BG      = new Color(0x0D0D0D);
    private static final Color C_PANEL   = new Color(0x1A1200);
    private static final Color C_ACCENT  = new Color(0xD4A017);
    private static final Color C_WHITE   = new Color(0xF5F0E8);
    private static final Color C_MUTED   = new Color(0x888888);
    private static final Color C_SUCCESS = new Color(0x4CAF50);
    private static final Color C_DANGER  = new Color(0xE53935);

    // ── Componentes ───────────────────────────────────────────
    private BackgammonPanel boardPanel;
    private JLabel  lblTurn, lblDie, lblScoreW, lblScoreB, lblStatus;
    private JButton btnRoll;
    private JTextArea logArea;
    private JPanel  diceDisplay;

    // ── Estado del juego ──────────────────────────────────────
    private GameState state;
    private final Random rand = new Random();
    private boolean waitingForHuman = false;

    public BackgammonGUI() {
        super("Backgamón – Taller 4 IA  |  MIN-MAX Depth 2");
        state = new GameState();
        buildUI();
        setVisible(true);
        log("Juego iniciado. Turno: " + state.turn.displayName);
        log("Blanco (IA) va pto 24→1  |  Negro (Humano) va pto 1→24");
        log("─────────────────────────────────");
        updateUI();

        // Iniciar el primer turno
        SwingUtilities.invokeLater(this::nextTurn);
    }

    // ─── Construcción del UI ──────────────────────────────────
    private void buildUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBackground(C_BG);
        setLayout(new BorderLayout(0, 0));
        setResizable(false);

        // Tablero central
        boardPanel = new BackgammonPanel(state, this);
        boardPanel.setBorder(BorderFactory.createLineBorder(C_ACCENT, 2));
        add(boardPanel, BorderLayout.CENTER);

        // Panel lateral
        JPanel sidebar = buildSidebar();
        sidebar.setPreferredSize(new Dimension(220, BackgammonPanel.BOARD_H));
        add(sidebar, BorderLayout.EAST);

        // Panel superior: título
        add(buildHeader(), BorderLayout.NORTH);

        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.CENTER));
        header.setBackground(C_BG);
        header.setBorder(new EmptyBorder(6, 0, 4, 0));

        JLabel title = new JLabel("⬡  BACKGAMÓN  —  IA vs HUMANO  ⬡");
        title.setFont(new Font("Georgia", Font.BOLD, 18));
        title.setForeground(C_ACCENT);
        header.add(title);
        return header;
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setBackground(C_PANEL);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(new CompoundBorder(
                BorderFactory.createLineBorder(C_ACCENT, 1),
                new EmptyBorder(12, 12, 12, 12)));

        // ── Turno ─────────────────────────────────────────────
        side.add(sectionLabel("TURNO"));
        lblTurn = styledLabel("—", 15, C_WHITE);
        lblTurn.setAlignmentX(LEFT_ALIGNMENT);
        side.add(lblTurn);
        side.add(Box.createVerticalStrut(12));

        // ── Dado ──────────────────────────────────────────────
        side.add(sectionLabel("DADO"));
        diceDisplay = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        diceDisplay.setBackground(C_PANEL);
        diceDisplay.setAlignmentX(LEFT_ALIGNMENT);
        lblDie = new JLabel("?");
        lblDie.setFont(new Font("Monospaced", Font.BOLD, 36));
        lblDie.setForeground(C_ACCENT);
        diceDisplay.add(lblDie);
        side.add(diceDisplay);

        // Botón tirar dado
        btnRoll = buildButton("🎲  Tirar dado", C_ACCENT, C_BG);
        btnRoll.setAlignmentX(LEFT_ALIGNMENT);
        btnRoll.addActionListener(e -> onRollDice());
        side.add(btnRoll);
        side.add(Box.createVerticalStrut(14));

        // ── Marcador ──────────────────────────────────────────
        side.add(sectionLabel("FICHAS FUERA"));
        JPanel scores = new JPanel(new GridLayout(2, 1, 2, 4));
        scores.setBackground(C_PANEL);
        scores.setAlignmentX(LEFT_ALIGNMENT);

        lblScoreW = styledLabel("⬜ Blanco: 0/15", 13, C_WHITE);
        lblScoreB = styledLabel("⬛ Negro:  0/15", 13, new Color(0xBBBBBB));
        scores.add(lblScoreW);
        scores.add(lblScoreB);
        side.add(scores);
        side.add(Box.createVerticalStrut(14));

        // ── Estado ────────────────────────────────────────────
        side.add(sectionLabel("ESTADO"));
        lblStatus = styledLabel("Iniciando...", 12, C_MUTED);
        lblStatus.setAlignmentX(LEFT_ALIGNMENT);
        side.add(lblStatus);
        side.add(Box.createVerticalStrut(14));

        // ── Log ───────────────────────────────────────────────
        side.add(sectionLabel("HISTORIAL"));
        logArea = new JTextArea(10, 16);
        logArea.setEditable(false);
        logArea.setFont(new Font("Consolas", Font.PLAIN, 10));
        logArea.setBackground(new Color(0x0A0A0A));
        logArea.setForeground(new Color(0x88CC88));
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        logArea.setBorder(new EmptyBorder(4, 4, 4, 4));

        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setAlignmentX(LEFT_ALIGNMENT);
        scroll.setBorder(BorderFactory.createLineBorder(C_ACCENT.darker(), 1));
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        side.add(scroll);
        side.add(Box.createVerticalStrut(10));

        // ── Nuevo juego ───────────────────────────────────────
        JButton btnNew = buildButton("↺  Nuevo juego", new Color(0x444444), C_WHITE);
        btnNew.setAlignmentX(LEFT_ALIGNMENT);
        btnNew.addActionListener(e -> newGame());
        side.add(btnNew);

        return side;
    }

    // ─── Helpers UI ──────────────────────────────────────────
    private JLabel sectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Georgia", Font.BOLD, 10));
        lbl.setForeground(C_ACCENT);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        lbl.setBorder(new EmptyBorder(0, 0, 2, 0));
        return lbl;
    }

    private JLabel styledLabel(String text, int size, Color color) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Georgia", Font.PLAIN, size));
        lbl.setForeground(color);
        return lbl;
    }

    private JButton buildButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? bg.brighter() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Georgia", Font.BOLD, 12));
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(196, 34));
        btn.setPreferredSize(new Dimension(196, 34));
        return btn;
    }

    // ─── Actualizar UI ───────────────────────────────────────
    private void updateUI() {
        lblTurn.setText(state.turn.displayName);
        lblTurn.setForeground(state.turn == Player.WHITE ? C_WHITE : new Color(0x999999));

        if (state.die > 0) {
            lblDie.setText(dieFace(state.die));
            lblDie.setForeground(state.turn == Player.WHITE ? C_ACCENT : new Color(0xCCCCCC));
        } else {
            lblDie.setText("?");
            lblDie.setForeground(C_MUTED);
        }

        lblScoreW.setText("⬜ Blanco (IA):  " + state.offWhite + "/15");
        lblScoreB.setText("⬛ Negro (Hu):   " + state.offBlack + "/15");

        boardPanel.setState(state);
    }

    private String dieFace(int n) {
        return switch (n) {
            case 1 -> "⚀";
            case 2 -> "⚁";
            case 3 -> "⚂";
            case 4 -> "⚃";
            case 5 -> "⚄";
            case 6 -> "⚅";
            default -> String.valueOf(n);
        };
    }

    // ─── Lógica del juego ─────────────────────────────────────
    private void nextTurn() {
        if (BackgammonRules.isTerminal(state)) {
            endGame();
            return;
        }

        btnRoll.setEnabled(true);
        String msg = "🎲  Es tu turno de tirar el dado";
        if (state.turn == Player.WHITE) msg = "⏳  Esperando turno de la IA...";
        lblStatus.setText("<html><body>" + msg + "</body></html>");
        lblStatus.setForeground(state.turn == Player.WHITE ? C_ACCENT : C_SUCCESS);

        if (state.turn == Player.WHITE) {
            btnRoll.setEnabled(false);
            // IA tira el dado automáticamente con un breve delay
            Timer t = new Timer(700, e -> {
                state.die = rand.nextInt(6) + 1;
                log("IA tira dado: " + state.die);
                updateUI();
                // Calcular y aplicar movimiento IA
                Timer t2 = new Timer(900, e2 -> doAIMove());
                t2.setRepeats(false);
                t2.start();
            });
            t.setRepeats(false);
            t.start();
        } else {
            // Humano: espera que tire el dado manualmente
            waitingForHuman = false;
            lblStatus.setText("Haz clic en \"Tirar dado\"");
            lblStatus.setForeground(C_SUCCESS);
        }
    }

    private void onRollDice() {
        if (state.turn != Player.BLACK || waitingForHuman) return;
        btnRoll.setEnabled(false);

        state.die = rand.nextInt(6) + 1;
        log("Tiras el dado: " + state.die);
        updateUI();

        // Generar movimientos válidos
        List<GameState> moves = BackgammonRules.getSuccessors(state);

        if (moves.size() == 1 && moves.get(0).isPassed) {
            log("Sin movimientos válidos → turno pasado.");
            state = moves.get(0);
            state.die = 0;
            updateUI();
            Timer t = new Timer(600, e -> nextTurn());
            t.setRepeats(false);
            t.start();
            return;
        }

        // Pasar movimientos al panel para resaltado
        boardPanel.setValidMoves(moves);
        waitingForHuman = true;
        lblStatus.setText("<html>Clic en ficha → clic en destino</html>");
        lblStatus.setForeground(C_SUCCESS);
    }

    /** Llamado por BackgammonPanel cuando el humano elige un movimiento. */
    public void applyHumanMove(GameState chosen) {
        waitingForHuman = false;
        boardPanel.setValidMoves(java.util.Collections.emptyList());

        if (chosen.lastMove != null) {
            log("Mueves: " + chosen.lastMove);
        }
        state = chosen;
        state.die = 0;
        updateUI();

        if (BackgammonRules.isTerminal(state)) { endGame(); return; }

        Timer t = new Timer(400, e -> nextTurn());
        t.setRepeats(false);
        t.start();
    }

    private void doAIMove() {
        lblStatus.setText("IA calculando...");
        lblStatus.setForeground(C_ACCENT);

        // Usar SwingWorker para no bloquear el EDT
        SwingWorker<GameState, Void> worker = new SwingWorker<>() {
            @Override
            protected GameState doInBackground() {
                return MinMax.bestMove(state);
            }

            @Override
            protected void done() {
                try {
                    GameState next = get();
                    if (next.lastMove != null) {
                        log("IA juega: " + next.lastMove);
                    } else if (next.isPassed) {
                        log("IA pasa turno.");
                    }
                    state = next;
                    state.die = 0;
                    updateUI();

                    if (BackgammonRules.isTerminal(state)) { endGame(); return; }

                    Timer t = new Timer(500, e -> nextTurn());
                    t.setRepeats(false);
                    t.start();

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void endGame() {
        btnRoll.setEnabled(false);
        String winner = state.offWhite == 15
                ? "🏆  ¡Gana BLANCO (IA)!"
                : "🏆  ¡Gana NEGRO (Humano)!";
        Color wColor  = state.offWhite == 15 ? C_ACCENT : C_SUCCESS;

        log("════════════════════");
        log(winner);
        log("════════════════════");

        lblStatus.setText("<html><b>" + winner + "</b></html>");
        lblStatus.setForeground(wColor);
        updateUI();

        // Diálogo de fin
        Timer t = new Timer(500, e -> {
            int opt = JOptionPane.showConfirmDialog(this,
                    winner + "\n\n¿Jugar de nuevo?",
                    "Fin del juego",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE);
            if (opt == JOptionPane.YES_OPTION) newGame();
        });
        t.setRepeats(false);
        t.start();
    }

    private void newGame() {
        state = new GameState();
        logArea.setText("");
        log("── Nuevo juego iniciado ──");
        updateUI();
        SwingUtilities.invokeLater(this::nextTurn);
    }

    private void log(String msg) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(msg + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }
}
