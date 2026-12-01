/**
 * ConversorFNC
 *
 * Transforma una formula arbitraria de logica de primer orden
 * a su representacion en Forma Normal Conjuntiva (FNC).
 *
 * El proceso sigue nueve transformaciones en cascada:
 *
 *  1. Eliminar equivalencias     F <=> G  ->  (F=>G) ^ (G=>F)
 *  2. Eliminar implicaciones     F => G   ->  ~F v G
 *  3. Interiorizar negaciones    De Morgan, doble negacion, cuantificadores
 *  4. Estandarizar variables     nombre unico por cuantificador
 *  5. Forma prenexa              cuantificadores al frente
 *  6. Skolemizar                 eliminar cuantificadores existenciales
 *  7. Eliminar universales       Ax F -> F  (queda implicito)
 *  8. Distribuir disyunciones    (F^G)vH -> (FvH)^(GvH)
 *  9. Extraer clausulas          separar cada disyuncion como clausula
 */

import java.util.*;

public class ConversorFNC {

    private int contSkolem;  // contador para nombres de Skolem unicos
    private int contVar;     // contador para estandarizacion de variables

    public ConversorFNC() { contSkolem = 0; contVar = 0; }

    /** Punto de entrada: devuelve las clausulas FNC de la formula dada */
    public List<Clausula> convertir(Formula f) {
        Formula e1 = eliminarEquivalencias(f);
        Formula e2 = eliminarImplicaciones(e1);
        Formula e3 = interiorizarNegaciones(e2);
        Formula e4 = estandarizarVariables(e3);
        Formula e5 = formaPrenexa(e4);
        List<String> univs = new ArrayList<>();
        Formula e6 = skolemizar(e5, univs);
        Formula e7 = quitarUniversales(e6);
        Formula e8 = distribuir(e7);
        return extraerClausulas(e8);
    }

    // 1. Eliminar equivalencias
    private Formula eliminarEquivalencias(Formula f) {
        switch (f.tipo) {
            case EQUIVALENCIA:
                return Formula.yOp(
                    Formula.implica(eliminarEquivalencias(f.izq), eliminarEquivalencias(f.der)),
                    Formula.implica(eliminarEquivalencias(f.der), eliminarEquivalencias(f.izq)));
            case ATOMO:       return f;
            case NEGACION:    return Formula.no(eliminarEquivalencias(f.izq));
            case CONJUNCION:  return Formula.yOp(eliminarEquivalencias(f.izq), eliminarEquivalencias(f.der));
            case DISYUNCION:  return Formula.oOp(eliminarEquivalencias(f.izq), eliminarEquivalencias(f.der));
            case IMPLICACION: return Formula.implica(eliminarEquivalencias(f.izq), eliminarEquivalencias(f.der));
            case PARATODO:    return Formula.paraTodo(f.variable, eliminarEquivalencias(f.izq));
            case EXISTE:      return Formula.existe(f.variable, eliminarEquivalencias(f.izq));
            default:          return f;
        }
    }

    // 2. Eliminar implicaciones
    private Formula eliminarImplicaciones(Formula f) {
        switch (f.tipo) {
            case IMPLICACION:
                return Formula.oOp(Formula.no(eliminarImplicaciones(f.izq)), eliminarImplicaciones(f.der));
            case ATOMO:      return f;
            case NEGACION:   return Formula.no(eliminarImplicaciones(f.izq));
            case CONJUNCION: return Formula.yOp(eliminarImplicaciones(f.izq), eliminarImplicaciones(f.der));
            case DISYUNCION: return Formula.oOp(eliminarImplicaciones(f.izq), eliminarImplicaciones(f.der));
            case PARATODO:   return Formula.paraTodo(f.variable, eliminarImplicaciones(f.izq));
            case EXISTE:     return Formula.existe(f.variable, eliminarImplicaciones(f.izq));
            default:         return f;
        }
    }

    // 3. Interiorizar negaciones (De Morgan + doble negacion + cuantificadores)
    private Formula interiorizarNegaciones(Formula f) {
        if (f.tipo != Formula.Tipo.NEGACION) {
            switch (f.tipo) {
                case ATOMO:      return f;
                case CONJUNCION: return Formula.yOp(interiorizarNegaciones(f.izq), interiorizarNegaciones(f.der));
                case DISYUNCION: return Formula.oOp(interiorizarNegaciones(f.izq), interiorizarNegaciones(f.der));
                case PARATODO:   return Formula.paraTodo(f.variable, interiorizarNegaciones(f.izq));
                case EXISTE:     return Formula.existe(f.variable, interiorizarNegaciones(f.izq));
                default:         return f;
            }
        }
        Formula interior = f.izq;
        switch (interior.tipo) {
            case NEGACION:   return interiorizarNegaciones(interior.izq);
            case CONJUNCION:
                return Formula.oOp(interiorizarNegaciones(Formula.no(interior.izq)),
                                   interiorizarNegaciones(Formula.no(interior.der)));
            case DISYUNCION:
                return Formula.yOp(interiorizarNegaciones(Formula.no(interior.izq)),
                                   interiorizarNegaciones(Formula.no(interior.der)));
            case PARATODO:
                return Formula.existe(interior.variable, interiorizarNegaciones(Formula.no(interior.izq)));
            case EXISTE:
                return Formula.paraTodo(interior.variable, interiorizarNegaciones(Formula.no(interior.izq)));
            default: return f;
        }
    }

