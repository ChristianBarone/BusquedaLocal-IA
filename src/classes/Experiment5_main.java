package classes;

import aima.search.framework.Problem;
import aima.search.framework.SearchAgent;
import aima.search.informed.HillClimbingSearch;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Locale;

/**
 * Experiment 5: Escalat per separat de grups i de centres (Hill Climbing).
 * Sub-exp A: nCentros=5 fix, nGrupos = 100, 150, 200, 250, 300, 350, 400
 * Sub-exp B: nGrupos=100 fix, nCentros = 5, 10, 15, 20, 25, 30
 */
public class Experiment5_main {

    private static final int N_HELIS_CENTRO = 1;
    private static final int ESTRATEGIA     = DesastresBoard.SOL_GREEDY;

    private static final int   CENTROS_FIX      = 5;
    private static final int[] GRUPS_CREIXENTS  = {100, 150, 200, 250, 300, 350, 400};

    private static final int   GRUPS_FIX         = 100;
    private static final int[] CENTROS_CREIXENTS = {5, 10, 15, 20, 25, 30};

    private static final int[] LLAVORS = {
            1000, 2023, 3333, 5555, 7777, 8888, 9999, 12345, 67890, 98765
    };

    public static void main(String[] args) {

        String carpeta = "results/Experiment_5";
        new java.io.File(carpeta).mkdirs();

        // ── Sub-experiment A: augment de grups ──────────────────────
        System.out.println("EXPERIMENT 5A: ESCALAT PEL NOMBRE DE GRUPS (HC)");
        System.out.printf("Centres fix: %d | Helis/centre: %d%n", CENTROS_FIX, N_HELIS_CENTRO);
        System.out.println("======================================================\n");

        /**try (PrintWriter w = new PrintWriter(new FileWriter(
                carpeta + "/Resultats_Experiment5A_Grups.csv"))) {

            w.println("SubExp,nGrupos,nCentros,Llavor,Cost_Inicial,Cost_Final,Temps_ms,Nodes_Expandits");

            for (int nG : GRUPS_CREIXENTS) {
                double sumHIni=0, sumHFin=0, sumTemps=0, sumNodes=0;
                System.out.printf(">>> nGrups=%d  nCentres=%d%n", nG, CENTROS_FIX);

                for (int llavor : LLAVORS) {
                    DesastresBoard ini = new DesastresBoard(
                            nG, CENTROS_FIX, N_HELIS_CENTRO, llavor, ESTRATEGIA);
                    double hIni = ini.heuristica1();

                    Problem problem = new Problem(ini,
                            new DesastresSuccessorFunctionHC(),
                            new DesastresGoalTest(),
                            new DesastresHeuristicFunction());

                    HillClimbingSearch search = new HillClimbingSearch();
                    long t0 = System.currentTimeMillis();
                    SearchAgent agent = new SearchAgent(problem, search);
                    long temps = System.currentTimeMillis() - t0;

                    DesastresBoard res = (DesastresBoard) search.getGoalState();
                    double hFin = res.heuristica1();
                    String ns = agent.getInstrumentation().getProperty("nodesExpanded");
                    int nodes = (ns != null) ? Integer.parseInt(ns) : 0;

                    sumHIni+=hIni; sumHFin+=hFin; sumTemps+=temps; sumNodes+=nodes;

                    System.out.printf("  Llavor %6d: H_Ini=%8.2f | H_Fin=%8.2f | t=%5dms | Nodes=%d%n",
                            llavor, hIni, hFin, temps, nodes);
                    w.printf(Locale.US, "A,%d,%d,%d,%.2f,%.2f,%d,%d%n",
                            nG, CENTROS_FIX, llavor, hIni, hFin, temps, nodes);
                }
                int n = LLAVORS.length;
                System.out.printf("  >> MITJANES: H_Ini=%.2f | H_Fin=%.2f | t=%.1fms | Nodes=%.1f%n%n",
                        sumHIni/n, sumHFin/n, sumTemps/n, sumNodes/n);
            }
        } catch (Exception e) { e.printStackTrace(); }
**/
        // ── Sub-experiment B: augment de centres ────────────────────
        System.out.println("EXPERIMENT 5B: ESCALAT PEL NOMBRE DE CENTRES (HC)");
        System.out.printf("Grups fix: %d | Helis/centre: %d%n", GRUPS_FIX, N_HELIS_CENTRO);
        System.out.println("======================================================\n");

        try (PrintWriter w = new PrintWriter(new FileWriter(
                carpeta + "/Resultats_Experiment5B_Centres.csv"))) {

            w.println("SubExp,nGrupos,nCentros,Llavor,Cost_Inicial,Cost_Final,Temps_ms,Nodes_Expandits");

            for (int nC : CENTROS_CREIXENTS) {
                double sumHIni=0, sumHFin=0, sumTemps=0, sumNodes=0;
                System.out.printf(">>> nGrups=%d  nCentres=%d%n", GRUPS_FIX, nC);

                for (int llavor : LLAVORS) {
                    DesastresBoard ini = new DesastresBoard(
                            GRUPS_FIX, nC, N_HELIS_CENTRO, llavor, ESTRATEGIA);
                    double hIni = ini.heuristica1();

                    Problem problem = new Problem(ini,
                            new DesastresSuccessorFunctionHC(),
                            new DesastresGoalTest(),
                            new DesastresHeuristicFunction());

                    HillClimbingSearch search = new HillClimbingSearch();
                    long t0 = System.currentTimeMillis();
                    SearchAgent agent = new SearchAgent(problem, search);
                    long temps = System.currentTimeMillis() - t0;

                    DesastresBoard res = (DesastresBoard) search.getGoalState();
                    double hFin = res.heuristica1();
                    String ns = agent.getInstrumentation().getProperty("nodesExpanded");
                    int nodes = (ns != null) ? Integer.parseInt(ns) : 0;

                    sumHIni+=hIni; sumHFin+=hFin; sumTemps+=temps; sumNodes+=nodes;

                    System.out.printf("  Llavor %6d: H_Ini=%8.2f | H_Fin=%8.2f | t=%5dms | Nodes=%d%n",
                            llavor, hIni, hFin, temps, nodes);
                    w.printf(Locale.US, "B,%d,%d,%d,%.2f,%.2f,%d,%d%n",
                            GRUPS_FIX, nC, llavor, hIni, hFin, temps, nodes);
                }
                int n = LLAVORS.length;
                System.out.printf("  >> MITJANES: H_Ini=%.2f | H_Fin=%.2f | t=%.1fms | Nodes=%.1f%n%n",
                        sumHIni/n, sumHFin/n, sumTemps/n, sumNodes/n);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}