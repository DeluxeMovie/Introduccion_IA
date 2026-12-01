# 🍽️ Project 3 — Tipping with fuzzy logic

[🇨🇴 Español](README.md) · **🇬🇧 English**

![C++](https://img.shields.io/badge/C++-00599C?style=flat-square&logo=cplusplus&logoColor=white)
![AI](https://img.shields.io/badge/AI-Fuzzy_logic-8A2BE2?style=flat-square)

A **Mamdani-style fuzzy inference** system that recommends the tip percentage from the **service quality** and the **food quality**. Variables and rules are read from text files, so the system can be reconfigured without recompiling.

## 🔄 Inference process

```mermaid
flowchart LR
    A["Inputs<br/>Service, Food<br/>0–10"] --> B["1 · Fuzzification<br/>degree μ per set"]
    B --> C["2 · Rules<br/>activation = min(μ₁, μ₂)"]
    C --> D["3 · Aggregation<br/>OR = maximum"]
    D --> E["4 · Defuzzification<br/>centroid"]
    E --> F["Tip<br/>0–30 %"]
```

The output prints every step (membership degrees, rule by rule, activations and centroid), so the reasoning can be audited.

## 🧮 Two included systems

| | System 1 (`variables.txt` / `reglas.txt`) | System 2 (`variables2.txt` / `reglas2.txt`) |
|---|---|---|
| Service | 5 sets: Pésimo … Excelente | 3 sets: Malo, Regular, Bueno |
| Food | 5 sets: Horrible … Deliciosa | 3 sets: Mala, Aceptable, Rica |
| Tip | Baja, Media, Alta (low, medium, high) | Baja, Media, Alta |
| Rules | 25 | 9 |

Sets can be **triangular** or **trapezoidal**:

```
VARIABLE Servicio 0 10
CONJUNTO Malo    triangular  1 3 5
CONJUNTO Pesimo  trapezoidal 0 0 1 3
```

Rules are written on one line: `Servicio Malo  Comida Mala  Propina Baja`.

## 📊 Example results

| Service | Food | Recommended tip |
|---|---|---|
| 3.0 (bad) | 4.0 (acceptable) | **10.00 %** |
| 6.5 (good) | 7.5 (tasty) | **21.82 %** |

Phase 4 validates the engine with more inputs and returns values such as 5 %, 15 % and 25 % for the extreme and middle cases.

## ▶️ Running it

Requires `g++` with C++17 support. Run it from this folder, since it reads the `.txt` files using relative paths.

```bash
g++ -std=c++17 *.cpp -o fuzzy
./fuzzy          # on Windows: fuzzy.exe
```

## 🏗️ Architecture

| Class | Role |
|---|---|
| `ConjuntoDifuso` | Triangular or trapezoidal membership function |
| `VariableLinguistica` | Variable with its fuzzy sets |
| `SistemaFuzzy` | Loads and manages variables from file |
| `Regla`, `BaseConocimiento` | IF–AND–THEN rules and their file loading |
| `MotorInferencia` | Mamdani: fuzzification, evaluation, aggregation and centroid |
| `main.cpp` | Four phases: variables, rules, inference and validation |
