#include "SistemaFuzzy.h"
#include <fstream>
#include <sstream>
#include <iostream>
using namespace std;

// -------------------------------------------------------
// cargarVariables(nombreArchivo)
// -------------------------------------------------------
// Lee el archivo de variables lingüísticas línea por línea.
//
// Cada línea puede ser:
//   VARIABLE nombre min max
//     → crea un nuevo objeto VariableLinguistica
//   CONJUNTO nombre tipo a b c [d]
//     → crea un ConjuntoDifuso y lo agrega a la variable actual
//   # comentario  → se ignora
//   (vacía)       → se ignora
//
// La variable "actual" es la última VARIABLE leída.
// Los CONJUNTO que siguen pertenecen a esa variable.
// -------------------------------------------------------
void SistemaFuzzy::cargarVariables(const string& nombreArchivo) {
    ifstream archivo(nombreArchivo);

    if (!archivo.is_open()) {
        cerr << "  ERROR: No se pudo abrir el archivo de variables: "
             << nombreArchivo << endl;
        return;
    }

    string linea;
    // índice de la variable "actual" que está siendo construida
    int indiceActual = -1;

    while (getline(archivo, linea)) {
        // Ignoramos líneas vacías y comentarios
        if (linea.empty() || linea[0] == '#') continue;

        // Separamos la línea en tokens por espacio
        istringstream ss(linea);
        string palabra;
        ss >> palabra; // Primer token: "VARIABLE" o "CONJUNTO"

        if (palabra == "VARIABLE") {
            // Leemos: nombre min max
            string nombre;
            double minV, maxV;
            ss >> nombre >> minV >> maxV;

            // Creamos la variable y la agregamos al vector
            variables.push_back(VariableLinguistica(nombre, minV, maxV));

            // Actualizamos el índice de la variable en construcción
            indiceActual = (int)variables.size() - 1;
        }
        else if (palabra == "CONJUNTO") {
            // Solo tiene sentido si ya se leyó al menos una VARIABLE
            if (indiceActual < 0) {
                cerr << "  ERROR: CONJUNTO sin VARIABLE previa." << endl;
                continue;
            }

            // Leemos: nombre tipo a b c [d]
            string nombre, tipo;
            double a, b, c, d = 0.0;
            ss >> nombre >> tipo >> a >> b >> c;

            // El cuarto punto 'd' solo existe en trapezoidal
            if (tipo == "trapezoidal") {
                ss >> d;
            }

            // Construimos el conjunto difuso
            ConjuntoDifuso conj(nombre, tipo, a, b, c, d);

            // Lo agregamos a la variable actualmente en construcción
            variables[indiceActual].agregarConjunto(conj);
        }
        // Cualquier otra palabra se ignora silenciosamente
    }

    archivo.close();
}

// -------------------------------------------------------
// getVariable(nombre)
// -------------------------------------------------------
// Busca en el vector de variables la que tenga ese nombre
// y retorna una referencia a ella.
// Si no la encuentra, muestra un error (no debe ocurrir
// si el archivo y el main.cpp están bien configurados).
// -------------------------------------------------------
VariableLinguistica& SistemaFuzzy::getVariable(const string& nombre) {
    for (VariableLinguistica& v : variables) {
        if (v.getNombre() == nombre) return v;
    }
    // Si llegamos aquí es un error de programación o de archivo
    cerr << "  ERROR: Variable '" << nombre << "' no encontrada." << endl;
    // Retornamos la primera para evitar crash (no debería pasar)
    return variables[0];
}

// -------------------------------------------------------
// imprimirVariables()
// Muestra en pantalla todas las variables y sus conjuntos.
// -------------------------------------------------------
void SistemaFuzzy::imprimirVariables() const {
    for (const VariableLinguistica& v : variables) {
        v.imprimir();
        cout << endl;
    }
}
