#include "ConjuntoDifuso.h"
#include <iostream>
#include <iomanip>
using namespace std;

// -------------------------------------------------------
// Constructor
// Inicializa todos los atributos.
// La membresia arranca en 0.0 hasta que se llame
// calcularMembresia() con un valor real.
// -------------------------------------------------------
ConjuntoDifuso::ConjuntoDifuso(string nombre, string tipo,
                               double a, double b, double c, double d)
    : nombre(nombre), tipo(tipo), a(a), b(b), c(c), d(d), membresia(0.0) {}


// -------------------------------------------------------
// calcularMembresia(x)
// -------------------------------------------------------
// Aplica la fórmula de la función de pertenencia al valor x.
//
// ── TRIANGULAR (a, b, c) ──────────────────────────────
//
//       1      /\
//             /  \
//            /    \
//       0 __/      \__
//          a    b    c
//
//   Si x <= a  → mu = 0        (fuera por la izquierda)
//   Si a < x < b → mu = (x-a)/(b-a)   (rampa subiendo)
//   Si x == b  → mu = 1        (pico máximo)
//   Si b < x < c → mu = (c-x)/(c-b)   (rampa bajando)
//   Si x >= c  → mu = 0        (fuera por la derecha)
//
// ── TRAPEZOIDAL (a, b, c, d) ─────────────────────────
//
//       1      ______
//             /      \
//            /        \
//       0 __/          \__
//          a   b      c   d
//
//   Si x <= a  → mu = 0
//   Si a < x < b → mu = (x-a)/(b-a)   (rampa subiendo)
//   Si b <= x <= c → mu = 1            (meseta plana)
//   Si c < x < d → mu = (d-x)/(d-c)   (rampa bajando)
//   Si x >= d  → mu = 0
// -------------------------------------------------------
void ConjuntoDifuso::calcularMembresia(double x) {

    if (tipo == "triangular") {
        // Fuera del rango por la izquierda o por la derecha
        if (x < a || x > c) {
            membresia = 0.0;
        }
        // Rampa ascendente: entre el inicio y el pico
        else if (x < b) {
            membresia = (x - a) / (b - a);
        }
        // Exactamente en el pico
        else if (x == b) {
            membresia = 1.0;
        }
        // Rampa descendente: entre el pico y el fin
        else {
            membresia = (c - x) / (c - b);
        }
    }

    else if (tipo == "trapezoidal") {
        // Fuera del rango por la izquierda o por la derecha.
        // Nota: si b == a (meseta desde el inicio) o c == d (meseta hasta el fin),
        // usamos > en lugar de >= para incluir los extremos del universo.
        if (x < a || x > d) {
            membresia = 0.0;
        }
        // Rampa ascendente: entre el inicio y la meseta
        else if (x < b) {
            membresia = (x - a) / (b - a);
        }
        // Meseta plana: pertenencia total
        else if (x <= c) {
            membresia = 1.0;
        }
        // Rampa descendente: entre la meseta y el fin
        else {
            membresia = (d - x) / (d - c);
        }
    }
}

// Retorna el grado de pertenencia guardado
double ConjuntoDifuso::getMembresia() const { return membresia; }

// Retorna la etiqueta del conjunto
string ConjuntoDifuso::getNombre() const { return nombre; }

// Retorna el tipo de función
string ConjuntoDifuso::getTipo() const { return tipo; }

// Retornan los puntos de definición
double ConjuntoDifuso::getA() const { return a; }
double ConjuntoDifuso::getB() const { return b; }
double ConjuntoDifuso::getC() const { return c; }
double ConjuntoDifuso::getD() const { return d; }

// -------------------------------------------------------
// imprimir()
// Muestra en pantalla: nombre, tipo, parámetros.
// Si la membresía ya fue calculada (> 0), también la muestra.
// -------------------------------------------------------
void ConjuntoDifuso::imprimir() const {
    cout << "    Conjunto: " << setw(12) << left << nombre
         << " | " << setw(12) << tipo
         << " | params: (" << a << ", " << b << ", " << c;
    if (tipo == "trapezoidal") cout << ", " << d; // el 4to punto solo en trapecio
    cout << ")";
    if (membresia > 0.0)
        cout << "  =>  mu = " << fixed << setprecision(4) << membresia;
    cout << endl;
}
