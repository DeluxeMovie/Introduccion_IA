import java.util.ArrayList;
import java.util.List;

/**
 * Reglas del Backgamón: generación de sucesores, detección de fin
 * y comprobación de bear-off.
 *
 * ACCIONES POSIBLES (sucesores de un estado):
 *
 *  Caso 1 — Ficha en la barra:
 *    Solo puede reentrar. WHITE entra en puntos 19-24, BLACK en 1-6.
 *
 *  Caso 2 — Movimiento normal:
 *    Avanzar una ficha propia 'dado' posiciones si el destino:
 *      ✓ Está vacío
 *      ✓ Tiene fichas propias
 *      ✓ Tiene exactamente 1 ficha enemiga → captura (va a la barra)
 *      ✗ Tiene 2+ fichas enemigas → bloqueado
 *
 *  Caso 3 — Bear off:
 *    Si TODAS las fichas propias están en el home board,
 *    se puede sacar una ficha del tablero.
 *
 *  Sin movimientos → se pasa el turno.
 */
public class BackgammonRules {

    // ─── ¿Ha terminado el juego? ──────────────────────────────
    /**
     * El juego termina cuando un jugador saca las 15 fichas.
     *   bearOffWhite == 15 → gana Blanco
     *   bearOffBlack == 15 → gana Negro
     */
    public static boolean isTerminal(GameState s) {
        return s.offWhite == 15 || s.offBlack == 15;
    }

    // ─── Generador de sucesores ───────────────────────────────
    /**
     * Devuelve todos los estados alcanzables desde s con el dado actual.
     * Si no hay movimientos válidos, devuelve un estado con turno pasado.
     */
    public static List<GameState> getSuccessors(GameState s) {
        List<GameState> result = new ArrayList<>();

        if (s.turn == Player.WHITE) {
            generateWhiteMoves(s, result);
        } else {
            generateBlackMoves(s, result);
        }

        // Sin movimientos: pasar turno
        if (result.isEmpty()) {
            GameState pass = new GameState(s);
            pass.turn     = s.turn.opponent();
            pass.isPassed = true;
            pass.lastMove = null;
            result.add(pass);
        }

        return result;
    }

    // ─── Movimientos de WHITE (IA): índice 23 → 0 ─────────────
    private static void generateWhiteMoves(GameState s, List<GameState> result) {
        int die = s.die;

        if (s.barWhite > 0) {
            // Caso 1: debe reentrar desde la barra
            // WHITE entra en puntos 19-24 → índices 18-23
            // dado=1 → índice 23 (pto 24), dado=6 → índice 18 (pto 19)
            int destIdx = 24 - die;
            if (destIdx >= 18 && isOpenForWhite(s, destIdx)) {
                GameState next = applyWhiteMove(s, -1, destIdx);
                next.barWhite--;
                next.turn = Player.BLACK;
                result.add(next);
            }
            return; // Con ficha en barra, solo puede reentrar
        }

        boolean bearOff = canBearOffWhite(s);

        for (int srcIdx = 23; srcIdx >= 0; srcIdx--) {
            if (s.board[srcIdx] <= 0) continue; // Sin ficha blanca aquí

            int destIdx = srcIdx - die;

            if (destIdx >= 0) {
                // Caso 2: movimiento normal
                if (isOpenForWhite(s, destIdx)) {
                    GameState next = applyWhiteMove(s, srcIdx, destIdx);
                    next.turn = Player.BLACK;
                    result.add(next);
                }
            } else if (bearOff) {
                // Caso 3: bear off
                GameState next = new GameState(s);
                next.board[srcIdx]--;
                next.offWhite++;
                next.turn     = Player.BLACK;
                next.lastMove = new Move(srcIdx + 1, 0);
                result.add(next);
            }
        }
    }

