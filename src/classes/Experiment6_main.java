package classes;

import aima.search.framework.Problem;
import aima.search.framework.SearchAgent;
import aima.search.informed.HillClimbingSearch;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Locale;

public class Experiment6_main {

    public static void main(String[] args) {
        // 100 grupos como el apartado 1
        int nGrupos = 100;

        int[] llavors = {1000, 2023, 3333, 5555, 7777, 8888, 9999, 12345, 67890, 98765};
        int[] hTotales = {12, 16, 20, 24, 28, 32};

        // Configuraciones: {HelisPorCentro, Nombre}
        Object[][] configuraciones = {
                {1, "DISPERSA"},
                {2, "MODERADA"},
                {4, "DENSA"}
        };

        String carpetaDestino = "results/Experiment_6";
        new File(carpetaDestino).mkdirs();
        String csvFile = carpetaDestino + "/resultats_totes_llavors.csv";
        Locale localeES = new Locale("es", "ES");

        try (PrintWriter writer = new PrintWriter(new FileWriter(csvFile))) {
            writer.println("H_Total;Configuracion;Centros;H_por_Centro;Llavor;Cost_Final;Temps_ms");

            for (int hTotal : hTotales) {
                System.out.println("\n--- Analizando H Total = " + hTotal + " ---");

                for (Object[] config : configuraciones) {
                    int hPorCentro = (int) config[0];
                    String nombreConfig = (String) config[1];

                    int nCentros = hTotal / hPorCentro;

                    System.out.println(">> Config: " + nombreConfig + " (" + nCentros + " centros)");

                    for (int llavor : llavors) {
                        DesastresBoard inicial = new DesastresBoard(nGrupos, nCentros, hPorCentro, llavor, DesastresBoard.SOL_GREEDY);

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

                        writer.printf(localeES, "%d;%s;%d;%d;%d;%.2f;%d\n",
                                hTotal, nombreConfig, nCentros, hPorCentro, llavor, hFinal, tiempo);

                        System.out.println("   Llavor " + llavor + " -> Cost: " + hFinal + " | t: " + tiempo + "ms");
                    }
                    writer.flush();
                }
            }

            System.out.println("\nExperimento 6 completado. Resultados en: " + csvFile);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}