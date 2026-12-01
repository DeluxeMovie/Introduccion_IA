/**
 * Representa los dos jugadores del juego.
 * WHITE = Jugador IA  (nodo MAX en MIN-MAX)
 * BLACK = Jugador Humano (nodo MIN en MIN-MAX)
 */
public enum Player {
    WHITE("Blanco [IA]"),
    BLACK("Negro  [Humano]");

    public final String displayName;

    Player(String name) { this.displayName = name; }

    public Player opponent() {
        return this == WHITE ? BLACK : WHITE;
    }
}
