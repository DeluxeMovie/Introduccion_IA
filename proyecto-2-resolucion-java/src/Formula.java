/**
 * Formula
 *
 * Arbol sintactico de una formula de logica de primer orden.
 * Cada nodo almacena su tipo y los hijos que correspondan.
 *
 * Tipos soportados:
 *   ATOMO        Pred(t1,...,tn)
 *   NEGACION     ~F
 *   CONJUNCION   F ^ G
 *   DISYUNCION   F v G
 *   IMPLICACION  F => G
 *   EQUIVALENCIA F <=> G
 *   PARATODO     Ax F
 *   EXISTE       Ex F
 *
 * Se construye exclusivamente a traves de los metodos estaticos.
 */

import java.util.*;

public class Formula {

    public enum Tipo {
        ATOMO, NEGACION, CONJUNCION, DISYUNCION,
        IMPLICACION, EQUIVALENCIA, PARATODO, EXISTE
    }

    public Tipo          tipo;
    public String        predicado;   // solo en ATOMO
    public List<Termino> argumentos;  // solo en ATOMO
    public String        variable;    // solo en PARATODO / EXISTE
    public Formula       izq;
    public Formula       der;

    private Formula() { this.argumentos = new ArrayList<>(); }

    // --- constructores estaticos ---

    public static Formula atomo(String pred, List<Termino> args) {
        Formula f = new Formula();
        f.tipo = Tipo.ATOMO; f.predicado = pred;
        f.argumentos = new ArrayList<>(args);
        return f;
    }

    public static Formula no(Formula f) {
        Formula r = new Formula(); r.tipo = Tipo.NEGACION; r.izq = f; return r;
    }

    public static Formula yOp(Formula f, Formula g) {
        Formula r = new Formula(); r.tipo = Tipo.CONJUNCION; r.izq = f; r.der = g; return r;
    }

    public static Formula oOp(Formula f, Formula g) {
        Formula r = new Formula(); r.tipo = Tipo.DISYUNCION; r.izq = f; r.der = g; return r;
    }

    public static Formula implica(Formula f, Formula g) {
        Formula r = new Formula(); r.tipo = Tipo.IMPLICACION; r.izq = f; r.der = g; return r;
    }

    public static Formula equivale(Formula f, Formula g) {
        Formula r = new Formula(); r.tipo = Tipo.EQUIVALENCIA; r.izq = f; r.der = g; return r;
    }

    public static Formula paraTodo(String var, Formula f) {
        Formula r = new Formula(); r.tipo = Tipo.PARATODO; r.variable = var; r.izq = f; return r;
    }

    public static Formula existe(String var, Formula f) {
        Formula r = new Formula(); r.tipo = Tipo.EXISTE; r.variable = var; r.izq = f; return r;
    }

    public String toString() {
        switch (tipo) {
            case ATOMO: {
                StringBuilder s = new StringBuilder(predicado);
                if (!argumentos.isEmpty()) {
                    s.append("(");
                    for (int i = 0; i < argumentos.size(); i++) {
                        if (i > 0) s.append(", ");
                        s.append(argumentos.get(i).toString());
                    }
                    s.append(")");
                }
                return s.toString();
            }
            case NEGACION:     return "~(" + izq + ")";
            case CONJUNCION:   return "(" + izq + " ^ " + der + ")";
            case DISYUNCION:   return "(" + izq + " v " + der + ")";
            case IMPLICACION:  return "(" + izq + " => " + der + ")";
            case EQUIVALENCIA: return "(" + izq + " <=> " + der + ")";
            case PARATODO:     return "Ax[" + variable + "] " + izq;
            case EXISTE:       return "Ex[" + variable + "] " + izq;
            default:           return "?";
        }
    }
}
