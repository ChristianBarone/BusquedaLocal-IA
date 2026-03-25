package classes;

import aima.search.framework.Problem;
import aima.search.framework.SearchAgent;
import aima.search.informed.HillClimbingSearch;
import aima.search.informed.SimulatedAnnealingSearch;
import java.util.Properties;

public class DesastresDemo {

    public static void main(String[] args) throws Exception {

        int nGrupos         = 50;
        int nCentros        = 5;
        int nHelisPorCentro = 2;
        int seed            = 1234;

        System.out.println("=== Estado inicial (Greedy) ===");
        DesastresBoard inicial = new DesastresBoard(nGrupos, nCentros, nHelisPorCentro, seed, DesastresBoard.SOL_GREEDY);
        System.out.println("H1 inicial: " + String.format("%.2f", inicial.heuristica1()));
        System.out.println();

        // --- Hill Climbing ---
        System.out.println("=== Ejecutando Hill Climbing (H1) ===");
        Problem problemHC = new Problem(
                inicial,
                new DesastresSuccessorFunctionHC(),
                new DesastresGoalTest(),
                new DesastresHeuristicFunction()
        );
        HillClimbingSearch hc = new HillClimbingSearch();
        SearchAgent agentHC = new SearchAgent(problemHC, hc);

        DesastresBoard resultHC = (DesastresBoard) hc.getGoalState();
        System.out.println("H1 final HC: " + String.format("%.2f", resultHC.heuristica1()));
        printInstrumentation(agentHC.getInstrumentation());
        System.out.println();

        // --- Simulated Annealing ---
        System.out.println("=== Ejecutando Simulated Annealing (H2, peso=2) ===");
        Problem problemSA = new Problem(
                inicial,
                new DesastresSuccessorFunctionSA(),
                new DesastresGoalTest(),
                new DesastresHeuristicFunction2(2.0)
        );
        // Parámetros: pasos, iteraciones por paso, k, lambda
        SimulatedAnnealingSearch sa = new SimulatedAnnealingSearch(10000, 100, 5, 0.001);
        SearchAgent agentSA = new SearchAgent(problemSA, sa);

        DesastresBoard resultSA = (DesastresBoard) sa.getGoalState();
        System.out.println("H1 final SA: " + String.format("%.2f", resultSA.heuristica1()));
        printInstrumentation(agentSA.getInstrumentation());
    }

    private static void printInstrumentation(Properties properties) {
        for (Object key : properties.keySet()) {
            System.out.println(key + " : " + properties.getProperty((String) key));
        }
    }
}