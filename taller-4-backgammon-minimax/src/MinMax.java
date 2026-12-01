import java.util.List;

/**
 * Algoritmo MIN-MAX con profundidad 2 para Backgamón.
 *
 * ÁRBOL DE JUEGO (profundidad 2):
 *
 *   Nivel 0 (raíz): Estado actual
 *   Nivel 1 (MAX):  Turno del Blanco (IA) → elige el MEJOR movimiento
 *   Nivel 2 (MIN):  Turno del Negro (Humano) → elige el PEOR movimiento para Blanco
 *
 * Como el dado es aleatorio, al expandir el nivel siguiente
 * se consideran los 6 valores posibles del dado y se promedia
 * el valor resultante (Expectiminimax simplificado).
 *
 *   bestMove()  →  Punto de entrada: devuelve el mejor sucesor para WHITE
 *   maxValue()  →  Nodo MAX: maximiza el valor heurístico
 *   minValue()  →  Nodo MIN: minimiza el valor heurístico
 */
public class MinMax {

    private static final int MAX_DEPTH = 2;

    /**
     * Selecciona el mejor sucesor para el jugador BLANCO (IA - MAX).
     * Precondición: state.die ya fue lanzado.
     */
    public static GameState bestMove(GameState state) {
        List<GameState> successors = BackgammonRules.getSuccessors(state);

        GameState bestState = null;
        int       bestValue = Integer.MIN_VALUE;

        for (GameState succ : successors) {
            // Nivel 1 (MAX ya eligió mover); ahora evaluamos el nivel MIN
            int value = minValue(succ, MAX_DEPTH - 1);

            if (value > bestValue) {
                bestValue = value;
                bestState = succ;
            }
        }

        return (bestState != null) ? bestState : state;
    }

    // ─── Nodo MAX: turno del jugador BLANCO ─────────────────
    /**
     * Devuelve el valor máximo alcanzable desde este estado.
     * Si profundidad == 0 o estado terminal → evalúa con heurística.
     */
    private static int maxValue(GameState state, int depth) {
        if (depth == 0 || BackgammonRules.isTerminal(state)) {
            return Heuristic.evaluate(state);
        }

        int best = Integer.MIN_VALUE;

        // Consideramos los 6 posibles dados para el turno MAX
        for (int die = 1; die <= 6; die++) {
            GameState withDie = new GameState(state);
            withDie.die = die;

            List<GameState> successors = BackgammonRules.getSuccessors(withDie);
            for (GameState succ : successors) {
                int val = minValue(succ, depth - 1);
                if (val > best) best = val;
            }
        }

        return best;
    }

    // ─── Nodo MIN: turno del jugador NEGRO ──────────────────
    /**
     * Devuelve el valor mínimo alcanzable desde este estado.
     * Representa lo peor que le puede pasar al jugador BLANCO.
     */
    private static int minValue(GameState state, int depth) {
        if (depth == 0 || BackgammonRules.isTerminal(state)) {
            return Heuristic.evaluate(state);
        }

        int worst = Integer.MAX_VALUE;

        // Consideramos los 6 posibles dados para el turno MIN
        for (int die = 1; die <= 6; die++) {
            GameState withDie = new GameState(state);
            withDie.die = die;

            List<GameState> successors = BackgammonRules.getSuccessors(withDie);
            for (GameState succ : successors) {
                int val = maxValue(succ, depth - 1);
                if (val < worst) worst = val;
            }
        }

        return worst;
    }
}
