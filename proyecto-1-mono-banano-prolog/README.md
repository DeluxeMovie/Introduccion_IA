# 🍌 Proyecto 1 — El mono y el banano

**🇨🇴 Español** · [🇬🇧 English](README.en.md)

![Prolog](https://img.shields.io/badge/Prolog-74283C?style=flat-square&logo=swi-prolog&logoColor=white)
![IA](https://img.shields.io/badge/IA-B%C3%BAsqueda_informada-8A2BE2?style=flat-square)

Un mono en la puerta de una habitación quiere un banano colgado del **centro**. Hay una caja en la **ventana**. Para alcanzarlo tiene que **mover la caja, subirse y cogerlo**. El programa encuentra el plan con una **búsqueda best-first guiada por una heurística**.

## 🧩 Modelo del problema

Cada estado es `estado(PosMono, PosCaja, Subido, Banano)`.

| Elemento | Valores |
|---|---|
| Lugares | `puerta`, `ventana`, `centro` |
| Estado inicial | `estado(puerta, ventana, no, no)` |
| Meta | `estado(_, _, _, si)` (el mono tiene el banano) |

### Acciones

| Acción | Condición |
|---|---|
| `mover(Y)` | El mono no está subido y cambia de lugar |
| `empujar(Y)` | Mono y caja están juntos y sin subir; ambos pasan a `Y` |
| `subir` | Mono y caja están en el mismo lugar |
| `bajar` | El mono está sobre la caja |
| `coger` | Mono en el centro, subido a la caja y sin banano |

```mermaid
flowchart LR
    S0["(P, V, NO, NB)<br/>inicio"] -->|mover| S1["(V, V, NO, NB)"]
    S1 -->|empujar| S2["(C, C, NO, NB)"]
    S2 -->|subir| S3["(C, C, SI, NB)"]
    S3 -->|coger| S4["(C, C, SI, TB)<br/>🍌 meta"]
```

> Leyenda al imprimir: `P` puerta · `V` ventana · `C` centro · `SI/NO` subido · `TB/NB` tiene / no tiene banano.

## 🔎 Búsqueda

La heurística estima cuánto falta para ganar:

```
h = dist(mono, caja) + dist(caja, centro) + [no subido] + [sin banano]
```

En cada paso el algoritmo:

1. genera los sucesores que no repiten estados del camino (evita ciclos);
2. los ordena por `h` de menor a mayor;
3. conserva solo los **2 mejores** y los añade a la cola.

Esa poda lo acerca a una búsqueda en haz (*beam search*): explora pocos caminos, aunque no garantiza el óptimo en cualquier problema.

## ▶️ Ejecución

Requiere [SWI-Prolog](https://www.swi-prolog.org/).

```bash
swipl -s mono_banano.pl -g buscar -t halt
```

El programa imprime el camino completo, desde `Estado inicial` hasta `Estado meta`.

## 📁 Contenido

| Archivo | Descripción |
|---|---|
| [`mono_banano.pl`](mono_banano.pl) | Estados, acciones, heurística, búsqueda e impresión |
| [`docs/Informe-Proyecto-1.docx`](docs/Informe-Proyecto-1.docx) | Informe del proyecto |
