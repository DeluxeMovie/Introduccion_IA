#ifndef VARIABLELINGUISTICA_H
#define VARIABLELINGUISTICA_H

#include "ConjuntoDifuso.h"
#include <vector>
#include <string>
using namespace std;

// ============================================================
// CLASE VariableLinguistica
// ============================================================
// Representa una variable lingüística fuzzy completa.
// Ejemplos del restaurante:
//   - "Servicio"  con rango [0, 10]  y 5 conjuntos difusos
//   - "Comida"    con rango [0, 10]  y 5 conjuntos difusos
//   - "Propina"   con rango [0, 30]  y 3 conjuntos difusos
//
// Cada variable agrupa sus conjuntos difusos y sabe
// fuzzificar un valor real (calcular membresías).
// ============================================================
class VariableLinguistica {
private:
    string nombre;                    // Nombre de la variable, ej: "Servicio"
    double minVal;                    // Límite inferior del universo, ej: 0
    double maxVal;                    // Límite superior del universo, ej: 10
    vector<ConjuntoDifuso> conjuntos; // Lista de conjuntos difusos de la variable

public:
    // Constructor: inicializa nombre y rango del universo de discurso
    VariableLinguistica(string nombre, double minVal, double maxVal);

    // Agrega un ConjuntoDifuso al vector interno.
    // Se llama una vez por cada etiqueta al cargar el archivo.
    void agregarConjunto(const ConjuntoDifuso& conjunto);

    // FUZZIFICACIÓN:
    // Dado un valor real x, calcula la membresía de TODOS
    // los conjuntos difusos de esta variable para ese x.
    // El resultado queda almacenado dentro de cada ConjuntoDifuso.
    void fuzzificar(double x);

    // Retorna referencia al vector de conjuntos (para leer membresías
    // en la inferencia o modificarlas en la defuzzificación)
    vector<ConjuntoDifuso>& getConjuntos();

    // Versión constante del getter anterior (solo lectura)
    const vector<ConjuntoDifuso>& getConjuntos() const;

    // Retorna el nombre de la variable
    string getNombre() const;

    // Retornan los límites del universo de discurso
    double getMin() const;
    double getMax() const;

    // Imprime nombre, rango y todos los conjuntos de la variable
    void imprimir() const;
};

#endif
