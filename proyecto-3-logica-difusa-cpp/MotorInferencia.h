#ifndef MOTORINFERENCIA_H
#define MOTORINFERENCIA_H

#include "VariableLinguistica.h"
#include "BaseConocimiento.h"
#include <map>
using namespace std;

// ============================================================
// CLASE MotorInferencia
// ============================================================
// Implementa el proceso completo de inferencia difusa MAMDANI
// con dos variables de entrada y una de salida.
//
// Los 4 pasos del proceso (igual que en la diapositiva):
//
//  PASO 1 - Fuzzificación:
//    Convierte los valores reales de entrada en membresías.
//    Ej: Servicio=6 → Regular=0.5, Bueno=0.5
//
//  PASO 2 - Evaluación de reglas (AND = mínimo):
//    Para cada regla: activación = min(mu_entrada1, mu_entrada2)
//    Ej: IF Regular(0.5) AND Aceptable(0.5) THEN Media → 0.5
//
//  PASO 3 - Agregación (OR = máximo):
//    Si varias reglas activan el mismo conjunto de salida,
//    se toma el máximo. Evita contar dos veces la misma conclusión.
//
//  PASO 4 - Defuzzificación (Centroide):
//    Se discretiza el universo de salida, se recortan los
//    conjuntos al nivel de su activación, y se calcula:
//    resultado = Σ(x · mu(x)) / Σ(mu(x))
// ============================================================
class MotorInferencia {
private:
    VariableLinguistica& entrada1;  // Variable lingüística entrada 1 (Servicio)
    VariableLinguistica& entrada2;  // Variable lingüística entrada 2 (Comida)
    VariableLinguistica& salida;    // Variable lingüística de salida (Propina)
    BaseConocimiento&    base;      // Base de reglas difusas

    // Número de puntos para discretizar la variable de salida.
    // 1000 puntos da buena precisión sin ser lento.
    static const int NUM_PUNTOS = 1000;

public:
    // Constructor: recibe referencias a las 3 variables y la base de reglas
    MotorInferencia(VariableLinguistica& e1, VariableLinguistica& e2,
                    VariableLinguistica& sal, BaseConocimiento& bc);

    // Ejecuta el proceso Mamdani completo y retorna el valor defuzzificado.
    // v1 = valor real de entrada 1 (ej: calificación del servicio)
    // v2 = valor real de entrada 2 (ej: calificación de la comida)
    double inferir(double v1, double v2);

private:
    // PASO 1: Aplica fuzzificación a ambas entradas
    void paso1_fuzzificar(double v1, double v2);

    // PASOS 2 y 3: Evalúa todas las reglas y agrega activaciones.
    // Retorna un mapa: nombre_conjunto_salida → activación_máxima
    map<string, double> paso2y3_evaluarYAgregar();

    // PASO 4: Calcula el centroide de la zona de salida resultante.
    // Recibe el mapa de activaciones del paso anterior.
    double paso4_defuzzificar(const map<string, double>& activaciones);
};

#endif
