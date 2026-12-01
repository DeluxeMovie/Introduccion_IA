import java.util.Arrays;

/**
 * Estado completo del juego de Backgamón.
 *
 * REPRESENTACIÓN DEL TABLERO:
 *   board[0..23]  →  puntos 1..24
 *   board[i] > 0  →  fichas BLANCAS (IA)
 *   board[i] < 0  →  fichas NEGRAS  (Humano)
 *   board[i] = 0  →  punto vacío
 *
 * DIRECCIÓN DE MOVIMIENTO:
 *   WHITE (IA):    punto 24 → punto 1  (índices 23 → 0)
 *   BLACK (Humano): punto 1 → punto 24 (índices 0  → 23)
 *
 * HOME BOARDS:
 *   WHITE home: puntos 1-6   (índices 0-5)
 *   BLACK home: puntos 19-24 (índices 18-23)
 *
 * ESTADO GLOBAL:
 *   EstJuego = [ board[24], barWhite, barBlack, offWhite, offBlack, turn, die ]
 */
public class GameState {

    // Tablero: 24 puntos
    public int[] board;

    // Fichas en la barra (capturadas, esperando reentrar)
    public int barWhite;
    public int barBlack;

    // Fichas ya fuera del tablero (bear off)
    public int offWhite;
    public int offBlack;

    // Jugador activo en este turno
    public Player turn;

    // Valor del dado lanzado (1-6)
    public int die;

    // Último movimiento realizado (para mostrar en pantalla)
    public Move lastMove;

    // Indica si el turno fue pasado sin mover
    public boolean isPassed;

    // ─── Constructor: posición inicial estándar ───────────────
    public GameState() {
        board = new int[24];
        initBoard();
        turn   = Player.WHITE;
        die    = 0;
    }

    // ─── Constructor de copia ─────────────────────────────────
    public GameState(GameState other) {
        this.board     = Arrays.copyOf(other.board, 24);
        this.barWhite  = other.barWhite;
        this.barBlack  = other.barBlack;
        this.offWhite  = other.offWhite;
        this.offBlack  = other.offBlack;
        this.turn      = other.turn;
        this.die       = other.die;
        this.lastMove  = other.lastMove;
        this.isPassed  = other.isPassed;
    }

    /**
     * Posición inicial estándar del Backgamón.
     * W = blancas (+), B = negras (-)
     *
     *  Pto 24: 2W   Pto 13: 5W   Pto 8: 3W   Pto 6: 5W
     *  Pto  1: 2B   Pto 12: 5B   Pto17: 3B   Pto19: 5B
     */
    private void initBoard() {
        board[23] =  2;   // Punto 24: 2 blancas
        board[12] =  5;   // Punto 13: 5 blancas
        board[7]  =  3;   // Punto 8:  3 blancas
        board[5]  =  5;   // Punto 6:  5 blancas

        board[0]  = -2;   // Punto 1:  2 negras
        board[11] = -5;   // Punto 12: 5 negras
        board[16] = -3;   // Punto 17: 3 negras
        board[18] = -5;   // Punto 19: 5 negras
    }

    /** Cantidad total de fichas blancas en el tablero (sin barra ni fuera). */
    public int countWhiteOnBoard() {
        int total = 0;
        for (int v : board) if (v > 0) total += v;
        return total;
    }

    /** Cantidad total de fichas negras en el tablero. */
    public int countBlackOnBoard() {
        int total = 0;
        for (int v : board) if (v < 0) total -= v;
        return total;
    }
}
