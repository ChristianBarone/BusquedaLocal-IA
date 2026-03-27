package classes;

import aima.search.framework.Problem;
import aima.search.framework.SearchAgent;
import aima.search.informed.HillClimbingSearch;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Locale;

public class Experiment2_main {

    public static void main(String[] args) {
        int nGrupos = 100;
        int nCentros = 5;
        int nHelis = 2;

        // Array amb les llavors que faràs servir per als teus diferents mapes
        int[] llavors = {1000, 2023, 3333, 5555, 7777, 8888, 9999, 12345, 67890, 98765};

        // =================================================================
        // CANVIA AQUEST ÍNDEX (0 a 9) A CADA EXECUCIÓ DEL MAIN
        int indexLlavor = 0;
        // =================================================================

        int llavorSeleccionada = llavors[indexLlavor];

        int[] estrategias = {
                DesastresBoard.SOL_RANDOM,
                DesastresBoard.SOL_ORDENADA,
                DesastresBoard.SOL_CERCANIA,
                DesastresBoard.SOL_GREEDY
        };

        String[] nombres = {"ALEATORIA", "ORDENADA", "CERCANIA", "GREEDY"};

        String carpetaDestino = "results/Experiment_2";

        java.io.File directorio = new java.io.File(carpetaDestino);
        if (!directorio.exists()) {
            directorio.mkdirs();
        }

        String csvFile = carpetaDestino + "/Resultats_llavor_" + llavorSeleccionada + ".csv";

        try (PrintWriter writer = new PrintWriter(new FileWriter(csvFile))) {
            writer.println("Llavor,Estrategia,Prova_Num,Cost_Inicial,Cost_Final,Temps_ms,Nodes_Expandits");

            System.out.println("EXPERIMENT: REINICIS ALEATORIS SOBRE UN MATEIX MAPA");
            System.out.println("Llavor seleccionada: " + llavorSeleccionada);
            System.out.println("nGrups: " + nGrupos + " | nCentros: " + nCentros);
            System.out.println("-------------------------------------------------\n");

            for (int e = 0; e < estrategias.length; e++) {

                // Si és Random fem 10 proves, si és determinista només 1
                int numProves = (estrategias[e] == DesastresBoard.SOL_RANDOM) ? 10 : 1;

                double millorHFinal = Double.MAX_VALUE;

                System.out.println(">>> Provant Estratègia: " + nombres[e] + " (" + numProves + " proves)");

                for (int j = 0; j < numProves; j++) {

                    DesastresBoard inicial = new DesastresBoard(nGrupos, nCentros, nHelis, llavorSeleccionada, estrategias[e]);
                    double hInicial = inicial.heuristica1();

                    Problem problem = new Problem(
                            inicial,
                            new DesastresSuccessorFunctionHC(),
                            new DesastresGoalTest(),
                            new DesastresHeuristicFunction()
                    );

                    HillClimbingSearch search = new HillClimbingSearch();

                    long startTime = System.currentTimeMillis();
                    SearchAgent agent = new SearchAgent(problem, search);
                    long endTime = System.currentTimeMillis();

                    DesastresBoard result = (DesastresBoard) search.getGoalState();
                    double hFinal = result.heuristica1();
                    long tiempo = endTime - startTime;

                    String nodesExp = agent.getInstrumentation().getProperty("nodesExpanded");
                    int nodos = (nodesExp != null) ? Integer.parseInt(nodesExp) : 0;

                    // Guardem la millor solució per mostrar-la per consola
                    if (hFinal < millorHFinal) {
                        millorHFinal = hFinal;
                    }

                    System.out.println("  Prova " + (j+1) + ": H_Ini=" + String.format(Locale.US, "%.2f", hInicial) +
                            " | H_Fin=" + String.format(Locale.US, "%.2f", hFinal) +
                            " | t=" + tiempo + "ms | Nodes=" + nodos);

                    // Escrivim al CSV
                    writer.printf(Locale.US, "%d,%s,%d,%.2f,%.2f,%d,%d\n",
                            llavorSeleccionada, nombres[e], (j+1), hInicial, hFinal, tiempo, nodos);
                }

                System.out.println("--- MILLOR RESULTAT (" + nombres[e] + ") : " + String.format(Locale.US, "%.2f", millorHFinal) + " ---");
                System.out.println();
            }

            System.out.println("¡CSV generat amb èxit a: " + csvFile + "!");

        } catch (Exception e) {
            System.err.println("S'ha produït un error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}