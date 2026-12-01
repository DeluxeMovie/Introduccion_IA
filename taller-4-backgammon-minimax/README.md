# 🎲 Taller 4 — Backgammon con MIN-MAX

**🇨🇴 Español** · [🇬🇧 English](README.en.md)

![Java](https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/UI-Swing-4285F4?style=flat-square)
![IA](https://img.shields.io/badge/IA-MIN--MAX-8A2BE2?style=flat-square)

Backgammon jugable con interfaz gráfica **Swing**. Juegas con las fichas **negras** y la IA con las **blancas**, usando **MIN-MAX de profundidad 2** y una **heurística propia**. Versión con **un solo dado** y sin apuestas.

## ✨ Características

- Interfaz gráfica con tablero, dado y movimientos válidos.
- Reglas completas: movimiento, **captura**, **reentrada desde la barra**, **bear off**, pase de turno sin jugadas y detección de fin de juego.
- IA que evalúa los estados con una función heurística ponderada.

## 🧠 La IA

### Representación del estado

```
EstJuego = [ board[24], barWhite, barBlack, offWhite, offBlack, turno, dado ]
```

`board[i]` guarda `+N` fichas blancas o `-N` fichas negras.

### Heurística

```
Hb = 10·Ind1 − 1·Ind2 + 2·Ind3 + 3·Ind4
```

| Indicador | Qué mide | Peso |
|---|---|---|
| `Ind1` | Fichas propias fuera del tablero menos las del rival | **+10** |
| `Ind2` | Distancia total al *home* | **−1** |
| `Ind3` | Puntos bloqueados (2+ fichas propias) | **+2** |
| `Ind4` | Fichas del rival en la barra menos las propias | **+3** |

### MIN-MAX (profundidad 2)

```mermaid
flowchart TD
    R["Estado actual · dado = d"] --> MAX["MAX · IA (blancas)<br/>elige la mejor jugada con el dado d"]
    MAX --> MIN["MIN · humano (negras)<br/>se evalúan los dados 1–6<br/>y se toma el peor caso para la IA"]
    MIN --> H["Hojas: Heuristic.evaluate()"]
```

## ▶️ Ejecución

Requiere JDK 11 o superior.

```bash
chmod +x run.sh && ./run.sh
```

O a mano:

```bash
mkdir -p out
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

## 🏗️ Estructura

| Archivo | Responsabilidad |
|---|---|
| `Main`, `BackgammonGUI`, `BackgammonPanel` | Arranque, ventana y dibujo del tablero |
| `BackgammonRules` | Sucesores, estado terminal y *bear off* |
| `GameState`, `Move`, `Player` | Estado, movimiento y jugadores |
| `Heuristic` | Función de evaluación `Hb` |
| `MinMax` | Búsqueda MIN-MAX |
| `BoardDisplay` | Vista del tablero en texto |

📑 La explicación del diseño, con un árbol MIN-MAX de ejemplo, está en [`docs/Presentacion-Taller-4.pptx`](docs/Presentacion-Taller-4.pptx).
