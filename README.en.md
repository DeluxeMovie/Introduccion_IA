<div align="center">

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:42275a,100:734b6d&height=180&section=header&text=Introduction%20to%20AI&fontSize=48&fontColor=ffffff&animation=fadeIn&fontAlignY=38&desc=Search%20%C2%B7%20Logic%20%C2%B7%20Fuzzy%20reasoning%20%C2%B7%20Games&descSize=16&descAlignY=62" alt="Introduction to AI" width="100%"/>

**Four Artificial Intelligence projects implemented from scratch, with no AI libraries.**<br/>
Pontificia Universidad Javeriana · Systems Engineering · Group 3

[🇨🇴 Español](README.md) · **🇬🇧 English**

![Prolog](https://img.shields.io/badge/Prolog-74283C?style=for-the-badge&logo=swi-prolog&logoColor=white)
![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![C++](https://img.shields.io/badge/C++-00599C?style=for-the-badge&logo=cplusplus&logoColor=white)

</div>

---

## 🗺️ The projects

| # | Project | AI topic | Language | Outcome |
|---|---|---|---|---|
| 1 | [🍌 Monkey and banana](proyecto-1-mono-banano-prolog/README.en.md) | Informed search (best-first with a heuristic) | Prolog | Action plan from the initial state to the goal |
| 2 | [⚖️ Resolution inference](proyecto-2-resolucion-java/README.en.md) | First-order logic: CNF, unification, refutation | Java | Proves *"Does Marco hate Caesar?"* in 7 steps |
| 3 | [🍽️ Tipping with fuzzy logic](proyecto-3-logica-difusa-cpp/README.en.md) | Mamdani fuzzy system with centroid defuzzification | C++ | Recommended tip from service and food quality |
| 4 | [🎲 Backgammon with MIN-MAX](taller-4-backgammon-minimax/README.en.md) | Two-player games, evaluation heuristic | Java (Swing) | Playable game against an AI |

---

## 🧠 What each one shows

```mermaid
flowchart LR
    A["🔎 Search<br/>Project 1"] --> B["📐 Logical reasoning<br/>Project 2"]
    B --> C["🌫️ Uncertainty<br/>Project 3"]
    C --> D["🎮 Adversarial decisions<br/>Workshop 4"]
```

- **Knowledge representation:** states, clauses, linguistic variables and boards.
- **Classic AI algorithms:** best-first, resolution with set of support, Mamdani inference and MIN-MAX.
- **Software engineering:** every solution is split into single-responsibility classes (`Unificador`, `ConversorFNC`, `MotorInferencia`, `BackgammonRules`…).

---

## ▶️ How to run

| Project | Requirements | Command |
|---|---|---|
| 1 · Prolog | [SWI-Prolog](https://www.swi-prolog.org/) | `swipl -s mono_banano.pl -g buscar -t halt` |
| 2 · Resolution | JDK 11+ | `javac -d out src/*.java && java -cp out Main` |
| 3 · Fuzzy | `g++` with C++17 | `g++ -std=c++17 *.cpp -o fuzzy && ./fuzzy` |
| 4 · Backgammon | JDK 11+ | `./run.sh` |

Each folder has its own README with the details.

---

## 👥 Authors

**Group 3** — Ángel García ([@DeluxeMovie](https://github.com/DeluxeMovie)), Laura Catalina Gómez and Silvana Molano.

> Note: source code, identifiers and program output are in Spanish, as submitted for the course.
