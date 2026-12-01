/**
 * BaseDeConocimiento
 *
 * Repositorio de clausulas en Forma Normal Conjuntiva.
 * Asigna un identificador secuencial a cada clausula registrada
 * y ofrece consulta de existencia para evitar duplicados.
 *
 * Ademas mantiene una pila (LIFO) de clausulas pendientes:
 *   - La clausula mas reciente queda en el tope (posicion 0).
 *   - La clausula mas antigua queda en el fondo.
 *   - Cuando dos clausulas se usan en una resolucion, se eliminan
 *     de la pila y la nueva resolvente se inserta en el tope.
 */

import java.util.*;

public class BaseDeConocimiento {

    public List<Clausula>  clausulas;   // historial completo de clausulas
    public Deque<Clausula> pila;        // clausulas pendientes (LIFO)
    public int             siguienteId;

    public BaseDeConocimiento() {
        this.clausulas   = new ArrayList<>();
        this.pila        = new ArrayDeque<>();
        this.siguienteId = 1;
    }

    /**
     * Registra una clausula: le asigna el proximo id, la guarda en el
     * historial completo y la empuja al tope de la pila de pendientes.
     */
    public void agregarClausula(Clausula c) {
        c.id = siguienteId++;
        clausulas.add(c);
        pila.addFirst(c);   // addFirst = push al tope (LIFO)
    }

    /** Elimina de la pila de pendientes la clausula con el id indicado. */
    public void eliminarDePilaPorId(int id) {
        Iterator<Clausula> it = pila.iterator();
        while (it.hasNext()) {
            if (it.next().id == id) {
                it.remove();
                return;
            }
        }
    }

    /** Indica si una clausula equivalente ya fue registrada en el historial. */
    public boolean yaExiste(Clausula c) {
        for (Clausula cl : clausulas)
            if (cl.equals(c)) return true;
        return false;
    }

    /** Imprime el historial completo de clausulas. */
    public void imprimir() {
        for (Clausula c : clausulas)
            System.out.println("  (" + c.id + ") " + c.toString());
    }

    /**
     * Imprime la pila de clausulas pendientes de mas reciente a mas antigua.
     * El tope (mas reciente) aparece primero con la etiqueta [TOP].
     */
    public void imprimirPila() {
        if (pila.isEmpty()) {
            System.out.println("  (pila vacia)");
            return;
        }
        int pos = 0;
        for (Clausula c : pila) {          // iteracion de addFirst a addLast = tope a fondo
            String etiqueta = (pos == 0) ? "[TOP]" : "     ";
            System.out.println("  " + etiqueta + " (" + c.id + ") " + c.toString());
            pos++;
        }
    }
}