    // ─── Movimientos de BLACK (Humano): índice 0 → 23 ─────────
    private static void generateBlackMoves(GameState s, List<GameState> result) {
        int die = s.die;

        if (s.barBlack > 0) {
            // Caso 1: reentrar desde la barra
            // BLACK entra en puntos 1-6 → índices 0-5
            // dado=1 → índice 0 (pto 1), dado=6 → índice 5 (pto 6)
            int destIdx = die - 1;
            if (destIdx <= 5 && isOpenForBlack(s, destIdx)) {
                GameState next = applyBlackMove(s, -1, destIdx);
                next.barBlack--;
                next.turn = Player.WHITE;
                result.add(next);
            }
            return;
        }

        boolean bearOff = canBearOffBlack(s);

        for (int srcIdx = 0; srcIdx < 24; srcIdx++) {
            if (s.board[srcIdx] >= 0) continue; // Sin ficha negra aquí

            int destIdx = srcIdx + die;

            if (destIdx <= 23) {
                // Caso 2: movimiento normal
                if (isOpenForBlack(s, destIdx)) {
                    GameState next = applyBlackMove(s, srcIdx, destIdx);
                    next.turn = Player.WHITE;
                    result.add(next);
                }
            } else if (bearOff) {
                // Caso 3: bear off
                GameState next = new GameState(s);
                next.board[srcIdx]++;
                next.offBlack++;
                next.turn     = Player.WHITE;
                next.lastMove = new Move(srcIdx + 1, 0);
                result.add(next);
            }
        }
    }

    // ─── Validación del destino ──────────────────────────────
    /**
     * WHITE puede aterrizar en un punto si:
     *   - Está vacío  (board[i] == 0)
     *   - Tiene fichas propias (board[i] > 0)
     *   - Tiene exactamente 1 ficha negra → captura (board[i] == -1)
     */
    private static boolean isOpenForWhite(GameState s, int idx) {
        return s.board[idx] >= -1;
    }

    /**
     * BLACK puede aterrizar si el punto está vacío, es propio,
     * o tiene exactamente 1 ficha blanca (la captura).
     */
    private static boolean isOpenForBlack(GameState s, int idx) {
        return s.board[idx] <= 1;
    }

    // ─── Aplicar movimiento ──────────────────────────────────
    private static GameState applyWhiteMove(GameState s, int srcIdx, int destIdx) {
        GameState next = new GameState(s);

        // Retirar ficha del origen (o de la barra)
        if (srcIdx >= 0) next.board[srcIdx]--;

        // Captura: si hay exactamente 1 negra en destino
        if (next.board[destIdx] == -1) {
            next.board[destIdx] = 0;
            next.barBlack++;
        }

        // Colocar ficha blanca en destino
        next.board[destIdx]++;

        next.lastMove = new Move(srcIdx >= 0 ? srcIdx + 1 : 0, destIdx + 1);
        return next;
    }

    private static GameState applyBlackMove(GameState s, int srcIdx, int destIdx) {
        GameState next = new GameState(s);

        if (srcIdx >= 0) next.board[srcIdx]++;

        // Captura: si hay exactamente 1 blanca en destino
        if (next.board[destIdx] == 1) {
            next.board[destIdx] = 0;
            next.barWhite++;
        }

        next.board[destIdx]--;

        next.lastMove = new Move(srcIdx >= 0 ? srcIdx + 1 : 0, destIdx + 1);
        return next;
    }

    // ─── ¿Puede hacer bear off? ──────────────────────────────
    /**
     * WHITE puede sacar si TODAS sus fichas están en índices 0-5
     * (puntos 1-6, su home board) y no hay ninguna en la barra.
     */
    public static boolean canBearOffWhite(GameState s) {
        if (s.barWhite > 0) return false;
        for (int i = 6; i < 24; i++) {
            if (s.board[i] > 0) return false;
        }
        return true;
    }

    /**
     * BLACK puede sacar si TODAS sus fichas están en índices 18-23
     * (puntos 19-24, su home board) y no hay ninguna en la barra.
     */
    public static boolean canBearOffBlack(GameState s) {
        if (s.barBlack > 0) return false;
        for (int i = 0; i < 18; i++) {
            if (s.board[i] < 0) return false;
        }
        return true;
    }
}
