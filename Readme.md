# Pràctica de Cerca Local — Gestió de Desastres

Implementació de cerca local (Hill Climbing i Simulated Annealing) aplicada
al problema d'assignació d'helicòpters per al rescat de grups en situació
d'emergència. Pràctica de l'assignatura d'Intel·ligència Artificial.

## Requisits

- **Java JDK** 11 o superior
- **Make**
- Llibreries (incloses a `lib/`):
    - `AIMA.jar` — framework de cerca de l'AIMA
    - `Desastres.jar` — classes del domini del problema


## Compilació

```bash
make
```

Compila tots els fitxers `.java` de `src/classes/` i deixa els `.class`
a `out/`. El directori `out/` es crea automàticament si no existeix.

## Execució

### Executar un experiment concret

```bash
make exp1    # Experiment 1 — Selecció d'operadors
make exp2    # Experiment 2 — Selecció de solució inicial
make exp3    # Experiment 3 — Paràmetres del Simulated Annealing
make exp4    # Experiment 4 — Escalabilitat conjunta
make exp5    # Experiment 5 — Escalabilitat per separat (grups / centres)
make exp6    # Experiment 6 — Comparació HC vs SA
make exp7    # Experiment 7 — Heurística H2 i ponderació
```

### Executar tots els experiments en seqüència

```bash
make run-all_exp
```

> ⚠️ L'execució completa pot trigar diversos minuts en funció del
> hardware. Cada experiment genera un o més fitxers CSV a `results/`.

### Executar la demo interactiva

```bash
make demo
```

### Executar la classe principal

```bash
make run
```

## Resultats

Cada experiment escriu els seus resultats a la carpeta `results/`:

| Experiment | Fitxer CSV generat |
|---|---|
| Exp 1 | `results/Experiment_1/Resultats_Experiment1.csv` |
| Exp 2 | `results/Experiment_2/Resultats_Experiment2.csv` |
| Exp 3 | `results/Experiment_3/Resultats_Experiment3.csv` |
| Exp 4 | `results/Experiment_4/Resultats_Experiment4.csv` |
| Exp 5A | `results/Experiment_5/Resultats_Experiment5A_Grups.csv` |
| Exp 5B | `results/Experiment_5/Resultats_Experiment5B_Centres.csv` |
| Exp 6 | `results/Experiment_6/Resultats_Experiment6.csv` |
| Exp 7 | `results/Experiment_7/Resultats_Experiment7.csv` |

## Documentació

Genera el Javadoc a la carpeta `javadoc/`:

```bash
make doc
```

Obre `javadoc/index.html` al navegador per consultar l'API.

## Neteja

Elimina els fitxers compilats de `out/`:

```bash
make clean
```

## Makefile — resum de targets

| Target | Descripció |
|---|---|
| `all` | Compila el projecte (target per defecte) |
| `compile` | Compila els fonts Java |
| `run` | Executa la classe principal |
| `run-all_exp` | Executa els 7 experiments en seqüència |
| `exp1`…`exp7` | Executa l'experiment corresponent |
| `demo` | Executa la demo interactiva |
| `doc` | Genera el Javadoc |
| `clean` | Elimina `out/` |