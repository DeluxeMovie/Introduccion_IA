/**
 * Función heurística para evaluar un estado del Backgamón.
 *
 * Hb = w1×Ind1 + w2×Ind2 + w3×Ind3 + w4×Ind4
 *
 * INDICADORES (desde la perspectiva del jugador BLANCO):
 *
 *   Ind1: Diferencia en fichas ya fuera (bear off)
 *         → Mayor valor = Blanco ha sacado más fichas
 *         → Peso w1 = +10
 *
 *   Ind2: Diferencia en distancia total al home
 *         → Menor distancia propia vs mayor distancia rival
 *         → Peso w2 = -1 (penaliza tener piezas lejos)
 *
 *   Ind3: Puntos bloqueados propios (2+ fichas en un punto)
 *         → Premia tener puntos seguros (el rival no puede aterrizar)
 *         → Peso w3 = +2
 *
 *   Ind4: Diferencia de fichas en la barra (rival – propio)
 *         → Premia tener al rival en la barra
 *         → Peso w4 = +3
 *
 * Valor alto  = mejor para Blanco (IA)
 * Valor bajo  = mejor para Negro  (Humano)
 */
public class Heuristic {

    // Pesos de la función heurística
    private static final int W1 =  10;   // Bear off
    private static final int W2 =  -1;   // Distancia (penaliza lejanía)
    private static final int W3 =   2;   // Puntos bloqueados
    private static final int W4 =   3;   // Fichas del rival en barra

    // Valor para estados terminales
    private static final int WIN  =  Integer.MAX_VALUE / 2;
    private static final int LOSE = -WIN;

    /**
     * Evalúa el estado desde la perspectiva del jugador BLANCO.
     */
    public static int evaluate(GameState s) {

        // ── Estados terminales ──────────────────────────────
        if (s.offWhite == 15) return WIN;
        if (s.offBlack == 15) return LOSE;

        // ── Ind1: fichas fuera (relativo) ───────────────────
        int ind1 = s.offWhite - s.offBlack;

        // ── Ind2: distancia total al home (relativo) ─────────
        // WHITE: distancia = índice+1 (cuánto falta para llegar al pto 1)
        // BLACK: distancia = 24-índice (cuánto falta para llegar al pto 24)
        int distWhite = 0;
        int distBlack = 0;
        for (int i = 0; i < 24; i++) {
            if (s.board[i] > 0)  distWhite += s.board[i]  * (i + 1);
            if (s.board[i] < 0)  distBlack += (-s.board[i]) * (24 - i);
        }
        // Fichas en la barra tienen la distancia máxima (25)
        distWhite += s.barWhite * 25;
        distBlack += s.barBlack * 25;
        int ind2 = distWhite - distBlack;   // Si ind2 > 0: blanco está más lejos

        // ── Ind3: puntos bloqueados propios ──────────────────
        int blocked = 0;
        for (int i = 0; i < 24; i++) {
            if (s.board[i] >= 2) blocked++;  // 2+ blancas = punto bloqueado
        }
        int ind3 = blocked;

        // ── Ind4: fichas del rival en barra (relativo) ────────
        int ind4 = s.barBlack - s.barWhite;

        // ── Función heurística ────────────────────────────────
        return W1 * ind1 + W2 * ind2 + W3 * ind3 + W4 * ind4;
    }
}
