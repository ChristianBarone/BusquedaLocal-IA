package classes;

import aima.search.framework.Problem;
import aima.search.framework.SearchAgent;
import aima.search.informed.HillClimbingSearch;
import aima.search.informed.SimulatedAnnealingSearch;
import IA.Desastres.Grupo;

import java.io.*;
import java.util.Locale;

public class Experiment7_main {

    public static void main(String[] args) {
        int nGrupos = 100;
        int nCentros = 5;
        int hPorCentro = 1;
        int[] llavors = {1, 2, 3, 7, 10, 12, 19, 22, 24, 98};

        double[] pesos = {0.0, 1.0, 2.0, 4.0, 8.0, 16.0, 32.0, 64.0, 128.0};

        String csvFile = "results/Experiment_7/comparativa_HC_SA.csv";
        new File("results/Experiment_7").mkdirs();
        Locale localeES = new Locale("es", "ES");

        try (PrintWriter writer = new PrintWriter(new FileWriter(csvFile))) {
            writer.println("Algorisme;Pes_W;Llavor;Temps_Total_H1;Max_P1;Temps_CPU_ms");

            for (double w : pesos) {
                System.out.println("Processant Pes W = " + w);

                for (int llavor : llavors) {

                    // --- EXECUTAR HILL CLIMBING ---
                    runExperiment(writer, "HC", w, llavor, nGrupos, nCentros, hPorCentro, localeES);

                    // --- EXECUTAR SIMULATED ANNEALING ---
                    runExperiment(writer, "SA", w, llavor, nGrupos, nCentros, hPorCentro, localeES);
                }
                writer.flush();
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private static void runExperiment(PrintWriter writer, String algo, double w, int llavor,
                                      int nG, int nC, int hC, Locale loc) throws Exception {

        DesastresBoard inicial = new DesastresBoard(nG, nC, hC, llavor, DesastresBoard.SOL_GREEDY);

        // SuccessorFunction segons l'algorisme
        Object successorFunc = algo.equals("HC") ?
                new DesastresSuccessorFunctionHC(true, true, true) :
                new DesastresSuccessorFunctionSA();

        Problem problem = new Problem(inicial, (aima.search.framework.SuccessorFunction) successorFunc,
                new DesastresGoalTest(), new DesastresHeuristicFunction2(w));

        long start = System.currentTimeMillis();
        DesastresBoard result;

        if (algo.equals("HC")) {
            HillClimbingSearch search = new HillClimbingSearch();
            new SearchAgent(problem, search);
            result = (DesastresBoard) search.getGoalState();
        } else {
            // Paràmetres SA: 10000 iteracions, 100 de l'estratègia, k=5, lambda=0.0001 (ajustar si cal)
            SimulatedAnnealingSearch search = new SimulatedAnnealingSearch(10000, 100, 5, 0.0001);
            new SearchAgent(problem, search);
            result = (DesastresBoard) search.getGoalState();
        }
        long end = System.currentTimeMillis();

        // Calcular Max P1 manualment (el temps en què l'últim P1 arriba a un centre)
        double maxP1 = calcularMaxP1(result);

        writer.printf(loc, "%s;%.1f;%d;%.2f;%.2f;%d\n",
                algo, w, llavor, result.heuristica1(), maxP1, (end - start));
    }

    private static double calcularMaxP1(DesastresBoard board) {
        double maxP1 = 0.0;
        for (int h = 0; h < board.getNumHelicopteros(); h++) {
            Helicopter heli = board.getHelicopter(h);
            double tempsAcumulat = 0.0;
            for (Viatge v : heli.getViatges()) {
                tempsAcumulat += v.obtenirTemps();
                boolean teP1 = false;
                for (Grupo g : v.getGrups()) {
                    if (g.getPrioridad() == 1) { teP1 = true; break; }
                }
                if (teP1 && tempsAcumulat > maxP1) maxP1 = tempsAcumulat;
            }
        }
        return maxP1;
    }
}