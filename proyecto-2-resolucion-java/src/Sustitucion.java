/**
 * Sustitucion
 *
 * Mapa de ligaduras variable -> termino que se construye
 * durante la unificacion.
 *
 * Ejemplo: { x1/Marco, y2/Cesar }
 *
 * Puede aplicarse a terminos, literales o clausulas completas
 * para generar versiones con las variables reemplazadas.
 */

import java.util.*;

public class Sustitucion {

    public Map<String, Termino> ligaduras;

    public Sustitucion() {
        this.ligaduras = new LinkedHashMap<>();
    }

    /** Copia de otra sustitucion */
    public Sustitucion(Sustitucion otra) {
        this.ligaduras = new LinkedHashMap<>(otra.ligaduras);
    }

    public void enlazar(String var, Termino t) { ligaduras.put(var, t); }

    public boolean estaEnlazada(String var) { return ligaduras.containsKey(var); }

    public Termino buscar(String var) { return ligaduras.get(var); }

    public boolean estaVacia() { return ligaduras.isEmpty(); }

    /** Aplica la sustitucion recursivamente hasta alcanzar un punto fijo */
    public Termino aplicar(Termino t) {
        if (t.esConstante()) return t;
        if (t.esVariable()) {
            if (estaEnlazada(t.nombre)) return aplicar(buscar(t.nombre));
            return t;
        }
        List<Termino> args = new ArrayList<>();
        for (Termino arg : t.argumentos) args.add(aplicar(arg));
        return new Termino(t.nombre, args);
    }

    public Literal aplicar(Literal lit) {
        List<Termino> args = new ArrayList<>();
        for (Termino arg : lit.argumentos) args.add(aplicar(arg));
        return new Literal(lit.predicado, args, lit.estaNegado);
    }

    public Clausula aplicar(Clausula c) {
        List<Literal> lits = new ArrayList<>();
        for (Literal l : c.literales) lits.add(aplicar(l));
        return new Clausula(lits, c.id);
    }

    public String toString() {
        if (ligaduras.isEmpty()) return "{}";
        StringBuilder sb = new StringBuilder("{");
        boolean primero = true;
        for (Map.Entry<String, Termino> e : ligaduras.entrySet()) {
            if (!primero) sb.append(", ");
            sb.append(e.getKey()).append("/").append(e.getValue().toString());
            primero = false;
        }
        return sb.append("}").toString();
    }
}
