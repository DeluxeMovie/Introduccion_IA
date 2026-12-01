#include "MotorInferencia.h"
#include <iostream>
#include <iomanip>
#include <algorithm>   // min(), max()
using namespace std;

// -------------------------------------------------------
// Constructor
// Guarda referencias a las tres variables lingüísticas y
// a la base de conocimiento. Trabaja sobre los objetos
// originales, no hace copias.
// -------------------------------------------------------
MotorInferencia::MotorInferencia(VariableLinguistica& e1, VariableLinguistica& e2,
                                 VariableLinguistica& sal, BaseConocimiento& bc)
    : entrada1(e1), entrada2(e2), salida(sal), base(bc) {}


// -------------------------------------------------------
// inferir(v1, v2)
// -------------------------------------------------------
// Orquesta los 4 pasos del proceso Mamdani.
// Imprime una traza completa del proceso en pantalla.
// Retorna el valor real defuzzificado de la salida (propina).
// -------------------------------------------------------
double MotorInferencia::inferir(double v1, double v2) {
    cout << "\n==================================================" << endl;
    cout << "   MOTOR DE INFERENCIA DIFUSA - MAMDANI" << endl;
    cout << "   Caso: Propina en Restaurante" << endl;
    cout << "==================================================" << endl;
    cout << "   " << entrada1.getNombre() << " = " << v1 << " / 10" << endl;
    cout << "   " << entrada2.getNombre() << " = " << v2 << " / 10" << endl;

    // Ejecutamos los 4 pasos del proceso
    paso1_fuzzificar(v1, v2);
    map<string, double> activaciones = paso2y3_evaluarYAgregar();
    double resultado = paso4_defuzzificar(activaciones);

    cout << "\n--------------------------------------------------" << endl;
    cout << "   RESULTADO: " << salida.getNombre()
         << " recomendada = " << fixed << setprecision(2)
         << resultado << "%" << endl;
    cout << "==================================================" << endl;

    return resultado;
}


// -------------------------------------------------------
// PASO 1: Fuzzificación
// -------------------------------------------------------
// Le pide a cada variable de entrada que calcule
// la membresía de TODOS sus conjuntos para el valor dado.
//
// Después de este paso, por ejemplo con Servicio = 6.0:
//   Pesimo    → mu = 0.00
//   Malo      → mu = 0.00
//   Regular   → mu = 0.50   (en la rampa bajando de (3,5,7))
//   Bueno     → mu = 0.50   (en la rampa subiendo de (5,7,9))
//   Excelente → mu = 0.00
// -------------------------------------------------------
void MotorInferencia::paso1_fuzzificar(double v1, double v2) {
    cout << "\n--- PASO 1: FUZZIFICACION ---" << endl;

    // Fuzzificamos la primera entrada (Servicio)
    entrada1.fuzzificar(v1);
    cout << "  " << entrada1.getNombre() << " = " << v1 << endl;
    for (const ConjuntoDifuso& c : entrada1.getConjuntos()) {
        // Solo imprimimos los conjuntos con membresía > 0 para mayor claridad
        cout << "    " << setw(12) << left << c.getNombre()
             << " mu = " << fixed << setprecision(4) << c.getMembresia();
        if (c.getMembresia() > 0.0) cout << "  <-- activo";
        cout << endl;
    }

    // Fuzzificamos la segunda entrada (Comida)
    entrada2.fuzzificar(v2);
    cout << "  " << entrada2.getNombre() << " = " << v2 << endl;
    for (const ConjuntoDifuso& c : entrada2.getConjuntos()) {
        cout << "    " << setw(12) << left << c.getNombre()
             << " mu = " << fixed << setprecision(4) << c.getMembresia();
        if (c.getMembresia() > 0.0) cout << "  <-- activo";
        cout << endl;
    }
}


