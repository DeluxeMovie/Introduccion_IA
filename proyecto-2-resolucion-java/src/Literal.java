/**
 * Literal
 *
 * Predicado aplicado a una lista de terminos, con posible negacion.
 * Es el elemento atomico de una clausula.
 *
 * Ejemplos:
 *   Hombre(Marco)        -- positivo
 *   ~Leal(x1, Cesar)     -- negado
 */

import java.util.*;

public class Literal {

    public String        predicado;
    public List<Termino> argumentos;
    public boolean       estaNegado;

    public Literal(String pred, List<Termino> args, boolean negado) {
        this.predicado  = pred;
        this.argumentos = new ArrayList<>(args);
        this.estaNegado = negado;
    }

    /** Devuelve una copia con el signo opuesto */
    public Literal inversion() {
        return new Literal(predicado, argumentos, !estaNegado);
    }

    /** True si mismo predicado y mismos argumentos (independiente del signo) */
    public boolean mismoAtomo(Literal otro) {
        if (!predicado.equals(otro.predicado)) return false;
        if (argumentos.size() != otro.argumentos.size()) return false;
        for (int i = 0; i < argumentos.size(); i++)
            if (!argumentos.get(i).equals(otro.argumentos.get(i))) return false;
        return true;
    }

    /** True si mismo atomo pero signos opuestos */
    public boolean esComplementario(Literal otro) {
        return mismoAtomo(otro) && (estaNegado != otro.estaNegado);
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Literal)) return false;
        Literal otro = (Literal) obj;
        return mismoAtomo(otro) && (estaNegado == otro.estaNegado);
    }

    @Override
    public int hashCode() {
        return Objects.hash(predicado, argumentos, estaNegado);
    }

    public String toString() {
        StringBuilder sb = new StringBuilder(estaNegado ? "~" : "");
        sb.append(predicado);
        if (!argumentos.isEmpty()) {
            sb.append("(");
            for (int i = 0; i < argumentos.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(argumentos.get(i).toString());
            }
            sb.append(")");
        }
        return sb.toString();
    }
}
