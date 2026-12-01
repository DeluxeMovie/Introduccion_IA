/**
 * Clausula
 *
 * Disyuncion de literales que representa una unidad de conocimiento
 * en Forma Normal Conjuntiva.
 *
 * La clausula vacia { } indica contradiccion: es el objetivo
 * que el motor busca obtener para completar la refutacion.
 */

import java.util.*;

public class Clausula {

    public List<Literal> literales;
    public int           id;

    public Clausula() {
        this.literales = new ArrayList<>();
        this.id = 0;
    }

    public Clausula(List<Literal> lits, int idClausula) {
        this.literales = new ArrayList<>(lits);
        this.id = idClausula;
    }

    public boolean estaVacia() { return literales.isEmpty(); }

    public boolean contiene(Literal lit) {
        for (Literal l : literales)
            if (l.equals(lit)) return true;
        return false;
    }

    /**
     * Genera el resolvente entre esta clausula y otra,
     * eliminando los literales complementarios en las posiciones dadas.
     */
    public Clausula resolver(Clausula otra, int posEsta, int posOtra, int nuevoId) {
        List<Literal> union = new ArrayList<>();
        for (int i = 0; i < literales.size(); i++) {
            if (i == posEsta) continue;
            boolean repetido = false;
            for (Literal l : union) if (l.equals(literales.get(i))) { repetido = true; break; }
            if (!repetido) union.add(literales.get(i));
        }
        for (int j = 0; j < otra.literales.size(); j++) {
            if (j == posOtra) continue;
            boolean repetido = false;
            for (Literal l : union) if (l.equals(otra.literales.get(j))) { repetido = true; break; }
            if (!repetido) union.add(otra.literales.get(j));
        }
        return new Clausula(union, nuevoId);
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Clausula)) return false;
        Clausula otra = (Clausula) obj;
        if (literales.size() != otra.literales.size()) return false;
        for (Literal l : literales)
            if (!otra.contiene(l)) return false;
        return true;
    }

    @Override
    public int hashCode() {
        return new HashSet<>(literales).hashCode();
    }

    public String toString() {
        if (estaVacia()) return "{ }";
        StringBuilder sb = new StringBuilder("{ ");
        for (int i = 0; i < literales.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(literales.get(i).toString());
        }
        return sb.append(" }").toString();
    }
}
