package classes;

import aima.search.framework.HeuristicFunction;
import aima.search.framework.Problem;
import aima.search.framework.SearchAgent;
import aima.search.informed.HillClimbingSearch;
import aima.search.informed.SimulatedAnnealingSearch;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.println("===========================================");
        System.out.println("   SISTEMA DE RESCAT DE DESASTRES - HC/SA  ");
        System.out.println("===========================================\n");

        // ── Paràmetres del problema ──────────────────────────
        System.out.print("Nombre de grups a rescatar: ");
        int nGrups = sc.nextInt();

        System.out.print("Nombre de centres de rescat: ");
        int nCentres = sc.nextInt();

        System.out.print("Helicòpters per centre: ");
        int nHelis = sc.nextInt();

        System.out.print("Llavor aleatòria: ");
        int llavor = sc.nextInt();

        // ── Solució inicial ──────────────────────────────────
        System.out.println("\nSolució inicial:");
        System.out.println("  1. GREEDY");
        System.out.println("  2. RANDOM");
        System.out.print("Opció: ");
        int optSol = sc.nextInt();
        int estrategia = (optSol == 1)
                ? DesastresBoard.SOL_GREEDY
                : DesastresBoard.SOL_RANDOM;

        // ── Heurística ───────────────────────────────────────
        System.out.println("\nHeurística:");
        System.out.println("  1. H1 — suma temps total de tots els helicòpters");
        System.out.println("  2. H2 — H1 + penalització per prioritat 1");
        System.out.print("Opció: ");
        int optH = sc.nextInt();

        double peso = 0.0;
        if (optH == 2) {
            System.out.print("Pes de la penalització de prioritat (p. ex. 10.0): ");
            peso = sc.nextDouble();
        }

        HeuristicFunction heuristicaFn = (optH == 1)
                ? new DesastresHeuristicFunction()
                : new DesastresHeuristicFunction2(peso);

        // ── Algorisme ────────────────────────────────────────
        System.out.println("\nAlgorisme:");
        System.out.println("  1. Hill Climbing");
        System.out.println("  2. Simulated Annealing");
        System.out.print("Opció: ");
        int optAlg = sc.nextInt();

        int    iterTotals  = 10000;
        int    iterPerTemp = 1000;
        int  kSA         = 500;
        double lambdaSA    = 0.0001;

        if (optAlg == 2) {
            System.out.print("\nIteracions totals SA [10000]: ");
            String s = sc.next();
            if (!s.equals("")) iterTotals = Integer.parseInt(s);

            System.out.print("Iteracions per temperatura [1000]: ");
            s = sc.next();
            if (!s.equals("")) iterPerTemp = Integer.parseInt(s);

            System.out.print("Paràmetre k [500.0]: ");
            s = sc.next();
            if (!s.equals("")) kSA = Integer.parseInt(s);

            System.out.print("Paràmetre lambda [0.0001]: ");
            s = sc.next();
            if (!s.equals("")) lambdaSA = Double.parseDouble(s);
        }

        // ── Construcció del problema ─────────────────────────
        System.out.println("\n-------------------------------------------");
        System.out.println("Construint estat inicial...");

        DesastresBoard inicial = new DesastresBoard(
                nGrups, nCentres, nHelis, llavor, estrategia);

        double hInicial = (optH == 1)
                ? inicial.heuristica1()
                : inicial.heuristica2(peso);

        System.out.printf("Cost inicial (H%d): %.2f%n", optH, hInicial);

        Problem problem;
       if(optAlg == 1) {
           problem = new Problem(
                   inicial,
                   new DesastresSuccessorFunctionHC(),
                   new DesastresGoalTest(),
                   heuristicaFn
           );
       } else {

           problem = new Problem(
                   inicial,
                   new DesastresSuccessorFunctionSA(),
                   new DesastresGoalTest(),
                   heuristicaFn
           );
       }

        // ── Execució ─────────────────────────────────────────
        System.out.println("Executant " + (optAlg == 1 ? "Hill Climbing" : "Simulated Annealing") + "...");

        long t0 = System.currentTimeMillis();
        DesastresBoard resultat;

        if (optAlg == 1) {
            HillClimbingSearch search = new HillClimbingSearch();
            new SearchAgent(problem, search);
            resultat = (DesastresBoard) search.getGoalState();
        } else {
            SimulatedAnnealingSearch search = new SimulatedAnnealingSearch(
                    iterTotals, iterPerTemp, kSA, lambdaSA);
            new SearchAgent(problem, search);
            resultat = (DesastresBoard) search.getGoalState();
        }

        long temps = System.currentTimeMillis() - t0;

        // ── Resultats ────────────────────────────────────────
        double hFinal   = (optH == 1)
                ? resultat.heuristica1()
                : resultat.heuristica2(peso);
        double millora  = (hInicial - hFinal) / hInicial * 100.0;

        System.out.println("\n===========================================");
        System.out.println("             RESULTATS");
        System.out.println("===========================================");
        System.out.printf("Cost inicial  (H%d): %.2f%n", optH, hInicial);
        System.out.printf("Cost final    (H%d): %.2f%n", optH, hFinal);
        System.out.printf("Millora            : %.2f%%%n", millora);
        System.out.printf("Temps d'execució   : %d ms%n", temps);
        System.out.println("-------------------------------------------");
        System.out.println(resultat.toString());
        System.out.println("===========================================");

        sc.close();
    }
}