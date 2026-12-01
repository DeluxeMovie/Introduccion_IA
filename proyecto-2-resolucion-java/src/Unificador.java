/**
 * Unificador
 *
 * Implementa el algoritmo de unificacion de Robinson (1965).
 * Dado dos literales con el mismo predicado, busca la sustitucion
 * mas general (SMG) que los hace identicos.
 *
 * Incluye occur-check para prevenir sustituciones circulares.
 */

import java.util.*;

public class Unificador {

    /** Resultado de un intento de unificacion */
    public static class ResultadoUnificacion {
        public boolean     exito;
        public Sustitucion mgu;

        public ResultadoUnificacion(boolean exito, Sustitucion mgu) {
            this.exito = exito;
            this.mgu   = mgu;
        }
    }

    /** Intenta unificar dos literales con el mismo predicado */
    public ResultadoUnificacion unificar(Literal p, Literal q) {
        if (!p.predicado.equals(q.predicado))
            return new ResultadoUnificacion(false, new Sustitucion());
        if (p.argumentos.size() != q.argumentos.size())
            return new ResultadoUnificacion(false, new Sustitucion());

        Sustitucion theta = new Sustitucion();
        if (!unificarListas(p.argumentos, q.argumentos, theta))
            return new ResultadoUnificacion(false, new Sustitucion());

        return new ResultadoUnificacion(true, theta);
    }

    /** Unifica dos terminos extendiendo theta si es posible */
    private boolean unificarTerminos(Termino p, Termino q, Sustitucion theta) {
        Termino tp = theta.aplicar(p);
        Termino tq = theta.aplicar(q);

        if (tp.equals(tq)) return true;

        if (tp.esVariable()) {
            if (ocurreEn(tp.nombre, tq)) return false;
            theta.enlazar(tp.nombre, tq);
            return true;
        }
        if (tq.esVariable()) {
            if (ocurreEn(tq.nombre, tp)) return false;
            theta.enlazar(tq.nombre, tp);
            return true;
        }
        if (tp.esFuncion() && tq.esFuncion()) {
            if (!tp.nombre.equals(tq.nombre)) return false;
            if (tp.argumentos.size() != tq.argumentos.size()) return false;
            return unificarListas(tp.argumentos, tq.argumentos, theta);
        }
        return false;
    }

    /** Unifica dos listas de terminos posicion a posicion */
    private boolean unificarListas(List<Termino> ps, List<Termino> qs, Sustitucion theta) {
        if (ps.size() != qs.size()) return false;
        for (int i = 0; i < ps.size(); i++)
            if (!unificarTerminos(ps.get(i), qs.get(i), theta)) return false;
        return true;
    }

    /** Comprueba si una variable aparece dentro de un termino (occur-check) */
    private boolean ocurreEn(String var, Termino t) {
        if (t.esVariable())  return t.nombre.equals(var);
        if (t.esConstante()) return false;
        for (Termino arg : t.argumentos)
            if (ocurreEn(var, arg)) return true;
        return false;
    }
}
