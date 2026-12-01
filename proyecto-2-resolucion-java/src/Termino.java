/**
 * Termino
 *
 * Unidad basica de los predicados en logica de primer orden.
 * Un termino puede ser:
 *   - Constante : objeto especifico del dominio  (Marco, Cesar)
 *   - Variable  : simbolo que se puede sustituir (x, y)
 *   - Funcion   : termino compuesto              (Sk1(x), Padre(y))
 */

import java.util.*;

public class Termino {

    public enum TipoTermino { CONSTANTE, VARIABLE, FUNCION }

    public TipoTermino   tipo;
    public String        nombre;
    public List<Termino> argumentos;

    /** Crea una constante (esVar=false) o variable (esVar=true) */
    public Termino(String n, boolean esVar) {
        this.nombre     = n;
        this.tipo       = esVar ? TipoTermino.VARIABLE : TipoTermino.CONSTANTE;
        this.argumentos = new ArrayList<>();
    }

    /** Crea una funcion con sus argumentos */
    public Termino(String n, List<Termino> args) {
        this.nombre     = n;
        this.argumentos = new ArrayList<>(args);
        this.tipo       = TipoTermino.FUNCION;
    }

    public boolean esConstante() { return tipo == TipoTermino.CONSTANTE; }
    public boolean esVariable()  { return tipo == TipoTermino.VARIABLE;  }
    public boolean esFuncion()   { return tipo == TipoTermino.FUNCION;   }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Termino)) return false;
        Termino otro = (Termino) obj;
        if (tipo != otro.tipo || !nombre.equals(otro.nombre)) return false;
        if (argumentos.size() != otro.argumentos.size()) return false;
        for (int i = 0; i < argumentos.size(); i++)
            if (!argumentos.get(i).equals(otro.argumentos.get(i))) return false;
        return true;
    }

    @Override
    public int hashCode() {
        return Objects.hash(tipo, nombre, argumentos);
    }

    public String toString() {
        if (esConstante() || esVariable()) return nombre;
        StringBuilder sb = new StringBuilder(nombre).append("(");
        for (int i = 0; i < argumentos.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(argumentos.get(i).toString());
        }
        return sb.append(")").toString();
    }
}
