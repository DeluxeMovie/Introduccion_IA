/**
 * Proyecto 2 - Inferencia por Resolucion
 * Pontificia Universidad Javeriana
 * Inteligencia Artificial - 2026
 *
 * Punto de entrada del programa.
 * Ejecuta dos pruebas:
 *   Prueba A: refutacion sin variables (logica proposicional)
 *   Prueba B: refutacion con unificacion - ejemplo Marco y Cesar
 *
 * Compilar:  javac src/*.java -d out/
 * Ejecutar:  java -cp out/ Main
 */

import java.io.PrintStream;
import java.util.*;

public class Main {

    public static void main(String[] args) throws Exception {
        System.setOut(new PrintStream(System.out, true, "UTF-8"));

        System.out.println("=================================================");
        System.out.println("   Inferencia por Resolucion - Proyecto 2");
        System.out.println("   Pontificia Universidad Javeriana");
        System.out.println("=================================================");

        // ---------------------------------------------------------
        // PRUEBA A: Resolucion sin variables
        //
        // Conocimiento en lenguaje natural:
        //   - Todo hombre es mortal.  (H => M)
        //   - Socrates es hombre.     (H)
        //
        // Pregunta: Socrates es mortal? (M)
        //
        // Representacion en FNC:
        //   [1] { ~H, M }   -- de H => M
        //   [2] { H }       -- hecho
        //   [3] { ~M }      -- negacion de la pregunta
        // ---------------------------------------------------------
        System.out.println("\n--- PRUEBA A: sin variables ---");
        System.out.println("Conocimiento: todo hombre es mortal. Socrates es hombre.");
        System.out.println("Pregunta: Socrates es mortal?");
        System.out.println();

        MotorDeResolucion motorA = new MotorDeResolucion(false);

        // [1] ~H v M
        Literal noHombre  = new Literal("H", new ArrayList<>(), true);
        Literal mortal    = new Literal("M", new ArrayList<>(), false);
        motorA.agregarClausula(new Clausula(Arrays.asList(noHombre, mortal), 0));

        // [2] H
        Literal hombre = new Literal("H", new ArrayList<>(), false);
        motorA.agregarClausula(new Clausula(Arrays.asList(hombre), 0));

        // negacion de la pregunta: ~M
        Literal noMortal  = new Literal("M", new ArrayList<>(), true);
        Clausula hipotesisA = new Clausula(Arrays.asList(noMortal), 0);

        boolean exitoA = motorA.resolver(hipotesisA);
        if (!exitoA)
            System.out.println("No fue posible demostrar la consulta.");

        // ---------------------------------------------------------
        // PRUEBA B: Resolucion con unificacion de variables
        //
        // Conocimiento en lenguaje natural:
        //   1. Marco es hombre.
        //   2. Marco es pompeyano.
        //   3. Todo pompeyano es romano.
        //   4. Cesar es gobernante.
        //   5. Todo romano es leal a Cesar o lo odia.
        //   6. Quien intenta asesinar a un gobernante no le es leal.
        //   7. Marco intento asesinar a Cesar.
        //
        // Pregunta: Marco odia a Cesar?
        // ---------------------------------------------------------
        System.out.println("\n--- PRUEBA B: con unificacion de variables ---");
        System.out.println("Pregunta: Marco odia a Cesar?");
        System.out.println();

        MotorDeResolucion motorB  = new MotorDeResolucion(true);
        ConversorFNC      conv    = new ConversorFNC();

        // objetos del dominio
        Termino Marco = new Termino("Marco", false);
        Termino Cesar = new Termino("Cesar", false);

        // variables de cuantificacion
        Termino vx = new Termino("x", true);
        Termino vy = new Termino("y", true);

        System.out.println("Convirtiendo base de conocimiento a FNC:");

        // 1. Hombre(Marco)
        motorB.agregarFormula(
            Formula.atomo("Hombre", Arrays.asList(Marco)), conv);

        // 2. Pompeyano(Marco)
        motorB.agregarFormula(
            Formula.atomo("Pompeyano", Arrays.asList(Marco)), conv);

        // 3. Ax: Pompeyano(x) => Romano(x)
        motorB.agregarFormula(
            Formula.paraTodo("x",
                Formula.implica(
                    Formula.atomo("Pompeyano", Arrays.asList(vx)),
                    Formula.atomo("Romano",    Arrays.asList(vx)))),
            conv);

        // 4. Gobernante(Cesar)
        motorB.agregarFormula(
            Formula.atomo("Gobernante", Arrays.asList(Cesar)), conv);

        // 5. Ax: Romano(x) => (Leal(x,Cesar) v Odia(x,Cesar))
        motorB.agregarFormula(
            Formula.paraTodo("x",
                Formula.implica(
                    Formula.atomo("Romano", Arrays.asList(vx)),
                    Formula.oOp(
                        Formula.atomo("Leal", Arrays.asList(vx, Cesar)),
                        Formula.atomo("Odia", Arrays.asList(vx, Cesar))))),
            conv);

        // 6. Ax Ay: (Hombre(x) ^ Gobernante(y) ^ IntentaAsesinar(x,y)) => ~Leal(x,y)
        motorB.agregarFormula(
            Formula.paraTodo("x",
                Formula.paraTodo("y",
                    Formula.implica(
                        Formula.yOp(
                            Formula.yOp(
                                Formula.atomo("Hombre",          Arrays.asList(vx)),
                                Formula.atomo("Gobernante",      Arrays.asList(vy))),
                            Formula.atomo("IntentaAsesinar",     Arrays.asList(vx, vy))),
                        Formula.no(
                            Formula.atomo("Leal", Arrays.asList(vx, vy)))))),
            conv);

        // 7. IntentaAsesinar(Marco, Cesar)
        motorB.agregarFormula(
            Formula.atomo("IntentaAsesinar", Arrays.asList(Marco, Cesar)), conv);

        // Negar la pregunta: ~Odia(Marco, Cesar)
        System.out.println("\nHipotesis negada: ~Odia(Marco, Cesar)");
        List<Clausula> negadas = conv.convertir(
            Formula.no(Formula.atomo("Odia", Arrays.asList(Marco, Cesar))));

        boolean exitoB = motorB.resolver(negadas.get(0));
        if (!exitoB)
            System.out.println("No fue posible demostrar la consulta.");

        System.out.println("\n=================================================");
        System.out.println("   Fin de la ejecucion");
        System.out.println("=================================================");
    }
}
