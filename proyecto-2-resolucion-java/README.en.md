# ⚖️ Project 2 — Resolution inference

[🇨🇴 Español](README.md) · **🇬🇧 English**

![Java](https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![AI](https://img.shields.io/badge/AI-First--order_logic-8A2BE2?style=flat-square)

An automated theorem prover based on **refutation**: it negates the query, adds it to the knowledge base and applies **resolution** until it reaches the **empty clause** (a contradiction). It supports propositional and first-order logic, with **Robinson unification**.

## ✨ What it does

- Converts first-order logic formulas to **Conjunctive Normal Form (CNF)** and shows each conversion.
- **Unifies** terms and variables and prints the substitution applied at each step.
- Uses the **set-of-support** strategy: at least one of the two clauses descends from the negated hypothesis.
- Shows the **stack of pending clauses** before every step, so the reasoning is easy to follow.

```mermaid
flowchart LR
    KB["📚 Knowledge base<br/>(FOL formulas)"] --> F["ConversorFNC"]
    Q["❓ Query"] --> N["Negate"] --> F
    F --> M["MotorDeResolucion<br/>+ Unificador"]
    M -->|"empty clause {}"| OK["✅ PROVEN"]
```

## 🧪 Included tests

**A. Propositional** — *Every man is mortal. Socrates is a man. Is Socrates mortal?*

```
[Paso 1]  (2) + (1)   =>  (4): { M }
[Paso 2]  (3) + (4)   =>  {}  <-- contradiccion encontrada
>>> DEMOSTRADO <<<
```

**B. First order** — the classic Marco and Caesar problem:

1. Marco is a man. 2. Marco is Pompeian. 3. Every Pompeian is Roman.
4. Caesar is a ruler. 5. Every Roman is loyal to Caesar or hates him.
6. Whoever tries to assassinate a ruler is not loyal to them. 7. Marco tried to assassinate Caesar.

**Does Marco hate Caesar?** → proven in **7 steps**, with substitutions such as `{x3/Marco, y4/Cesar}`.

## ▶️ Running it

Requires JDK 11 or higher.

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

## 🏗️ Architecture

| Class | Role |
|---|---|
| `Termino`, `Literal`, `Clausula` | Representation of terms, literals and clauses |
| `Formula` | FOL formula tree (∀, ⇒, ∧, ∨, ¬, atoms) |
| `ConversorFNC` | FOL → clauses (removes implications, pushes negations, skolemizes) |
| `Unificador`, `Sustitucion` | Unification algorithm and its substitutions |
| `BaseDeConocimiento` | Clause store |
| `MotorDeResolucion` | Refutation with set of support and a stack |
| `Main` | Tests A and B |
