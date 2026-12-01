# 🍽️ Proyecto 3 — Propina con lógica difusa

**🇨🇴 Español** · [🇬🇧 English](README.en.md)

![C++](https://img.shields.io/badge/C++-00599C?style=flat-square&logo=cplusplus&logoColor=white)
![IA](https://img.shields.io/badge/IA-L%C3%B3gica_difusa-8A2BE2?style=flat-square)

Un sistema de **inferencia difusa tipo Mamdani** que recomienda el porcentaje de propina según la **calidad del servicio** y de la **comida**. Las variables y las reglas se leen desde archivos de texto, así que el sistema se reconfigura sin recompilar.

## 🔄 Proceso de inferencia

```mermaid
flowchart LR
    A["Entradas<br/>Servicio, Comida<br/>0–10"] --> B["1 · Fuzzificación<br/>grado μ por conjunto"]
    B --> C["2 · Reglas<br/>activación = min(μ₁, μ₂)"]
    C --> D["3 · Agregación<br/>OR = máximo"]
    D --> E["4 · Defuzzificación<br/>centroide"]
    E --> F["Propina<br/>0–30 %"]
```

La salida imprime cada paso (grados de pertenencia, regla por regla, activaciones y centroide), así que se puede auditar el razonamiento.

## 🧮 Dos sistemas incluidos

| | Sistema 1 (`variables.txt` / `reglas.txt`) | Sistema 2 (`variables2.txt` / `reglas2.txt`) |
|---|---|---|
| Servicio | 5 conjuntos: Pésimo … Excelente | 3 conjuntos: Malo, Regular, Bueno |
| Comida | 5 conjuntos: Horrible … Deliciosa | 3 conjuntos: Mala, Aceptable, Rica |
| Propina | Baja, Media, Alta | Baja, Media, Alta |
| Reglas | 25 | 9 |

Los conjuntos pueden ser **triangulares** o **trapezoidales**:

```
VARIABLE Servicio 0 10
CONJUNTO Malo    triangular  1 3 5
CONJUNTO Pesimo  trapezoidal 0 0 1 3
```

Las reglas se escriben en una línea: `Servicio Malo  Comida Mala  Propina Baja`.

## 📊 Resultados de ejemplo

| Servicio | Comida | Propina recomendada |
|---|---|---|
| 3.0 (malo) | 4.0 (aceptable) | **10.00 %** |
| 6.5 (bueno) | 7.5 (rica) | **21.82 %** |

La Fase 4 valida el motor con otras entradas y devuelve valores como 5 %, 15 % y 25 % en los casos extremos y medios.

## ▶️ Ejecución

Requiere `g++` con soporte de C++17. Ejecútalo desde esta carpeta, porque lee los `.txt` con rutas relativas.

```bash
g++ -std=c++17 *.cpp -o fuzzy
./fuzzy          # en Windows: fuzzy.exe
```

## 🏗️ Arquitectura

| Clase | Rol |
|---|---|
| `ConjuntoDifuso` | Función de pertenencia triangular o trapezoidal |
| `VariableLinguistica` | Variable con sus conjuntos difusos |
| `SistemaFuzzy` | Carga y administra las variables desde archivo |
| `Regla`, `BaseConocimiento` | Reglas IF–AND–THEN y su carga desde archivo |
| `MotorInferencia` | Mamdani: fuzzificación, evaluación, agregación y centroide |
| `main.cpp` | Cuatro fases: variables, reglas, inferencia y validación |
