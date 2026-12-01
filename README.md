<div align="center">

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:42275a,100:734b6d&height=180&section=header&text=Introducci%C3%B3n%20a%20la%20IA&fontSize=48&fontColor=ffffff&animation=fadeIn&fontAlignY=38&desc=B%C3%BAsqueda%20%C2%B7%20L%C3%B3gica%20%C2%B7%20Razonamiento%20difuso%20%C2%B7%20Juegos&descSize=16&descAlignY=62" alt="Introducción a la IA" width="100%"/>

**Cuatro proyectos de Inteligencia Artificial implementados desde cero, sin librerías de IA.**<br/>
Pontificia Universidad Javeriana · Ingeniería de Sistemas · Grupo 3

**🇨🇴 Español** · [🇬🇧 English](README.en.md)

![Prolog](https://img.shields.io/badge/Prolog-74283C?style=for-the-badge&logo=swi-prolog&logoColor=white)
![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![C++](https://img.shields.io/badge/C++-00599C?style=for-the-badge&logo=cplusplus&logoColor=white)

</div>

---

## 🗺️ Los proyectos

| # | Proyecto | Tema de IA | Lenguaje | Resultado |
|---|---|---|---|---|
| 1 | [🍌 El mono y el banano](proyecto-1-mono-banano-prolog) | Búsqueda informada (*best-first* con heurística) | Prolog | Plan de acciones desde el estado inicial hasta la meta |
| 2 | [⚖️ Inferencia por resolución](proyecto-2-resolucion-java) | Lógica de primer orden: FNC, unificación, refutación | Java | Demuestra *"¿Marco odia a César?"* en 7 pasos |
| 3 | [🍽️ Propina con lógica difusa](proyecto-3-logica-difusa-cpp) | Sistema difuso Mamdani con defuzzificación por centroide | C++ | Propina recomendada a partir de servicio y comida |
| 4 | [🎲 Backgammon con MIN-MAX](taller-4-backgammon-minimax) | Juegos de dos jugadores, heurística de evaluación | Java (Swing) | Juego jugable contra una IA |

---

## 🧠 Qué demuestra cada uno

```mermaid
flowchart LR
    A["🔎 Búsqueda<br/>Proyecto 1"] --> B["📐 Razonamiento lógico<br/>Proyecto 2"]
    B --> C["🌫️ Incertidumbre<br/>Proyecto 3"]
    C --> D["🎮 Decisión adversarial<br/>Taller 4"]
```

- **Representación del conocimiento:** estados, cláusulas, variables lingüísticas y tableros.
- **Algoritmos de IA clásica:** *best-first*, resolución con conjunto de soporte, inferencia Mamdani y MIN-MAX.
- **Ingeniería de software:** cada solución está dividida en clases con una sola responsabilidad (`Unificador`, `ConversorFNC`, `MotorInferencia`, `BackgammonRules`…).

---

## ▶️ Cómo ejecutar

| Proyecto | Requisitos | Comando |
|---|---|---|
| 1 · Prolog | [SWI-Prolog](https://www.swi-prolog.org/) | `swipl -s mono_banano.pl -g buscar -t halt` |
| 2 · Resolución | JDK 11+ | `javac -d out src/*.java && java -cp out Main` |
| 3 · Difuso | `g++` con C++17 | `g++ -std=c++17 *.cpp -o fuzzy && ./fuzzy` |
| 4 · Backgammon | JDK 11+ | `./run.sh` |

Cada carpeta tiene su propio README con el detalle.

---

## 👥 Autores

Trabajo del **Grupo 3** — Ángel García ([@DeluxeMovie](https://github.com/DeluxeMovie)), Laura Catalina Gómez y Silvana Molano.
