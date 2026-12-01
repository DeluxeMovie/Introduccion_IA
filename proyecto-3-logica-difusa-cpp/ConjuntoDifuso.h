#ifndef CONJUNTODIFUSO_H
#define CONJUNTODIFUSO_H

#include <string>
using namespace std;

// ============================================================
// CLASE ConjuntoDifuso
// ============================================================
// Representa un conjunto difuso con función de pertenencia
// TRIANGULAR o TRAPEZOIDAL.
//
// TRIANGULAR (a, b, c):
//   - a: donde la función empieza a subir (pertenencia = 0)
//   - b: el pico máximo                   (pertenencia = 1)
//   - c: donde la función termina         (pertenencia = 0)
//
// TRAPEZOIDAL (a, b, c, d):
//   - a: donde empieza a subir            (pertenencia = 0)
//   - b: inicio de la meseta plana        (pertenencia = 1)
//   - c: fin de la meseta plana           (pertenencia = 1)
//   - d: donde termina de bajar           (pertenencia = 0)
//
// Ejemplos del restaurante:
//   Servicio "Excelente" → trapezoidal(7, 9, 10, 10)
//   Comida   "Aceptable" → triangular (3, 5, 7)
//   Propina  "Media"     → triangular (10, 15, 20)
// ============================================================
class ConjuntoDifuso {
private:
    string nombre;    // Etiqueta lingüística, ej: "Excelente", "Baja"
    string tipo;      // "triangular" o "trapezoidal"
    double a, b, c, d;// Puntos que definen la función de pertenencia
    double membresia; // Grado de pertenencia calculado (valor entre 0.0 y 1.0)

public:
    // Constructor: recibe nombre, tipo y los 3 o 4 puntos de la función.
    // Para triangular, d queda en 0.0 y no se usa en los cálculos.
    ConjuntoDifuso(string nombre, string tipo,
                   double a, double b, double c, double d = 0.0);

    // Calcula el grado de pertenencia del valor real x
    // usando la fórmula triangular o trapezoidal según corresponda.
    // El resultado queda guardado en el atributo membresia.
    void calcularMembresia(double x);

    // Retorna el grado de pertenencia almacenado (calculado previamente)
    double getMembresia() const;

    // Retorna la etiqueta lingüística del conjunto
    string getNombre() const;

    // Retorna el tipo de función ("triangular" o "trapezoidal")
    string getTipo() const;

    // Retornan los puntos individuales de la función
    // (necesarios en la defuzzificación para calcular el centroide)
    double getA() const;
    double getB() const;
    double getC() const;
    double getD() const;

    // Imprime en pantalla el nombre, tipo, parámetros y membresía actual
    void imprimir() const;
};

#endif
