/**
 * MotorDeResolucion
 *
 * Nucleo del sistema de inferencia. Implementa la demostracion
 * por refutacion: niega la consulta, la agrega a la base y
 * aplica resolucion hasta obtener la clausula vacia (contradiccion).
 *
 * Modo sin variables: compara literales directamente.
 * Modo con variables: usa el algoritmo de Robinson para unificar.
 *
 * Las clausulas pendientes se organizan en una pila (LIFO):
 *   - La clausula mas reciente esta en el tope y se intenta primero.
 *   - Cuando dos clausulas se resuelven, ambas se eliminan de la pila
 *     y la nueva resolvente se inserta en el tope.
 *   - El estado de la pila se muestra antes de cada paso de resolucion.
 *
 * Para evitar trabajo innecesario se aplica la estrategia de
 * conjunto de soporte: en cada paso al menos una de las dos
 * clausulas debe descender de la hipotesis negada.
 */

import java.util.*;

public class MotorDeResolucion {

    public  BaseDeConocimiento base;
    public  boolean            modoUnificacion;
    private Unificador         unificador;
    private int                selloRenombre;
    private List<Integer>      soporte;      // ids en el conjunto de soporte

    public MotorDeResolucion(boolean usarUnificacion) {
        this.base            = new BaseDeConocimiento();
        this.modoUnificacion = usarUnificacion;
        this.unificador      = new Unificador();
        this.selloRenombre   = 0;
        this.soporte         = new ArrayList<>();
    }

    /** Agrega una clausula a la base. Si hay variables, las renombra primero. */
    public void agregarClausula(Clausula c) {
        if (modoUnificacion) c = frescasVariables(c);
        base.agregarClausula(c);
    }

    /**
     * Convierte una formula LPO a FNC, registra cada clausula obtenida
     * e imprime la formula original junto con su representacion clausal.
     */
    public void agregarFormula(Formula f, ConversorFNC conv) {
        System.out.println("  " + f.toString());
        List<Clausula> resultado = conv.convertir(f);
        for (Clausula c : resultado) {
            System.out.println("    => " + c.toString());
            agregarClausula(c);
        }
    }

