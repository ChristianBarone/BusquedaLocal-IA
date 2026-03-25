package classes;

import aima.search.framework.Problem;
import aima.search.framework.SearchAgent;
import aima.search.informed.HillClimbingSearch;
import java.util.Locale;

public class Experiment1_main {

    public static void main(String[] args) throws Exception {
        int nGrupos = 100;
        int nCentros = 5;
        int nHelis = 2;
        int numRepeticiones = 10;

        int[] estrategias = {
                DesastresBoard.SOL_RANDOM,
                DesastresBoard.SOL_ORDENADA,
                DesastresBoard.SOL_CERCANIA,
                DesastresBoard.SOL_GREEDY
        };

        String[] nombres = {"ALEATORIA", "ORDENADA (Round-Robin)", "CERCANIA (Base mas cercana)", "GREEDY (Distancia Minima)"};

        System.out.println("EXPERIMENTO 1: INFLUENCIA DE LA SOLUCIÓN INICIAL");
        System.out.println("nGrupos: " + nGrupos + " | nCentros: " + nCentros);
        System.out.println("-------------------------------------------------");

        for (int i = 0; i < estrategias.length; i++) {
            double sumaHFinal = 0;
            double sumaTiempo = 0;
            double sumaNodos = 0;

            System.out.println("\n>>> Probando Estrategia: " + nombres[i]);

            for (int j = 0; j < numRepeticiones; j++) {
                int seed = j * 100;

                DesastresBoard inicial = new DesastresBoard(nGrupos, nCentros, nHelis, seed, estrategias[i]);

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

                sumaHFinal += hFinal;
                sumaTiempo += tiempo;
                sumaNodos += nodos;

                System.out.println("  Rep " + j + ": H=" + String.format(Locale.US, "%.2f", hFinal) + " | t=" + tiempo + "ms | Nodos=" + nodos);
            }
            System.out.println(" ");
            System.out.println("--- RESULTADOS MEDIOS (" + nombres[i] + ") ---");
            System.out.println("Media Heuristica: " + String.format(Locale.US, "%.2f", (sumaHFinal / numRepeticiones)));
            System.out.println("Media Tiempo:     " + (sumaTiempo / numRepeticiones) + " ms");
            System.out.println("Media Nodos Exp:  " + (sumaNodos / numRepeticiones));
        }
    }
}