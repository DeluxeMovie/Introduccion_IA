#ifndef SISTEMAFUZZY_H
#define SISTEMAFUZZY_H

#include "VariableLinguistica.h"
#include "BaseConocimiento.h"
#include <vector>
#include <string>
using namespace std;

// ============================================================
// CLASE SistemaFuzzy
// ============================================================
// Se encarga de leer el archivo de variables lingüísticas
// y construir los objetos VariableLinguistica y ConjuntoDifuso.
// También mantiene todas las variables del sistema en un vector.
//
// Formato del archivo de variables:
//
//   VARIABLE nombre min max
//   CONJUNTO nombre tipo a b c [d]
//   CONJUNTO ...
//   VARIABLE nombre min max
//   CONJUNTO ...
//
// Líneas con '#' son comentarios. Líneas vacías se ignoran.
// ============================================================
class SistemaFuzzy {
private:
    // Vector con todas las variables lingüísticas del sistema
    vector<VariableLinguistica> variables;

public:
    // Lee el archivo de variables y construye todos los objetos.
    void cargarVariables(const string& nombreArchivo);

    // Retorna una referencia a una variable por su nombre.
    // Lanza un error en consola si no la encuentra.
    VariableLinguistica& getVariable(const string& nombre);

    // Imprime todas las variables y sus conjuntos difusos
    void imprimirVariables() const;
};

#endif
