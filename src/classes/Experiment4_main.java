package classes;

import aima.search.framework.Problem;
import aima.search.framework.Search;
import aima.search.framework.SearchAgent;
import aima.search.informed.HillClimbingSearch;
import aima.search.informed.SimulatedAnnealingSearch;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Locale;

public class Experiment4_main {

    public static void main(String[] args) {
        // Parámetros de Simulated Annealing
        int steps = 500;
        int stp = 1;
        int k = 1;
        double lamb = 0.001;

        int[] llavors = {1000, 2023, 3333, 5555, 7777, 8888, 9999, 12345, 67890, 98765};

        String carpetaDestino = "results/Experiment_4";
        new File(carpetaDestino).mkdirs();
        String csvFile = carpetaDestino + "/resultats_totes_llavors.csv";
        Locale localeES = new Locale("es", "ES");

        try (PrintWriter writer = new PrintWriter(new FileWriter(csvFile))) {
            writer.println("Centros;Grupos;Algoritmo;Llavor;Cost_Final;Temps_ms");

            for (int nCentros = 5; nCentros <= 30; nCentros += 5) {
                int nGrupos = nCentros * 20;
                int nHelis = 1;

                System.out.println("\n=== ESCENARIO: " + nCentros + " centros | " + nGrupos + " grupos ===");

                for (int llavor : llavors) {

                    runExperiment(writer, nCentros, nGrupos, nHelis, llavor, "HC", null, localeES);

                    SimulatedAnnealingSearch saSearch = new SimulatedAnnealingSearch(steps, stp, k, lamb);
                    runExperiment(writer, nCentros, nGrupos, nHelis, llavor, "SA", saSearch, localeES);
                }
            }

            System.out.println("\nExperimento 4 finalizado. Datos guardados en: " + csvFile);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Método auxiliar para ejecutar la búsqueda y registrar datos
     */
    private static void runExperiment(PrintWriter writer, int nC, int nG, int nH, int seed,
                                      String algNombre, Search saSearch, Locale locale) throws Exception {

        DesastresBoard board = new DesastresBoard(nG, nC, nH, seed, DesastresBoard.SOL_GREEDY);

        Problem problem = new Problem(
                board,
                new DesastresSuccessorFunctionHC(),
                new DesastresGoalTest(),
                new DesastresHeuristicFunction()
        );

        Search search = (saSearch == null) ? new HillClimbingSearch() : saSearch;

        long startTime = System.currentTimeMillis();
        SearchAgent agent = new SearchAgent(problem, search);
        long endTime = System.currentTimeMillis();

        DesastresBoard result = (DesastresBoard) search.getGoalState();
        double hFinal = result.heuristica1();
        long tiempo = endTime - startTime;

        System.out.println(algNombre + " | Seed: " + seed + " | Coste: " + hFinal + " | Tiempo: " + tiempo + "ms");

        writer.printf(locale, "%d;%d;%s;%d;%.2f;%d\n", nC, nG, algNombre, seed, hFinal, tiempo);
        writer.flush();
    }
}
