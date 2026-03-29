package classes;

import aima.search.framework.Problem;
import aima.search.framework.SearchAgent;
import aima.search.informed.SimulatedAnnealingSearch;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Locale;

public class Experiment3_main {

    private class Pair {
        private int first;
        private double second;

        public Pair (int fst, double scnd) {
            first = fst;
            second = scnd;
        }

        public int first() {return first;}
        public double second() {return second;}
    }

    public static void main(String[] args) {
        int nGrupos = 100;
        int nCentros = 5;
        int nHelis = 2;

        // Array amb les llavors que faràs servir per als teus diferents mapes
        int[] llavors = {1000, 2023, 3333, 5555, 7777, 8888, 9999, 12345, 67890, 98765};

        int estrategia = DesastresBoard.SOL_GREEDY;
        int[] nIteracions = {1000, 10000, 100000};
        int[] ks = {1, 4, 16, 64, 256};
        double[] lambdas = {1, 0.1, 0.01, 0.001, 0.0001};

        int numProves = 10;
        String carpetaDestino = "results/Experiment_3";

        java.io.File directorio = new java.io.File(carpetaDestino);
        if (!directorio.exists()) {
            directorio.mkdirs();
        }

        String csvFile = carpetaDestino + "/resultats_totes_llavors.csv";

        // // a la prova prova p amb parametres k i l hem obtingut una solucio amb heuristica = hs [k][l][p]
        // double[ks.lenght][lambdas.length][numProves] hs;
        // // nIteracions [k][l] = num iteracions amb el que hem obtingut millors resultats.
        // // hs [k][l] ha estat calculat amb aquest valor d'iteracions
        // int [ks.length][lambdas.length] nIteracions;
        for (int iLlavor = 0; iLlavor < llavors.length; iLlavor++) {

            try (PrintWriter writer = new PrintWriter(new FileWriter(csvFile))) {
                writer.println("Llavor, k, lambda, nIteracions, Prova_Num, Cost_Inicial, Cost_Final, Temps_ms, Nodes_Expandits");
                for (int k = 0; k < ks.length; k++) {

                    //System.out.println("EXPERIMENT: REINICIS ALEATORIS SOBRE UN MATEIX MAPA");
                    System.out.println("Llavor seleccionada: " + llavors[iLlavor]);
                    System.out.println("nGrups: " + nGrupos + " | nCentros: " + nCentros);
                    System.out.println("-------------------------------------------------\n");

                    for (int l = 0; l < lambdas.length; l++) {

                        double millorHFinal = Double.MAX_VALUE;

                        System.out.println(">>> Provant valors: k = " + ks[k] + ", lambda = " + lambdas[l]);

                        int bestNIter = 0;
                        for (int i = 0; i < nIteracions.length; i++) {
                            double mitjanaHFinal = 0;
                            for (int j = 0; j < numProves; j++) {

                                DesastresBoard inicial = new DesastresBoard(nGrupos, nCentros, nHelis, llavors[iLlavor], estrategia);
                                double hInicial = inicial.heuristica1();

                                Problem problem = new Problem(
                                                              inicial,
                                                              new DesastresSuccessorFunctionSA(),
                                                              new DesastresGoalTest(),
                                                              new DesastresHeuristicFunction()
                                                              );

                                SimulatedAnnealingSearch search =  new SimulatedAnnealingSearch(nIteracions[i],100,ks[k],lambdas[l]);

                                long startTime = System.currentTimeMillis();
                                SearchAgent agent = new SearchAgent(problem, search);
                                long endTime = System.currentTimeMillis();

                                DesastresBoard result = (DesastresBoard) search.getGoalState();
                                double hFinal = result.heuristica1();
                                long tiempo = endTime - startTime;

                                String nodesExp = agent.getInstrumentation().getProperty("nodesExpanded");
                                int nodos = (nodesExp != null) ? Integer.parseInt(nodesExp) : 0;

                                if (j == 0) mitjanaHFinal = hFinal;
                                else mitjanaHFinal = (mitjanaHFinal * (j - 1) + hFinal) / j;
                            }
                            if (mitjanaHFinal < millorHFinal) {
                                millorHFinal = mitjanaHFinal;
                                bestNIter = nIteracions[i];
                            }
                        }
                        System.out.println("--- MILLOR RESULTAT ( k = " + ks[k] + " lambda = " + lambdas[l] + ") : " + String.format(Locale.US, "%.2f", millorHFinal) + " amb " + bestNIter + " iteracions ---");
                        System.out.println();
                    }

                }

                System.out.println("¡CSV generat amb èxit a: " + csvFile + "!");

            } catch (Exception e) {
                System.err.println("S'ha produït un error: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}
