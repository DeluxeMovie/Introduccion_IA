#ifndef REGLA_H
#define REGLA_H

#include <string>
using namespace std;

// ============================================================
// CLASE Regla
// ============================================================
// Representa una regla difusa con dos antecedentes y un consecuente.
// Formato:
//   IF (variable1 es conjunto1) AND (variable2 es conjunto2)
//   THEN (variableSalida es conjuntoSalida)
//
// Ejemplo del restaurante:
//   IF Servicio es Excelente AND Comida es Deliciosa
//   THEN Propina es Alta
//
// La clase guarda solo los nombres (strings).
// La evaluación numérica la realiza el MotorInferencia,
// que accede a las membresías ya calculadas en cada ConjuntoDifuso.
// ============================================================
class Regla {
private:
    string nombreVar1;       // Nombre de la variable de entrada 1: "Servicio"
    string conjunto1;        // Etiqueta de entrada 1: "Excelente"
    string nombreVar2;       // Nombre de la variable de entrada 2: "Comida"
    string conjunto2;        // Etiqueta de entrada 2: "Deliciosa"
    string nombreVarSalida;  // Nombre de la variable de salida: "Propina"
    string conjuntoSalida;   // Etiqueta de salida: "Alta"

public:
    // Constructor: recibe los seis campos de la regla
    Regla(string nv1, string c1, string nv2, string c2,
          string nvSal, string cSal);

    // Getters — retornan cada campo de la regla
    string getNombreVar1()       const;
    string getConjunto1()        const;
    string getNombreVar2()       const;
    string getConjunto2()        const;
    string getNombreVarSalida()  const;
    string getConjuntoSalida()   const;

    // Imprime la regla en formato IF ... AND ... THEN ...
    void imprimir() const;
};

#endif
