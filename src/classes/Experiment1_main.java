package classes;

import aima.search.framework.Problem;
import aima.search.framework.SearchAgent;
import aima.search.informed.HillClimbingSearch;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Locale;

public class Experiment1_main {

    // =================================================================
    // Paràmetres del problema (Experiment 1 del enunciat)
    // nCentros=5, nHelisPorCentro=1, nGrupos=100
    // =================================================================
    private static final int N_GRUPOS        = 100;
    private static final int N_CENTROS       = 5;
    private static final int N_HELIS_CENTRO  = 1;

    // Solució inicial fixada per a aquest experiment (una de les propostes)
    // Es pot canviar a SOL_ORDENADA, SOL_RANDOM, etc. un cop fixada en Exp2
    private static final int ESTRATEGIA_INICIAL = DesastresBoard.SOL_GREEDY;

    // 10 llavors per tenir 10 rèpliques independents
    private static final int[] LLAVORS = {
            1000, 2023, 3333, 5555, 7777, 8888, 9999, 12345, 67890, 98765
    };

    public static void main(String[] args) {

        // Les 7 combinacions no buides de {swap, move, reorder}
        boolean[][] combinacions = {
                {true,  false, false},   // 1: SWAP
                {false, true,  false},   // 2: MOVE
                {false, false, true },   // 3: REORDER
                {true,  true,  false},   // 4: SWAP+MOVE
                {true,  false, true },   // 5: SWAP+REORDER
                {false, true,  true },   // 6: MOVE+REORDER
                {true,  true,  true }    // 7: SWAP+MOVE+REORDER
        };

        String[] nomsCombinacions = {
                "SWAP",
                "MOVE",
                "REORDER",
                "SWAP+MOVE",
                "SWAP+REORDER",
                "MOVE+REORDER",
                "SWAP+MOVE+REORDER"
        };

        String carpeta = "results/Experiment_1";
        new java.io.File(carpeta).mkdirs();
        String csvFile = carpeta + "/Resultats_Experiment1.csv";

        try (PrintWriter writer = new PrintWriter(new FileWriter(csvFile))) {

            writer.println("Llavor,Operadors,Cost_Inicial,Cost_Final,Temps_ms,Nodes_Expandits");

            System.out.println("EXPERIMENT 1: SELECCIO DEL CONJUNT D'OPERADORS");
            System.out.printf("Escenari: %d grups | %d centres | %d helis/centre%n",
                    N_GRUPOS, N_CENTROS, N_HELIS_CENTRO);
            System.out.println("Heuristica: H1 (suma temps total)");
            System.out.println("Solucio inicial: GREEDY");
            System.out.println("Repeticions per combinacio: " + LLAVORS.length);
            System.out.println("=================================================\n");

            for (int c = 0; c < combinacions.length; c++) {
                boolean usaSwap    = combinacions[c][0];
                boolean usaMove    = combinacions[c][1];
                boolean usaReorder = combinacions[c][2];

                double sumHIni   = 0, sumHFin = 0, sumTemps = 0, sumNodes = 0;
                double millorHFin = Double.MAX_VALUE;

                System.out.printf(">>> Operadors: %-20s (%d repliques)%n",
                        nomsCombinacions[c], LLAVORS.length);

                for (int llavor : LLAVORS) {

                    DesastresBoard inicial = new DesastresBoard(
                            N_GRUPOS, N_CENTROS, N_HELIS_CENTRO,
                            llavor, ESTRATEGIA_INICIAL);
                    double hInicial = inicial.heuristica1();

                    Problem problem = new Problem(
                            inicial,
                            new DesastresSuccessorFunctionHC(usaSwap, usaMove, usaReorder),
                            new DesastresGoalTest(),
                            new DesastresHeuristicFunction()
                    );

                    HillClimbingSearch search = new HillClimbingSearch();
                    long t0 = System.currentTimeMillis();
                    SearchAgent agent = new SearchAgent(problem, search);
                    long temps = System.currentTimeMillis() - t0;

                    DesastresBoard result = (DesastresBoard) search.getGoalState();
                    double hFinal = result.heuristica1();

                    String nodesStr = agent.getInstrumentation().getProperty("nodesExpanded");
                    int nodes = (nodesStr != null) ? Integer.parseInt(nodesStr) : 0;

                    sumHIni   += hInicial;
                    sumHFin   += hFinal;
                    sumTemps  += temps;
                    sumNodes  += nodes;
                    if (hFinal < millorHFin) millorHFin = hFinal;

                    System.out.printf("  Llavor %6d: H_Ini=%8.2f | H_Fin=%8.2f | t=%5dms | Nodes=%d%n",
                            llavor, hInicial, hFinal, temps, nodes);

                    writer.printf(Locale.US, "%d,%s,%.2f,%.2f,%d,%d%n",
                            llavor, nomsCombinacions[c],
                            hInicial, hFinal, temps, nodes);
                }

                int n = LLAVORS.length;
                System.out.printf("  >> MITJANES %-20s: H_Ini=%.2f | H_Fin=%.2f | t=%.1fms | Nodes=%.1f | Millor=%.2f%n%n",
                        nomsCombinacions[c],
                        sumHIni / n, sumHFin / n,
                        sumTemps / n, sumNodes / n,
                        millorHFin);
            }

            System.out.println("CSV generat a: " + csvFile);

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}