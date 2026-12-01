/**
 * Muestra el estado del Backgamón en consola.
 *
 * LAYOUT DEL TABLERO:
 *
 *  Pto: 13  14  15  16  17  18 ║ BAR ║ 19  20  21  22  23  24
 *       [W sirven como tope visual hacia arriba]
 *
 *                  ═══ BARRA ═══
 *
 *       [B sirven como tope visual hacia abajo]
 *  Pto: 12  11  10   9   8   7 ║ BAR ║  6   5   4   3   2   1
 *
 *  W = Blanco (IA)    mueve pto 24 → pto 1
 *  B = Negro (Humano) mueve pto  1 → pto 24
 */
public class BoardDisplay {

    private static final int ROWS = 5; // filas visuales por mitad

    public static void printState(GameState s) {
        System.out.println();
        line("═", 65);
        center("B A C K G A M Ó N  –  MIN-MAX  (profundidad 2)", 65);
        line("─", 65);

        // Cabecera de turno y dado
        System.out.printf("  Turno : %-35s  Dado: %s%n",
                s.turn.displayName,
                s.die > 0 ? "[" + s.die + "]" : "---");
        System.out.printf("  Barra : Blanco=%-2d  Negro=%-2d       " +
                        "Fuera: Blanco=%-2d  Negro=%-2d%n",
                s.barWhite, s.barBlack, s.offWhite, s.offBlack);
        line("═", 65);

        // ── FILA SUPERIOR: puntos 13-24 ──────────────────────────
        // Índices: 12-23  →  puntos 13-24
        printTopNumbers();
        // Las fichas se muestran de arriba hacia abajo
        for (int row = 0; row < ROWS; row++) {
            System.out.print("  ");
            // Mitad izquierda: puntos 13-18 (índices 12-17)
            for (int idx = 12; idx <= 17; idx++) {
                System.out.print(cellChar(s.board[idx], row, true) + " ");
            }
            System.out.print(" ║ "); // barra central
            // Mitad derecha: puntos 19-24 (índices 18-23)
            for (int idx = 18; idx <= 23; idx++) {
                System.out.print(cellChar(s.board[idx], row, true) + " ");
            }
            System.out.println();
        }

        // ── BARRA CENTRAL ────────────────────────────────────────
        System.out.println();
        String barInfo = String.format("  ══ BARRA  [W=%d  B=%d] ══",
                s.barWhite, s.barBlack);
        System.out.println(barInfo);
        System.out.println();

        // ── FILA INFERIOR: puntos 12-1 ───────────────────────────
        // Las fichas se muestran de abajo hacia arriba
        for (int row = ROWS - 1; row >= 0; row--) {
            System.out.print("  ");
            // Mitad izquierda: puntos 12-7 (índices 11-6)
            for (int idx = 11; idx >= 6; idx--) {
                System.out.print(cellChar(s.board[idx], row, false) + " ");
            }
            System.out.print(" ║ ");
            // Mitad derecha: puntos 6-1 (índices 5-0)
            for (int idx = 5; idx >= 0; idx--) {
                System.out.print(cellChar(s.board[idx], row, false) + " ");
            }
            System.out.println();
        }

        printBottomNumbers();

        line("─", 65);
        System.out.println("  W = Blanco [IA]   pto 24→1  |  B = Negro [Humano]  pto 1→24");
        line("═", 65);
        System.out.println();
    }

    // ── Helpers de visualización ─────────────────────────────

    /**
     * Devuelve el carácter a mostrar para una celda en la fila dada.
     * topDown=true  → row 0 es la fila más cercana al borde superior.
     */
    private static String cellChar(int value, int row, boolean topDown) {
        int count = Math.abs(value);
        boolean hasWhite = value > 0;
        boolean hasBlack = value < 0;

        if (!topDown) row = ROWS - 1 - row; // invertir para zona inferior

        if (hasWhite && row < count) return " W";
        if (hasBlack && row < count) return " B";
        return " .";
    }

    private static void printTopNumbers() {
        System.out.print("  ");
        for (int p = 13; p <= 18; p++) System.out.printf("%2d ", p);
        System.out.print("   ");
        for (int p = 19; p <= 24; p++) System.out.printf("%2d ", p);
        System.out.println();
        line("─", 65);
    }

    private static void printBottomNumbers() {
        line("─", 65);
        System.out.print("  ");
        for (int p = 12; p >= 7; p--) System.out.printf("%2d ", p);
        System.out.print("   ");
        for (int p = 6; p >= 1; p--)  System.out.printf("%2d ", p);
        System.out.println();
    }

    private static void line(String ch, int n) {
        System.out.println(ch.repeat(n));
    }

    private static void center(String text, int width) {
        int pad = (width - text.length()) / 2;
        System.out.println(" ".repeat(pad) + text);
    }
}
