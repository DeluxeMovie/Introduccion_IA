#ifndef BASECONOCIMIENTO_H
#define BASECONOCIMIENTO_H

#include "Regla.h"
#include <vector>
#include <string>
using namespace std;

// ============================================================
// CLASE BaseConocimiento
// ============================================================
// Almacena y gestiona todas las reglas difusas del sistema.
//
// El archivo de reglas tiene este formato por línea:
//   NombreVar1 Etiqueta1 NombreVar2 Etiqueta2 NombreVarSal EtiquetaSal
//
// Ejemplo:
//   Servicio Excelente Comida Deliciosa Propina Alta
//
// Las líneas que empiezan con '#' son comentarios y se ignoran.
// Las líneas vacías también se ignoran.
// ============================================================
class BaseConocimiento {
private:
    vector<Regla> reglas; // Vector con todas las reglas cargadas

public:
    // Lee el archivo de reglas y construye el vector interno.
    // Cada línea válida del archivo genera un objeto Regla.
    void cargarDesdeArchivo(const string& nombreArchivo);

    // Retorna el vector de reglas (por referencia constante)
    const vector<Regla>& getReglas() const;

    // Imprime todas las reglas en formato IF-AND-THEN
    void imprimir() const;
};

#endif
