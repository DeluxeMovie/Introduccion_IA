# 🎲 Workshop 4 — Backgammon with MIN-MAX

[🇨🇴 Español](README.md) · **🇬🇧 English**

![Java](https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/UI-Swing-4285F4?style=flat-square)
![AI](https://img.shields.io/badge/AI-MIN--MAX-8A2BE2?style=flat-square)

A playable Backgammon with a **Swing** graphical interface. You play the **black** pieces and the AI plays **white**, using **depth-2 MIN-MAX** and a **custom heuristic**. Single-die variant, no betting.

## ✨ Features

- Graphical interface with board, die and valid moves.
- Full rules: movement, **hitting**, **re-entry from the bar**, **bear off**, passing when there are no moves and end-of-game detection.
- An AI that scores states with a weighted heuristic function.

## 🧠 The AI

### State representation

```
EstJuego = [ board[24], barWhite, barBlack, offWhite, offBlack, turn, die ]
```

`board[i]` holds `+N` white pieces or `-N` black pieces.

### Heuristic

```
Hb = 10·Ind1 − 1·Ind2 + 2·Ind3 + 3·Ind4
```

| Indicator | What it measures | Weight |
|---|---|---|
| `Ind1` | Own pieces borne off minus the opponent's | **+10** |
| `Ind2` | Total distance to *home* | **−1** |
| `Ind3` | Blocked points (2+ own pieces) | **+2** |
| `Ind4` | Opponent pieces on the bar minus own | **+3** |

### MIN-MAX (depth 2)

```mermaid
flowchart TD
    R["Current state · die = d"] --> MAX["MAX · AI (white)<br/>picks the best move with die d"]
    MAX --> MIN["MIN · human (black)<br/>all dice 1–6 are evaluated<br/>and the worst case for the AI is taken"]
    MIN --> H["Leaves: Heuristic.evaluate()"]
```

## ▶️ Running it

Requires JDK 11 or higher.

```bash
chmod +x run.sh && ./run.sh
```

Or manually:

```bash
mkdir -p out
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

## 🏗️ Structure

| File | Responsibility |
|---|---|
| `Main`, `BackgammonGUI`, `BackgammonPanel` | Startup, window and board drawing |
| `BackgammonRules` | Successors, terminal state and *bear off* |
| `GameState`, `Move`, `Player` | State, move and players |
| `Heuristic` | Evaluation function `Hb` |
| `MinMax` | MIN-MAX search |
| `BoardDisplay` | Text view of the board |

📑 The design explanation, with an example MIN-MAX tree, is in [`docs/Presentacion-Taller-4.pptx`](docs/Presentacion-Taller-4.pptx) (in Spanish).