    /**
     * Intenta refutar la hipotesis negada.
     * Devuelve true si se llega a la clausula vacia (consulta demostrada).
     *
     * La pila de pendientes arranca con todas las clausulas de la base
     * (la hipotesis negada en el tope por ser la ultima en agregarse).
     * En cada paso se busca el par resolvible mas cercano al tope,
     * se eliminan esas dos clausulas de la pila y la resolvente
     * se inserta en el tope.
     */
    public boolean resolver(Clausula hipotesisNegada) {
        if (modoUnificacion) hipotesisNegada = frescasVariables(hipotesisNegada);
        base.agregarClausula(hipotesisNegada);

        // La hipotesis negada es el punto de partida del conjunto de soporte
        int idInicial = base.clausulas.get(base.clausulas.size() - 1).id;
        soporte.add(idInicial);

        System.out.println("\n--- Clausulas en la base ---");
        base.imprimir();
        System.out.println("\n--- Aplicando resolucion por refutacion ---");

        int paso = 1;

        while (true) {
            // Mostrar estado actual de la pila de pendientes
            System.out.println("\n-- Clausulas pendientes (pila) --");
            base.imprimirPila();

            // Snapshot de la pila como lista para iterar con indices
            // El indice 0 corresponde al tope (mas reciente)
            List<Clausula> lista = new ArrayList<>(base.pila);

            boolean huboAvance = false;

            // La segunda clausula (indice 1) es la participante fija en cada paso.
            // Se busca entre el resto de la pila cualquier pareja con la que resuelva.
            if (lista.size() < 2) {
                System.out.println("\nLa pila tiene menos de dos clausulas, no hay pares posibles.");
                System.out.println(">>> NO DEMOSTRADO <<<");
                return false;
            }

            Clausula ci = lista.get(1);   // segunda desde el tope (fija)

            bucle:
            for (int j = 0; j < lista.size(); j++) {
                if (j == 1) continue;      // no resolver una clausula consigo misma

                    Clausula cj = lista.get(j);

                    for (int a = 0; a < ci.literales.size(); a++) {
                        for (int b = 0; b < cj.literales.size(); b++) {

                            Literal la = ci.literales.get(a);
                            Literal lb = cj.literales.get(b);

                            Sustitucion mgu        = new Sustitucion();
                            boolean     resolubles = false;

                            if (!modoUnificacion) {
                                resolubles = la.esComplementario(lb);
                            } else {
                                if (la.estaNegado != lb.estaNegado
                                        && la.predicado.equals(lb.predicado)) {
                                    Literal posA = la.estaNegado ? la.inversion() : la;
                                    Literal posB = lb.estaNegado ? lb.inversion() : lb;
                                    Unificador.ResultadoUnificacion intento =
                                            unificador.unificar(posA, posB);
                                    if (intento.exito) {
                                        resolubles = true;
                                        mgu = intento.mgu;
                                    }
                                }
                            }

                            if (!resolubles) continue;

                            // Aplicar sustitucion si la hay
                            Clausula ciAplicada = ci;
                            Clausula cjAplicada = cj;
                            if (modoUnificacion && !mgu.estaVacia()) {
                                ciAplicada = mgu.aplicar(ci);
                                cjAplicada = mgu.aplicar(cj);
                            }
                            Clausula nueva = ciAplicada.resolver(cjAplicada, a, b, base.siguienteId);

                            // Ignorar duplicados no vacios
                            if (base.yaExiste(nueva) && !nueva.estaVacia()) continue;

                            System.out.print("\n[Paso " + paso++ + "]  "
                                    + "(" + ci.id + ") + (" + cj.id + ")");
                            if (modoUnificacion && !mgu.estaVacia())
                                System.out.print("   sustitucion: " + mgu.toString());

                            if (nueva.estaVacia()) {
                                System.out.println("   =>  {}  <-- contradiccion encontrada");
                                System.out.println("\n>>> DEMOSTRADO <<<");
                                System.out.println("La consulta es verdadera.");
                                return true;
                            }

                            System.out.println("   =>  (" + base.siguienteId + "): " + nueva.toString());

                            // Eliminar las dos clausulas usadas de la pila
                            base.eliminarDePilaPorId(ci.id);
                            base.eliminarDePilaPorId(cj.id);

                            // Insertar la nueva resolvente en el tope de la pila
                            soporte.add(base.siguienteId);
                            base.agregarClausula(nueva);

                            huboAvance = true;
                            break bucle;
                        }
                    }
            }

            if (!huboAvance) {
                System.out.println("\nNo quedan pares resolvibles en la pila.");
                System.out.println(">>> NO DEMOSTRADO <<<");
                return false;
            }
        }
    }

    // --- auxiliares privados ---

    private boolean enSoporte(int id) {
        for (int s : soporte) if (s == id) return true;
        return false;
    }

    /** Renombra las variables de una clausula con un sufijo unico. */
    private Clausula frescasVariables(Clausula c) {
        selloRenombre++;
        String sufijo = "_" + selloRenombre;
        List<Literal> lits = new ArrayList<>();
        for (Literal lit : c.literales) {
            List<Termino> args = new ArrayList<>();
            for (Termino t : lit.argumentos)
                args.add(renombrarRec(t, sufijo));
            lits.add(new Literal(lit.predicado, args, lit.estaNegado));
        }
        return new Clausula(lits, c.id);
    }

    private Termino renombrarRec(Termino t, String sufijo) {
        if (t.esVariable())  return new Termino(t.nombre + sufijo, true);
        if (t.esConstante()) return t;
        List<Termino> args = new ArrayList<>();
        for (Termino arg : t.argumentos)
            args.add(renombrarRec(arg, sufijo));
        return new Termino(t.nombre, args);
    }
}
