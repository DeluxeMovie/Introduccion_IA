# 🍌 Project 1 — Monkey and banana

[🇨🇴 Español](README.md) · **🇬🇧 English**

![Prolog](https://img.shields.io/badge/Prolog-74283C?style=flat-square&logo=swi-prolog&logoColor=white)
![AI](https://img.shields.io/badge/AI-Informed_search-8A2BE2?style=flat-square)

A monkey stands at the **door** of a room. A banana hangs from the **center**, and a box sits by the **window**. To reach the banana the monkey must **move the box, climb on it and grab the fruit**. The program finds the plan with a **best-first search guided by a heuristic**.

## 🧩 Problem model

Each state is `estado(MonkeyPos, BoxPos, Climbed, Banana)`.

| Element | Values |
|---|---|
| Places | `puerta` (door), `ventana` (window), `centro` (center) |
| Initial state | `estado(puerta, ventana, no, no)` |
| Goal | `estado(_, _, _, si)` (the monkey has the banana) |

### Actions

| Action | Condition |
|---|---|
| `mover(Y)` | The monkey is not on the box and changes place |
| `empujar(Y)` | Monkey and box are together, monkey not climbed; both move to `Y` |
| `subir` | Monkey and box are in the same place |
| `bajar` | The monkey is on the box |
| `coger` | Monkey in the center, on the box, without the banana |

```mermaid
flowchart LR
    S0["(P, V, NO, NB)<br/>start"] -->|mover| S1["(V, V, NO, NB)"]
    S1 -->|empujar| S2["(C, C, NO, NB)"]
    S2 -->|subir| S3["(C, C, SI, NB)"]
    S3 -->|coger| S4["(C, C, SI, TB)<br/>🍌 goal"]
```

> Print legend: `P` door · `V` window · `C` center · `SI/NO` climbed (yes/no) · `TB/NB` has / doesn't have the banana.

## 🔎 Search

The heuristic estimates how far the goal is:

```
h = dist(monkey, box) + dist(box, center) + [not climbed] + [no banana]
```

At every step the algorithm:

1. generates successors that don't repeat states in the path (avoids cycles);
2. sorts them by `h`, lowest first;
3. keeps only the **2 best** and appends them to the queue.

This pruning makes it close to a *beam search*: it explores few paths, but it does not guarantee the optimum on every problem.

## ▶️ Running it

Requires [SWI-Prolog](https://www.swi-prolog.org/).

```bash
swipl -s mono_banano.pl -g buscar -t halt
```

The program prints the full path, from `Estado inicial` to `Estado meta`.

## 📁 Contents

| File | Description |
|---|---|
| [`mono_banano.pl`](mono_banano.pl) | States, actions, heuristic, search and printing |
| [`docs/Informe-Proyecto-1.docx`](docs/Informe-Proyecto-1.docx) | Project report (in Spanish) |
