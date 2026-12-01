#include "BaseConocimiento.h"
#include <fstream>
#include <sstream>
#include <iostream>
using namespace std;

// -------------------------------------------------------
// cargarDesdeArchivo(nombreArchivo)
// -------------------------------------------------------
// Abre el archivo de texto y lee línea por línea.
// Por cada línea válida extrae 6 tokens y construye
// un objeto Regla que se añade al vector interno.
//
// Ejemplo de línea en el archivo:
//   Servicio Regular Comida Aceptable Propina Media
//
// Proceso:
//  1. Abrir el archivo
//  2. Leer línea a línea con getline
//  3. Saltar comentarios (#) y líneas vacías
//  4. Usar istringstream para separar los 6 tokens
//  5. Construir un objeto Regla y agregarlo al vector
// -------------------------------------------------------
void BaseConocimiento::cargarDesdeArchivo(const string& nombreArchivo) {
    ifstream archivo(nombreArchivo); // Abrimos el archivo de texto

    if (!archivo.is_open()) {
        // Si no se puede abrir el archivo, reportamos el error
        cerr << "  ERROR: No se pudo abrir el archivo de reglas: "
             << nombreArchivo << endl;
        return;
    }

    string linea;
    // Leemos el archivo línea por línea hasta el final (EOF)
    while (getline(archivo, linea)) {

        // Ignoramos líneas vacías
        if (linea.empty()) continue;

        // Ignoramos comentarios (líneas que empiezan con '#')
        if (linea[0] == '#') continue;

        // Usamos istringstream para parsear los tokens separados por espacio
        istringstream ss(linea);
        string nv1, c1, nv2, c2, nvSal, cSal;

        // Extraemos los 6 campos de la regla
        // Si la línea no tiene exactamente 6 tokens, la ignoramos
        if (ss >> nv1 >> c1 >> nv2 >> c2 >> nvSal >> cSal) {
            // Creamos el objeto Regla con los 6 tokens leídos
            reglas.push_back(Regla(nv1, c1, nv2, c2, nvSal, cSal));
        }
    }

    archivo.close(); // Cerramos el archivo al terminar
}

// Retorna el vector de reglas (solo lectura)
const vector<Regla>& BaseConocimiento::getReglas() const {
    return reglas;
}

// -------------------------------------------------------
// imprimir()
// Muestra todas las reglas con su número ordinal.
// -------------------------------------------------------
void BaseConocimiento::imprimir() const {
    cout << "  Total de reglas cargadas: " << reglas.size() << endl;
    for (int i = 0; i < (int)reglas.size(); i++) {
        // Imprimimos el número de regla y luego el IF-AND-THEN
        cout << "  [" << (i + 1) << "] ";
        reglas[i].imprimir();
    }
}
