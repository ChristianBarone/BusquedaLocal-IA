package classes;

import aima.search.framework.Problem;
import aima.search.framework.SearchAgent;
import aima.search.informed.HillClimbingSearch;
import IA.Desastres.Grupo;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Locale;

public class Experiment7_main {

    public static void main(String[] args) {
        int nGrupos = 100;
        int nCentros = 5;
        int hPorCentro = 1;
        int[] llavors = {1, 2, 3, 7, 10, 12, 19, 22, 24, 98, 99, 121, 222, 67, 344, 1222, 5554, 12121};
        double[] pesos = {0.0, 1.0, 5.0, 10.0, 25.0, 50.0, 100.0, 200.0, 500.0};

        String carpetaDestino = "results/Experiment_7";
        new File(carpetaDestino).mkdirs();
        String csvFile = carpetaDestino + "/resultats_ponderacio.csv";
        Locale localeES = new Locale("es", "ES");

        try (PrintWriter writer = new PrintWriter(new FileWriter(csvFile))) {
            writer.println("Pes_W;Llavor;Temps_Total_H1;Max_Arribada_Centre_P1;Temps_CPU_ms");

            for (double w : pesos) {
                System.out.println("Simulant Pes: " + w);
                for (int llavor : llavors) {
                    DesastresBoard inicial = new DesastresBoard(nGrupos, nCentros, hPorCentro, llavor, DesastresBoard.SOL_GREEDY);

                    Problem problem = new Problem(
                            inicial,
                            new DesastresSuccessorFunctionHC(true, true, true),
                            new DesastresGoalTest(),
                            new DesastresHeuristicFunction2(w)
                    );

                    HillClimbingSearch search = new HillClimbingSearch();
                    long start = System.currentTimeMillis();
                    new SearchAgent(problem, search);
                    long end = System.currentTimeMillis();

                    DesastresBoard result = (DesastresBoard) search.getGoalState();

                    double maxTempsP1ArribadaCentre = 0.0;

                    for (int h = 0; h < result.getNumHelicopteros(); h++) {
                        Helicopter heli = result.getHelicopter(h);
                        double tempsAcumulatHeli = 0.0;

                        for (Viatge v : heli.getViatges()) {
                            tempsAcumulatHeli += v.obtenirTemps();

                            boolean teP1 = false;
                            for (Grupo g : v.getGrups()) {
                                if (g.getPrioridad() == 1) {
                                    teP1 = true;
                                    break;
                                }
                            }

                            // Si el viatge portava un P1, el temps en què aquest P1 arriba al centre
                            // és el temps acumulat de l'helicòpter en finalitzar aquest viatge.
                            if (teP1) {
                                if (tempsAcumulatHeli > maxTempsP1ArribadaCentre) {
                                    maxTempsP1ArribadaCentre = tempsAcumulatHeli;
                                }
                            }
                        }
                    }

                    writer.printf(localeES, "%.1f;%d;%.2f;%.2f;%d\n",
                            w, llavor, result.heuristica1(), maxTempsP1ArribadaCentre, (end - start));
                }
                writer.flush();
            }
            System.out.println("Experiment 7 finalitzat. Resultats a: " + csvFile);
        } catch (Exception e) { e.printStackTrace(); }
    }
}