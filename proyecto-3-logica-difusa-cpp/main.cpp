#include <iostream>
#include <iomanip>
#include "SistemaFuzzy.h"
#include "BaseConocimiento.h"
#include "MotorInferencia.h"
using namespace std;

// ============================================================
// Función auxiliar que imprime una línea separadora con título
// para que la salida sea fácil de seguir fase a fase.
// ============================================================
void titulo(string texto) {
    cout << "\n";
    cout << "****************************************************" << endl;
    cout << "  " << texto << endl;
    cout << "****************************************************" << endl;
}

int main() {

  


    // =========================================================
    // FASE 1: VARIABLES LINGUISTICAS
    // =========================================================
    // Se lee el archivo variables.txt que contiene la definición
    // de las variables lingüísticas y sus conjuntos difusos.
    // El sistema crea objetos VariableLinguistica con sus
    // respectivos ConjuntoDifuso (triangulares y trapezoidales).
    // Al final se imprime toda la información cargada.
    // =========================================================
    titulo("FASE 1 - VARIABLES LINGUISTICAS (Sistema con 5+5+3 conjuntos)");

    // Creamos el sistema y cargamos las variables desde el archivo
    SistemaFuzzy sistema1;
    sistema1.cargarVariables("variables.txt");

    // Mostramos todas las variables y conjuntos cargados
    cout << "\n  Variables lingüísticas cargadas en el sistema:" << endl;
    cout << "  ------------------------------------------------" << endl;
    sistema1.imprimirVariables();


    // =========================================================
    // FASE 2: BASE DE CONOCIMIENTO DE REGLAS DIFUSAS
    // =========================================================
    // Se lee el archivo reglas.txt donde cada línea define
    // una regla difusa en términos lingüísticos:
    //   NombreVar1 Etiqueta1 NombreVar2 Etiqueta2 VarSalida EtiquetaSalida
    // La base de conocimiento almacena objetos de clase Regla.
    // Al final se imprime la lista completa de reglas cargadas.
    // =========================================================
    titulo("FASE 2 - BASE DE CONOCIMIENTO (Sistema con 5+5+3 conjuntos)");

    BaseConocimiento base1;
    base1.cargarDesdeArchivo("reglas.txt");

    // Mostramos todas las reglas cargadas en formato IF-AND-THEN
    cout << "\n  Reglas difusas cargadas (formato IF ... AND ... THEN ...):" << endl;
    cout << "  ----------------------------------------------------------" << endl;
    base1.imprimir();


    // =========================================================
    // FASE 3: MOTOR DE INFERENCIA FUZZY - PROCESO MAMDANI
    // =========================================================
    // El motor ejecuta los 4 pasos del proceso Mamdani:
    //   Paso 1: Fuzzificación de las entradas
    //   Paso 2: Evaluación de reglas (AND = mínimo)
    //   Paso 3: Agregación de salidas (OR = máximo)
    //   Paso 4: Defuzzificación por centroide
    // Se genera una traza detallada de cada paso.
    // =========================================================
    titulo("FASE 3 - MOTOR DE INFERENCIA FUZZY (Proceso Mamdani)");

    // Obtenemos referencias a las variables por nombre
    VariableLinguistica& s1 = sistema1.getVariable("Servicio");
    VariableLinguistica& c1 = sistema1.getVariable("Comida");
    VariableLinguistica& p1 = sistema1.getVariable("Propina");

    // Construimos el motor de inferencia
    MotorInferencia motor1(s1, c1, p1, base1);

    cout << "\n  Caso de prueba: Servicio=3.0 (malo), Comida=4.0 (aceptable)" << endl;
    double r1 = motor1.inferir(3.0, 4.0);

    cout << "\n  Caso de prueba: Servicio=6.5 (bueno), Comida=7.5 (rica)" << endl;
    double r2 = motor1.inferir(6.5, 7.5);


    // =========================================================
    // FASE 4: VALIDACION - PRUEBAS CON DIFERENTES ENTRADAS
    // =========================================================
    // Se valida el motor con múltiples casos de entrada.
    // ADEMÁS se prueba con un SEGUNDO SISTEMA que tiene
    // DIFERENTE CANTIDAD DE CONJUNTOS DIFUSOS (3+3+3 en lugar
    // de 5+5+3), demostrando que el sistema es genérico.
    // =========================================================
    titulo("FASE 4 - VALIDACION DEL MOTOR DE INFERENCIA");

    // ---------------------------------------------------------
    // PARTE A: Múltiples pruebas con el sistema 5+5+3
    // ---------------------------------------------------------
    cout << "\n  [PARTE A] Pruebas con sistema original (5+5+3 conjuntos)" << endl;
    cout << "  ---------------------------------------------------------" << endl;

    cout << "\n  Prueba A1: Servicio=1.0 (pesimo), Comida=1.0 (horrible)" << endl;
    double rA1 = motor1.inferir(1.0, 1.0);

    cout << "\n  Prueba A2: Servicio=5.0 (regular), Comida=5.0 (aceptable)" << endl;
    double rA2 = motor1.inferir(5.0, 5.0);

    cout << "\n  Prueba A3: Servicio=8.0 (bueno), Comida=9.0 (deliciosa)" << endl;
    double rA3 = motor1.inferir(8.0, 9.0);

    cout << "\n  Prueba A4: Servicio=10.0 (excelente), Comida=10.0 (deliciosa)" << endl;
    double rA4 = motor1.inferir(10.0, 10.0);

    // ---------------------------------------------------------
    // PARTE B: Sistema reducido (3+3+3 conjuntos)
    // Demuestra que el motor es genérico: funciona con cualquier
    // número de conjuntos difusos, no está hardcodeado.
    // ---------------------------------------------------------
    cout << "\n\n  [PARTE B] Pruebas con sistema reducido (3+3+3 conjuntos)" << endl;
    cout << "  ---------------------------------------------------------" << endl;
    cout << "  (Se carga un nuevo archivo con menos conjuntos difusos)" << endl;

    // Cargamos el segundo sistema con solo 3 conjuntos por variable
    SistemaFuzzy sistema2;
    sistema2.cargarVariables("variables2.txt");

    cout << "\n  Variables del sistema reducido:" << endl;
    cout << "  --------------------------------" << endl;
    sistema2.imprimirVariables();

    // Cargamos las 9 reglas del sistema reducido (matriz 3x3)
    BaseConocimiento base2;
    base2.cargarDesdeArchivo("reglas2.txt");

    cout << "  Reglas del sistema reducido:" << endl;
    cout << "  ----------------------------" << endl;
    base2.imprimir();

    // Construimos el motor para el sistema reducido
    VariableLinguistica& s2 = sistema2.getVariable("Servicio");
    VariableLinguistica& c2 = sistema2.getVariable("Comida");
    VariableLinguistica& p2 = sistema2.getVariable("Propina");
    MotorInferencia motor2(s2, c2, p2, base2);

    cout << "\n  Prueba B1: Servicio=2.0 (malo), Comida=2.0 (mala)" << endl;
    double rB1 = motor2.inferir(2.0, 2.0);

    cout << "\n  Prueba B2: Servicio=5.0 (regular), Comida=5.0 (aceptable)" << endl;
    double rB2 = motor2.inferir(5.0, 5.0);

    cout << "\n  Prueba B3: Servicio=8.0 (bueno), Comida=9.0 (rica)" << endl;
    double rB3 = motor2.inferir(8.0, 9.0);


    // =========================================================
    // RESUMEN FINAL DE TODOS LOS CASOS
    // =========================================================
    titulo("RESUMEN FINAL DE TODAS LAS PRUEBAS");

    cout << fixed << setprecision(2);
    cout << "\n  Sistema original (5 conjuntos Servicio, 5 Comida, 3 Propina):" << endl;
    cout << "  --------------------------------------------------------------" << endl;
    cout << "  Prueba A1 | Servicio=1.0  Comida=1.0  => Propina = " << rA1 << "%" << endl;
    cout << "  Prueba A2 | Servicio=5.0  Comida=5.0  => Propina = " << rA2 << "%" << endl;
    cout << "  Prueba A3 | Servicio=8.0  Comida=9.0  => Propina = " << rA3 << "%" << endl;
    cout << "  Prueba A4 | Servicio=10.0 Comida=10.0 => Propina = " << rA4 << "%" << endl;

    cout << "\n  Sistema reducido (3 conjuntos Servicio, 3 Comida, 3 Propina):" << endl;
    cout << "  --------------------------------------------------------------" << endl;
    cout << "  Prueba B1 | Servicio=2.0  Comida=2.0  => Propina = " << rB1 << "%" << endl;
    cout << "  Prueba B2 | Servicio=5.0  Comida=5.0  => Propina = " << rB2 << "%" << endl;
    cout << "  Prueba B3 | Servicio=8.0  Comida=9.0  => Propina = " << rB3 << "%" << endl;

    cout << "\n====================================================" << endl;
    cout << "  FIN DEL PROGRAMA" << endl;
    cout << "====================================================" << endl;

    return 0;
}