    // 4. Estandarizar variables
    private Formula estandarizarVariables(Formula f) {
        return estandarizarRec(f, new LinkedHashMap<>());
    }

    private Formula estandarizarRec(Formula f, Map<String, String> mapa) {
        switch (f.tipo) {
            case ATOMO: {
                List<Termino> args = new ArrayList<>();
                for (Termino t : f.argumentos) args.add(aplicarMapa(t, mapa));
                return Formula.atomo(f.predicado, args);
            }
            case NEGACION:   return Formula.no(estandarizarRec(f.izq, mapa));
            case CONJUNCION: return Formula.yOp(estandarizarRec(f.izq, mapa), estandarizarRec(f.der, mapa));
            case DISYUNCION: return Formula.oOp(estandarizarRec(f.izq, mapa), estandarizarRec(f.der, mapa));
            case PARATODO:
            case EXISTE: {
                contVar++;
                String nuevo = f.variable + contVar;
                Map<String, String> m2 = new LinkedHashMap<>(mapa);
                m2.put(f.variable, nuevo);
                Formula cuerpo = estandarizarRec(f.izq, m2);
                return f.tipo == Formula.Tipo.PARATODO
                    ? Formula.paraTodo(nuevo, cuerpo)
                    : Formula.existe(nuevo, cuerpo);
            }
            default: return f;
        }
    }

    private Termino aplicarMapa(Termino t, Map<String, String> mapa) {
        if (t.esVariable()) {
            if (mapa.containsKey(t.nombre)) return new Termino(mapa.get(t.nombre), true);
            return t;
        }
        if (t.esConstante()) return t;
        List<Termino> args = new ArrayList<>();
        for (Termino arg : t.argumentos) args.add(aplicarMapa(arg, mapa));
        return new Termino(t.nombre, args);
    }

    // 5. Forma prenexa: cuantificadores al frente
    private Formula formaPrenexa(Formula f) {
        if (f.tipo == Formula.Tipo.ATOMO)    return f;
        if (f.tipo == Formula.Tipo.NEGACION) return Formula.no(formaPrenexa(f.izq));
        if (f.tipo == Formula.Tipo.PARATODO) return Formula.paraTodo(f.variable, formaPrenexa(f.izq));
        if (f.tipo == Formula.Tipo.EXISTE)   return Formula.existe(f.variable, formaPrenexa(f.izq));
        if (f.tipo == Formula.Tipo.CONJUNCION || f.tipo == Formula.Tipo.DISYUNCION) {
            Formula li = formaPrenexa(f.izq);
            Formula ld = formaPrenexa(f.der);
            Formula nucleo = (f.tipo == Formula.Tipo.CONJUNCION) ? Formula.yOp(li, ld) : Formula.oOp(li, ld);
            return sacarCuantificadores(nucleo);
        }
        return f;
    }

    private Formula sacarCuantificadores(Formula f) {
        if (f.tipo != Formula.Tipo.CONJUNCION && f.tipo != Formula.Tipo.DISYUNCION) return f;
        boolean esConj = f.tipo == Formula.Tipo.CONJUNCION;
        Formula li = f.izq, ld = f.der;
        if (li.tipo == Formula.Tipo.PARATODO) {
            Formula n = esConj ? Formula.yOp(li.izq, ld) : Formula.oOp(li.izq, ld);
            return Formula.paraTodo(li.variable, sacarCuantificadores(n));
        }
        if (li.tipo == Formula.Tipo.EXISTE) {
            Formula n = esConj ? Formula.yOp(li.izq, ld) : Formula.oOp(li.izq, ld);
            return Formula.existe(li.variable, sacarCuantificadores(n));
        }
        if (ld.tipo == Formula.Tipo.PARATODO) {
            Formula n = esConj ? Formula.yOp(li, ld.izq) : Formula.oOp(li, ld.izq);
            return Formula.paraTodo(ld.variable, sacarCuantificadores(n));
        }
        if (ld.tipo == Formula.Tipo.EXISTE) {
            Formula n = esConj ? Formula.yOp(li, ld.izq) : Formula.oOp(li, ld.izq);
            return Formula.existe(ld.variable, sacarCuantificadores(n));
        }
        return f;
    }

