#include "VariableLinguistica.h"
#include <iostream>
#include <iomanip>
using namespace std;

// -------------------------------------------------------
// Constructor
// Guarda el nombre y los límites del universo de discurso.
// El vector de conjuntos empieza vacío.
// -------------------------------------------------------
VariableLinguistica::VariableLinguistica(string nombre, double minVal, double maxVal)
    : nombre(nombre), minVal(minVal), maxVal(maxVal) {}

// -------------------------------------------------------
// agregarConjunto(conjunto)
// Añade un ConjuntoDifuso al final del vector.
// Se llama durante la carga del archivo de variables,
// una vez por cada línea CONJUNTO que pertenece a esta variable.
// -------------------------------------------------------
void VariableLinguistica::agregarConjunto(const ConjuntoDifuso& conjunto) {
    conjuntos.push_back(conjunto);
}

// -------------------------------------------------------
// fuzzificar(x)
// Recorre TODOS los conjuntos difusos de la variable
// y le pide a cada uno que calcule su membresía para x.
// Después de esta llamada, cada ConjuntoDifuso tiene
// guardado su grado de pertenencia para el valor x.
//
// Ejemplo: Servicio = 6.0
//   Pesimo    → mu = 0.0
//   Malo      → mu = 0.0
//   Regular   → mu = 0.5
//   Bueno     → mu = 0.5
//   Excelente → mu = 0.0
// -------------------------------------------------------
void VariableLinguistica::fuzzificar(double x) {
    for (ConjuntoDifuso& c : conjuntos) {
        // Cada conjunto usa su propia función (triangular/trapezoidal)
        c.calcularMembresia(x);
    }
}

// Retorna referencia mutable al vector (usada en defuzzificación)
vector<ConjuntoDifuso>& VariableLinguistica::getConjuntos() {
    return conjuntos;
}

// Retorna referencia constante (usada en evaluación de reglas)
const vector<ConjuntoDifuso>& VariableLinguistica::getConjuntos() const {
    return conjuntos;
}

// Retorna el nombre de la variable
string VariableLinguistica::getNombre() const { return nombre; }

// Retorna el límite inferior del universo
double VariableLinguistica::getMin() const { return minVal; }

// Retorna el límite superior del universo
double VariableLinguistica::getMax() const { return maxVal; }

// -------------------------------------------------------
// imprimir()
// Muestra en consola el nombre, rango y cada conjunto difuso.
// Si los conjuntos ya fueron fuzzificados, también
// aparecerá la membresía calculada en cada uno.
// -------------------------------------------------------
void VariableLinguistica::imprimir() const {
    cout << "  Variable: " << nombre
         << "  [" << minVal << ", " << maxVal << "]" << endl;
    for (const ConjuntoDifuso& c : conjuntos) {
        c.imprimir();
    }
}
