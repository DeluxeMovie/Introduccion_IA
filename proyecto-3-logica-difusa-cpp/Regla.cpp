#include "Regla.h"
#include <iostream>
using namespace std;

// -------------------------------------------------------
// Constructor
// Inicializa los seis campos de la regla difusa
// con los valores recibidos por parámetro.
// -------------------------------------------------------
Regla::Regla(string nv1, string c1, string nv2, string c2,
             string nvSal, string cSal)
    : nombreVar1(nv1), conjunto1(c1),
      nombreVar2(nv2), conjunto2(c2),
      nombreVarSalida(nvSal), conjuntoSalida(cSal) {}

// Retorna el nombre de la variable de entrada 1
string Regla::getNombreVar1()      const { return nombreVar1; }

// Retorna la etiqueta del conjunto de entrada 1
string Regla::getConjunto1()       const { return conjunto1; }

// Retorna el nombre de la variable de entrada 2
string Regla::getNombreVar2()      const { return nombreVar2; }

// Retorna la etiqueta del conjunto de entrada 2
string Regla::getConjunto2()       const { return conjunto2; }

// Retorna el nombre de la variable de salida
string Regla::getNombreVarSalida() const { return nombreVarSalida; }

// Retorna la etiqueta del conjunto de salida
string Regla::getConjuntoSalida()  const { return conjuntoSalida; }

// -------------------------------------------------------
// imprimir()
// Muestra la regla en el formato estándar IF-AND-THEN
// -------------------------------------------------------
void Regla::imprimir() const {
    cout << "  IF " << nombreVar1 << " es " << conjunto1
         << " AND " << nombreVar2 << " es " << conjunto2
         << " THEN " << nombreVarSalida << " es " << conjuntoSalida
         << endl;
}
