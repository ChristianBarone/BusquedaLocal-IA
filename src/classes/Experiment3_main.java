package classes;

import aima.search.framework.Problem;
import aima.search.framework.SearchAgent;
import aima.search.informed.SimulatedAnnealingSearch;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Locale;

public class Experiment3_main {

    public static void main(String[] args) {
        // Configuración del problema
        int nGrupos = 100;
        int nCentros = 5;
        int nHelis = 2;

        // Factores del experimento
        int[] llavors = {1000, 2023, 3333, 5555, 7777, 8888, 9999, 12345, 67890, 98765};
        int[] nIteracions = {500, 2000, 5000, 10000};
        int[] ks = {1, 5, 10};
        double[] lambdas = {0.01, 0.005, 0.001};

        int numProves = 10; // Réplicas por cada combinación
        int estrategia = DesastresBoard.SOL_GREEDY;

        // Gestión de archivos
        String carpetaDestino = "results/Experiment_3";
        File directorio = new File(carpetaDestino);
        if (!directorio.exists()) {
            directorio.mkdirs();
        }

        String csvFile = carpetaDestino + "/resultats_grid_search_SA.csv";
        Locale localeES = new Locale("es", "ES");

        // Abrimos el recurso fuera de los bucles para no sobreescribir el archivo constantemente
        try (PrintWriter writer = new PrintWriter(new FileWriter(csvFile))) {

            // Cabecera del CSV (separada por punto y coma para Excel en español)
            writer.println("Llavor;K;Lambda;Iteracions;Prova_Num;Cost_Inicial;Cost_Final;Temps_ms;Nodes_Expandits");

            System.out.println("Iniciant Grid Search de Simulated Annealing...");
            System.out.println("Total de ejecuciones previstas: " + (llavors.length * ks.length * lambdas.length * nIteracions.length * numProves));

            for (int llavor : llavors) {
                System.out.println("\n>>> Treballant amb Llavor: " + llavor);

                for (int kVal : ks) {
                    for (double lambdaVal : lambdas) {
                        for (int iter : nIteracions) {

                            System.out.println("    Config: K=" + kVal + " | L=" + lambdaVal + " | It=" + iter);

                            for (int p = 1; p <= numProves; p++) {

                                // Inicialización del problema
                                DesastresBoard inicial = new DesastresBoard(nGrupos, nCentros, nHelis, llavor, estrategia);
                                double hInicial = inicial.heuristica1();

                                Problem problem = new Problem(
                                        inicial,
                                        new DesastresSuccessorFunctionSA(),
                                        new DesastresGoalTest(),
                                        new DesastresHeuristicFunction()
                                );

                                // El constructor suele ser (pasos, stp, k, lambda)
                                // Usamos stp=100 como tenías en tu código original
                                SimulatedAnnealingSearch search = new SimulatedAnnealingSearch(iter, 100, kVal, lambdaVal);

                                long startTime = System.currentTimeMillis();
                                SearchAgent agent = new SearchAgent(problem, search);
                                long endTime = System.currentTimeMillis();

                                DesastresBoard result = (DesastresBoard) search.getGoalState();
                                double hFinal = result.heuristica1();
                                long tiempo = endTime - startTime;

                                String nodesExp = agent.getInstrumentation().getProperty("nodesExpanded");
                                int nodos = (nodesExp != null) ? Integer.parseInt(nodesExp) : 0;

                                // Escritura en el CSV
                                writer.printf(localeES, "%d;%d;%.3f;%d;%d;%.2f;%.2f;%d;%d\n",
                                        llavor, kVal, lambdaVal, iter, p, hInicial, hFinal, tiempo, nodos);
                            }
                            // Hacemos flush después de cada bloque de parámetros para no perder datos si falla
                            writer.flush();
                        }
                    }
                }
            }

            System.out.println("\n¡CSV generat amb èxit a: " + csvFile + "!");

        } catch (Exception e) {
            System.err.println("S'ha produït un error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}