// -------------------------------------------------------
// PASOS 2 y 3: Evaluación de Reglas y Agregación
// -------------------------------------------------------
// PASO 2 — Evaluación (AND = mínimo):
//   Para cada regla buscamos las membresías de sus antecedentes
//   y calculamos: activación = min(mu_antecedente1, mu_antecedente2)
//   Esto representa la fuerza con que esa regla se dispara.
//
// PASO 3 — Agregación (OR = máximo):
//   Si dos reglas concluyen el mismo conjunto de salida
//   (ej: ambas dicen "Propina es Media"), tomamos el máximo
//   de sus activaciones. Así evitamos sumar doble la misma zona.
//
// Retorna un mapa:  nombre_conjunto_salida → activación_máxima
// -------------------------------------------------------
map<string, double> MotorInferencia::paso2y3_evaluarYAgregar() {
    cout << "\n--- PASOS 2 y 3: EVALUACION DE REGLAS Y AGREGACION ---" << endl;

    // Inicializamos el mapa de activaciones con 0 para cada conjunto de salida
    map<string, double> activaciones;
    for (const ConjuntoDifuso& c : salida.getConjuntos()) {
        activaciones[c.getNombre()] = 0.0;
    }

    int numRegla = 1;
    // Recorremos TODAS las reglas de la base de conocimiento
    for (const Regla& r : base.getReglas()) {

        double mu1 = 0.0; // Membresía del primer antecedente
        double mu2 = 0.0; // Membresía del segundo antecedente

        // Buscamos en entrada1 el conjunto que la regla menciona
        // y tomamos su membresía ya calculada en el paso 1
        for (const ConjuntoDifuso& c : entrada1.getConjuntos()) {
            if (c.getNombre() == r.getConjunto1()) {
                mu1 = c.getMembresia();
                break; // Encontrado, salimos del for
            }
        }

        // Igual para entrada2
        for (const ConjuntoDifuso& c : entrada2.getConjuntos()) {
            if (c.getNombre() == r.getConjunto2()) {
                mu2 = c.getMembresia();
                break;
            }
        }

        // PASO 2: AND difuso = MÍNIMO de las dos membresías
        // Esto es la activación de la regla (qué tanto se dispara)
        double activacion = min(mu1, mu2);

        // Mostramos la traza de esta regla
        cout << "  R" << numRegla++ << ": IF "
             << r.getConjunto1() << "(" << fixed << setprecision(2) << mu1 << ")"
             << " AND "
             << r.getConjunto2() << "(" << fixed << setprecision(2) << mu2 << ")"
             << " => " << r.getConjuntoSalida()
             << " con activacion = min = " << fixed << setprecision(4) << activacion;

        // PASO 3: Agregación — guardamos el MÁXIMO
        // Si esta activación supera la ya registrada para ese conjunto,
        // actualizamos. De lo contrario, la ignoramos.
        string cSal = r.getConjuntoSalida();
        if (activacion > activaciones[cSal]) {
            activaciones[cSal] = activacion;
            cout << "  [ACTUALIZA MAX]";
        }
        cout << endl;
    }

    // Resumen de activaciones finales por conjunto de salida
    cout << "\n  Activaciones finales (post-agregacion):" << endl;
    for (const ConjuntoDifuso& c : salida.getConjuntos()) {
        cout << "    " << setw(8) << left << c.getNombre()
             << " => " << fixed << setprecision(4) << activaciones[c.getNombre()] << endl;
    }

    return activaciones;
}


// -------------------------------------------------------
// PASO 4: Defuzzificación por Centroide
// -------------------------------------------------------
// Discretizamos el universo de salida [0, 30] en NUM_PUNTOS puntos.
// Para cada punto x:
//   1. Calculamos la membresía de cada conjunto de salida en x
//   2. RECORTE: mu_recortada = min(activacion_del_conjunto, mu(x))
//      (cortamos la función al nivel de la activación de la regla)
//   3. MAXIMO entre conjuntos: tomamos el mayor mu recortado en x
//
// Luego aplicamos la fórmula del centroide:
//
//          Σ [ x · mu_max(x) ]
//   C  =  ─────────────────────
//              Σ [ mu_max(x) ]
//
// El centroide C es el valor final de propina.
// -------------------------------------------------------
double MotorInferencia::paso4_defuzzificar(const map<string, double>& activaciones) {
    cout << "\n--- PASO 4: DEFUZZIFICACION (Metodo del Centroide) ---" << endl;

    double sumaXmu = 0.0; // Numerador:   Σ(x · mu)
    double sumaMu  = 0.0; // Denominador: Σ(mu)

    double minSal = salida.getMin(); // Límite inferior del universo de salida (0)
    double maxSal = salida.getMax(); // Límite superior del universo de salida (30)

    // Tamaño del intervalo entre cada punto discretizado
    double paso = (maxSal - minSal) / NUM_PUNTOS;

    // Recorremos cada punto x del universo de salida
    for (int i = 0; i <= NUM_PUNTOS; i++) {
        double x = minSal + i * paso; // Valor actual del universo

        double muMaxEnX = 0.0; // Membresía máxima agregada en este punto x

        // Para cada conjunto de salida calculamos su contribución en x
        for (ConjuntoDifuso& c : salida.getConjuntos()) {

            // Obtenemos la activación de este conjunto (del paso 2y3)
            double activacion = 0.0;
            auto it = activaciones.find(c.getNombre());
            if (it != activaciones.end()) activacion = it->second;

            // Calculamos la membresía original del conjunto en el punto x
            c.calcularMembresia(x);
            double muOriginal = c.getMembresia();

            // RECORTE (clip): recortamos la función al nivel de activación
            // Si la función sube más que la activación, la cortamos ahí
            double muRecortada = min(activacion, muOriginal);

            // MAXIMO: tomamos el valor mayor entre todos los conjuntos en x
            // (esto es la agregación de las zonas de salida)
            if (muRecortada > muMaxEnX) muMaxEnX = muRecortada;
        }

        // Acumulamos los valores para la fórmula del centroide
        sumaXmu += x * muMaxEnX; // Numerador
        sumaMu  += muMaxEnX;     // Denominador
    }

    // Si la suma del denominador es 0, ninguna regla se activó
    if (sumaMu == 0.0) {
        cout << "  ADVERTENCIA: ningun conjunto de salida fue activado." << endl;
        return (minSal + maxSal) / 2.0; // Retornamos el punto medio por defecto
    }

    // Calculamos el centroide: Σ(x·mu) / Σ(mu)
    double resultado = sumaXmu / sumaMu;

    cout << "  Numerador   Σ(x·mu) = " << fixed << setprecision(4) << sumaXmu << endl;
    cout << "  Denominador Σ(mu)   = " << fixed << setprecision(4) << sumaMu  << endl;
    cout << "  Centroide           = " << fixed << setprecision(4) << resultado << "%" << endl;

    return resultado;
}