    // 6. Skolemizacion
    private Formula skolemizar(Formula f, List<String> univs) {
        switch (f.tipo) {
            case PARATODO: {
                List<String> u2 = new ArrayList<>(univs); u2.add(f.variable);
                return Formula.paraTodo(f.variable, skolemizar(f.izq, u2));
            }
            case EXISTE: {
                contSkolem++;
                String sk = "Sk" + contSkolem;
                Termino rep;
                if (univs.isEmpty()) {
                    rep = new Termino(sk, false);
                } else {
                    List<Termino> args = new ArrayList<>();
                    for (String v : univs) args.add(new Termino(v, true));
                    rep = new Termino(sk, args);
                }
                return skolemizar(reemplazarVar(f.variable, rep, f.izq), univs);
            }
            case ATOMO:      return f;
            case NEGACION:   return Formula.no(skolemizar(f.izq, univs));
            case CONJUNCION: return Formula.yOp(skolemizar(f.izq, univs), skolemizar(f.der, univs));
            case DISYUNCION: return Formula.oOp(skolemizar(f.izq, univs), skolemizar(f.der, univs));
            default:         return f;
        }
    }

    private Formula reemplazarVar(String var, Termino rep, Formula f) {
        switch (f.tipo) {
            case ATOMO: {
                List<Termino> args = new ArrayList<>();
                for (Termino t : f.argumentos) args.add(reemplazarEnTermino(var, rep, t));
                return Formula.atomo(f.predicado, args);
            }
            case NEGACION:   return Formula.no(reemplazarVar(var, rep, f.izq));
            case CONJUNCION: return Formula.yOp(reemplazarVar(var, rep, f.izq), reemplazarVar(var, rep, f.der));
            case DISYUNCION: return Formula.oOp(reemplazarVar(var, rep, f.izq), reemplazarVar(var, rep, f.der));
            case PARATODO:   if (f.variable.equals(var)) return f;
                             return Formula.paraTodo(f.variable, reemplazarVar(var, rep, f.izq));
            case EXISTE:     if (f.variable.equals(var)) return f;
                             return Formula.existe(f.variable, reemplazarVar(var, rep, f.izq));
            default: return f;
        }
    }

    private Termino reemplazarEnTermino(String var, Termino rep, Termino t) {
        if (t.esVariable() && t.nombre.equals(var)) return rep;
        if (t.esConstante() || t.esVariable()) return t;
        List<Termino> args = new ArrayList<>();
        for (Termino arg : t.argumentos) args.add(reemplazarEnTermino(var, rep, arg));
        return new Termino(t.nombre, args);
    }

    // 7. Quitar cuantificadores universales (quedan implicitos)
    private Formula quitarUniversales(Formula f) {
        switch (f.tipo) {
            case PARATODO:   return quitarUniversales(f.izq);
            case ATOMO:      return f;
            case NEGACION:   return Formula.no(quitarUniversales(f.izq));
            case CONJUNCION: return Formula.yOp(quitarUniversales(f.izq), quitarUniversales(f.der));
            case DISYUNCION: return Formula.oOp(quitarUniversales(f.izq), quitarUniversales(f.der));
            default:         return f;
        }
    }

    // 8. Distribuir disyunciones sobre conjunciones
    private Formula distribuir(Formula f) {
        if (f.tipo == Formula.Tipo.CONJUNCION)
            return Formula.yOp(distribuir(f.izq), distribuir(f.der));
        if (f.tipo == Formula.Tipo.DISYUNCION) {
            Formula di = distribuir(f.izq);
            Formula dd = distribuir(f.der);
            if (di.tipo == Formula.Tipo.CONJUNCION)
                return Formula.yOp(distribuir(Formula.oOp(di.izq, dd)),
                                   distribuir(Formula.oOp(di.der, dd)));
            if (dd.tipo == Formula.Tipo.CONJUNCION)
                return Formula.yOp(distribuir(Formula.oOp(di, dd.izq)),
                                   distribuir(Formula.oOp(di, dd.der)));
            return Formula.oOp(di, dd);
        }
        return f;
    }

    // 9. Extraer clausulas individuales del arbol en FNC
    private List<Clausula> extraerClausulas(Formula f) {
        List<Clausula> lista = new ArrayList<>();
        descomponerConj(f, lista);
        return lista;
    }

    private void descomponerConj(Formula f, List<Clausula> lista) {
        if (f.tipo == Formula.Tipo.CONJUNCION) {
            descomponerConj(f.izq, lista);
            descomponerConj(f.der, lista);
        } else {
            List<Literal> lits = new ArrayList<>();
            recogerLiterales(f, lits);
            lista.add(new Clausula(lits, 0));
        }
    }

    private void recogerLiterales(Formula f, List<Literal> lits) {
        if (f.tipo == Formula.Tipo.DISYUNCION) {
            recogerLiterales(f.izq, lits);
            recogerLiterales(f.der, lits);
        } else if (f.tipo == Formula.Tipo.ATOMO) {
            lits.add(new Literal(f.predicado, f.argumentos, false));
        } else if (f.tipo == Formula.Tipo.NEGACION && f.izq.tipo == Formula.Tipo.ATOMO) {
            lits.add(new Literal(f.izq.predicado, f.izq.argumentos, true));
        }
    }
}
