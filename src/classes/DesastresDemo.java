package classes;

import aima.search.framework.*;
import aima.search.informed.HillClimbingSearch;
import aima.search.informed.SimulatedAnnealingSearch;

public class DesastresDemo {

    public static void main(String[] args) throws Exception {

        int nGrupos         = 50;
        int nCentros        = 5;
        int nHelisPorCentro = 2;
        int seed            = 1234;

        System.out.println("=== Estado inicial (Greedy) ===");
        DesastresBoard inicial = new DesastresBoard(nGrupos, nCentros, nHelisPorCentro, seed, DesastresBoard.SOL_GREEDY);
        System.out.println("Todos asignados: " + inicial.todoAsignado());
        System.out.println("H1 inicial:      " + String.format("%.2f", inicial.heuristica1()));
        System.out.println("H2 inicial(p=2): " + String.format("%.2f", inicial.heuristica2(2.0)));
        System.out.println();

        // ── Hill Climbing con H1 ──────────────────────────────────────────
        System.out.println("=== Hill Climbing (H1) ===");
        Problem problemHC = new Problem(
                new DesastresBoard(nGrupos, nCentros, nHelisPorCentro, seed, DesastresBoard.SOL_GREEDY),
                new DesastresSuccessorFunctionHC(),
                new DesastresGoalTest(),
                new DesastresHeuristicFunction()
        );
        HillClimbingSearch hc = new HillClimbingSearch();
        hc.search(problemHC);
        DesastresBoard resultHC = (DesastresBoard) hc.getGoalState();
        System.out.println("Todos asignados: " + resultHC.todoAsignado());
        System.out.println("H1 final HC:     " + String.format("%.2f", resultHC.heuristica1()));
        System.out.println("H2 final(p=2):   " + String.format("%.2f", resultHC.heuristica2(2.0)));
        System.out.println();

        // ── Simulated Annealing con H2 ────────────────────────────────────
        System.out.println("=== Simulated Annealing (H2, peso=2) ===");
        Problem problemSA = new Problem(
                new DesastresBoard(nGrupos, nCentros, nHelisPorCentro, seed, DesastresBoard.SOL_GREEDY),
                new DesastresSuccessorFunctionSA(),
                new DesastresGoalTest(),
                new DesastresHeuristicFunction2(2.0)
        );
        SimulatedAnnealingSearch sa = new SimulatedAnnealingSearch(2000, 100, 5, 0.001);
        sa.search(problemSA);
        DesastresBoard resultSA = (DesastresBoard) sa.getGoalState();
        System.out.println("Todos asignados: " + resultSA.todoAsignado());
        System.out.println("H1 final SA:     " + String.format("%.2f", resultSA.heuristica1()));
        System.out.println("H2 final(p=2):   " + String.format("%.2f", resultSA.heuristica2(2.0)));
    }
}
