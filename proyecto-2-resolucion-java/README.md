# ⚖️ Proyecto 2 — Inferencia por resolución

**🇨🇴 Español** · [🇬🇧 English](README.en.md)

![Java](https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![IA](https://img.shields.io/badge/IA-L%C3%B3gica_de_primer_orden-8A2BE2?style=flat-square)

Un demostrador automático de teoremas por **refutación**: niega la consulta, la agrega a la base de conocimiento y aplica **resolución** hasta llegar a la **cláusula vacía** (contradicción). Soporta lógica proposicional y de primer orden, con **unificación de Robinson**.

## ✨ Qué hace

- Convierte fórmulas de lógica de primer orden a **Forma Normal Conjuntiva (FNC)** y muestra cada conversión.
- **Unifica** términos y variables, e imprime la sustitución aplicada en cada paso.
- Usa la estrategia de **conjunto de soporte**: al menos una de las dos cláusulas viene de la hipótesis negada.
- Muestra la **pila de cláusulas pendientes** antes de cada paso, así el razonamiento se puede seguir.

```mermaid
flowchart LR
    KB["📚 Base de conocimiento<br/>(fórmulas LPO)"] --> F["ConversorFNC"]
    Q["❓ Consulta"] --> N["Negar"] --> F
    F --> M["MotorDeResolucion<br/>+ Unificador"]
    M -->|"cláusula vacía {}"| OK["✅ DEMOSTRADO"]
```

## 🧪 Pruebas incluidas

**A. Proposicional** — *Todo hombre es mortal. Sócrates es hombre. ¿Sócrates es mortal?*

```
[Paso 1]  (2) + (1)   =>  (4): { M }
[Paso 2]  (3) + (4)   =>  {}  <-- contradiccion encontrada
>>> DEMOSTRADO <<<
```

**B. Primer orden** — el clásico de Marco y César:

1. Marco es hombre. 2. Marco es pompeyano. 3. Todo pompeyano es romano.
4. César es gobernante. 5. Todo romano es leal a César o lo odia.
6. Quien intenta asesinar a un gobernante no le es leal. 7. Marco intentó asesinar a César.

**¿Marco odia a César?** → demostrado en **7 pasos**, con sustituciones como `{x3/Marco, y4/Cesar}`.

## ▶️ Ejecución

Requiere JDK 11 o superior.

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

## 🏗️ Arquitectura

| Clase | Rol |
|---|---|
| `Termino`, `Literal`, `Clausula` | Representación de términos, literales y cláusulas |
| `Formula` | Árbol de fórmulas LPO (∀, ⇒, ∧, ∨, ¬, átomos) |
| `ConversorFNC` | LPO → cláusulas (elimina implicaciones, mueve negaciones, skolemiza) |
| `Unificador`, `Sustitucion` | Algoritmo de unificación y sus sustituciones |
| `BaseDeConocimiento` | Almacén de cláusulas |
| `MotorDeResolucion` | Refutación con conjunto de soporte y pila |
| `Main` | Pruebas A y B |
