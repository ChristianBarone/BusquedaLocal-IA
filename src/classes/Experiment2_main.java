package classes;

import aima.search.framework.Problem;
import aima.search.framework.SearchAgent;
import aima.search.informed.HillClimbingSearch;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Locale;

public class Experiment2_main {

    public static void main(String[] args) {
        int nGrupos = 100;
        int nCentros = 5;
        int nHelis = 2;

        int[] llavors = {1000, 2023, 3333, 5555, 7777, 8888, 9999, 12345, 67890, 98765};

        int[] estrategias = {
                DesastresBoard.SOL_RANDOM,
                DesastresBoard.SOL_ORDENADA,
                DesastresBoard.SOL_CERCANIA,
                DesastresBoard.SOL_GREEDY
        };

        String[] nombres = {"ALEATORIA", "ORDENADA", "CERCANIA", "GREEDY"};

        String carpetaDestino = "results/Experiment_2";

        File directorio = new File(carpetaDestino);
        if (!directorio.exists()) {
            directorio.mkdirs();
        }

        String csvFile = carpetaDestino + "/resultats_totes_llavors.csv";

        // Usamos la configuración regional de España para que use la coma en los decimales
        Locale localeES = new Locale("es", "ES");

        try (PrintWriter writer = new PrintWriter(new FileWriter(csvFile))) {
            // Separamos por punto y coma (;) en lugar de coma (,)
            writer.println("Llavor;Estrategia;Prova_Num;Cost_Inicial;Cost_Final;Temps_ms;Nodes_Expandits;Average_Aleatoria");

            for (int llavorSeleccionada : llavors) {
                System.out.println("\n--- Llavor seleccionada: " + llavorSeleccionada + " ---");

                for (int e = 0; e < estrategias.length; e++) {
                    int numProves = (estrategias[e] == DesastresBoard.SOL_RANDOM) ? 20 : 1;

                    double[] hInicialArr = new double[numProves];
                    double[] hFinalArr = new double[numProves];
                    long[] tiempoArr = new long[numProves];
                    int[] nodosArr = new int[numProves];

                    double sumaHFinal = 0;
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

                        hInicialArr[j] = hInicial;
                        hFinalArr[j] = hFinal;
                        tiempoArr[j] = tiempo;
                        nodosArr[j] = nodos;

                        if (hFinal < millorHFinal) {
                            millorHFinal = hFinal;
                        }

                        sumaHFinal += hFinal;

                        System.out.println("  Prova " + (j + 1) + ": H_Ini=" + String.format(localeES, "%.2f", hInicial) +
                                " | H_Fin=" + String.format(localeES, "%.2f", hFinal) +
                                " | t=" + tiempo + "ms | Nodes=" + nodos);
                    }

                    String averageAleatoriaStr = "";
                    if (estrategias[e] == DesastresBoard.SOL_RANDOM) {
                        double mediaHFinal = sumaHFinal / numProves;
                        averageAleatoriaStr = String.format(localeES, "%.2f", mediaHFinal);
                        System.out.println("--- MITJANA RESULTATS (" + nombres[e] + ") : " + averageAleatoriaStr + " ---");
                    } else {
                        System.out.println("--- RESULTAT (" + nombres[e] + ") : " + String.format(localeES, "%.2f", millorHFinal) + " ---");
                    }

                    for (int j = 0; j < numProves; j++) {
                        // Usamos localeES para las comas y separamos las variables con punto y coma (;)
                        writer.printf(localeES, "%d;%s;%d;%.2f;%.2f;%d;%d;%s\n",
                                llavorSeleccionada, nombres[e], (j + 1), hInicialArr[j], hFinalArr[j], tiempoArr[j], nodosArr[j], averageAleatoriaStr);
                    }
                }
            }

            System.out.println("\nCSV generat amb èxit a: " + csvFile + "!");

        } catch (Exception e) {
            System.err.println("S'ha produït un error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}