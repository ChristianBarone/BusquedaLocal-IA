package classes;

import IA.Desastres.Centro;
import IA.Desastres.Centros;
import IA.Desastres.Grupo;
import IA.Desastres.Grupos;
import java.util.ArrayList;

public class DesastresEstado {

    // Rep. completa
    private ArrayList<Helicopter> helicopters;

    // Parte estática
    private static Grupos cjGrupos;
    private static Centros cjCentros;


    public DesastresEstado(int nGrupos, int nCentros, int hPorCentro, int seed) {
        cjGrupos = new Grupos(nGrupos, seed);
        cjCentros = new Centros(nCentros, hPorCentro, seed);
        this.helicopters = new ArrayList<>();

        for (int i = 0; i < cjCentros.size(); i++) {
            Centro c = cjCentros.get(i);
            for (int h = 0; h < c.getNHelicopteros(); h++) {
                helicopters.add(new Helicopter(c));
            }
        }

        for (Helicopter h : helicopters) {
            h.getViatges().clear();
        }

        /*
        Generador de solucion inicial 1:
        Para cada helicóptero:
        - check si el grupo más cercano a su centro ya pertenece a un helicóptero
            * si no, asignar a viaje el helicóptero
        - check si el siguiente grupo más cercano a la nueva posición ya pertenece a un helicóptero o si capacidad >= 15 recogiéndolos
            * si no, asignar a viaje el helicóptero
            * ejecutar esto dos veces
        Si faltan grupos, repetir el proceso con nuevo viaje para cada helicóptero
         */
        boolean[] asignado = new boolean[cjGrupos.size()];
        int gruposRescatados = 0;

        while (gruposRescatados < nGrupos) {
            for (Helicopter h : helicopters) {
                if (gruposRescatados >= nGrupos) break;

                Centro centroBase = h.getCentreBase();
                Viatge nouViatge = new Viatge(centroBase);

                // Buscar grupo más cercano al centro base que no esté asignado
                int mejorG = -1;
                double minDist = Double.MAX_VALUE;

                for (int i = 0; i < nGrupos; i++) {
                    if (!asignado[i]) {
                        double d = calcularDistancia(centroBase.getCoordX(), centroBase.getCoordY(),
                                cjGrupos.get(i).getCoordX(), cjGrupos.get(i).getCoordY());
                        if (d < minDist) {
                            minDist = d;
                            mejorG = i;
                        }
                    }
                }

                if (mejorG != -1) {
                    Grupo gPrincipal = cjGrupos.get(mejorG);
                    nouViatge.addGrup(gPrincipal);
                    asignado[mejorG] = true;
                    gruposRescatados++;

                    // Intentar añadir hasta 2 grupos más cercanos al último grupo añadido
                    for (int iter = 0; iter < 2; iter++) {
                        if (gruposRescatados >= nGrupos) break;

                        int siguienteG = -1;
                        double minDistSiguiente = Double.MAX_VALUE;
                        Grupo ultimoGrupoAgregado = nouViatge.getGrups().get(nouViatge.getGrups().size() - 1);

                        for (int j = 0; j < nGrupos; j++) {
                            if (!asignado[j]) {
                                Grupo candidato = cjGrupos.get(j);
                                if (nouViatge.potPujarGrup(candidato)) {
                                    double d = calcularDistancia(ultimoGrupoAgregado.getCoordX(), ultimoGrupoAgregado.getCoordY(),
                                            candidato.getCoordX(), candidato.getCoordY());
                                    if (d < minDistSiguiente) {
                                        minDistSiguiente = d;
                                        siguienteG = j;
                                    }
                                }
                            }
                        }

                        if (siguienteG != -1) {
                            nouViatge.addGrup(cjGrupos.get(siguienteG));
                            asignado[siguienteG] = true;
                            gruposRescatados++;
                        }
                    }
                    h.getViatges().add(nouViatge);
                    h.recalcularTempsTotal();
                }
            }
        }
    }

    private double calcularDistancia(int x1, int y1, int x2, int y2) {
        return Math.sqrt(Math.pow(x1 - x2, 2) + Math.pow(y1 - y2, 2));
    }

    // Constructor copia para llamar en la SuccessorFunction
    public DesastresEstado(DesastresEstado otroEstado) {
        this.helicopters = new ArrayList<>();
        for (Helicopter h : otroEstado.helicopters) {
            this.helicopters.add(new Helicopter(h));
        }
    }

    public ArrayList<Helicopter> getHelicopters() {
        return helicopters;
    }

    // Heurística 1: Sumar tiempos totales de helicópteros.
    public double getSumaTiempos() {
        double total = 0;
        for (Helicopter h : helicopters) {
            total += h.getTempsTotal();
        }
        return total;
    }


    // Heurística 2: Calcular cuándo llega el último grupo de prioridad 1 a un centro.
    public double getTiempoMaxPrioridad1() {
        double maxTiempoP1 = 0;
        for (Helicopter h : helicopters) {
            double tiempoAcumulado = 0;
            for (Viatge v : h.getViatges()) {
                tiempoAcumulado += v.obtenirTemps();

                // Comprobar si en este viaje hay algún grupo P1
                for (Grupo g : v.getGrups()) {
                    if (g.getPrioridad() == 1) {
                        if (tiempoAcumulado > maxTiempoP1) maxTiempoP1 = tiempoAcumulado;
                    }
                }
                tiempoAcumulado += 10.0; // Tiempo de espera para el siguiente viaje
            }
        }
        return maxTiempoP1;
    }

    public int getNumHelicopteros() {
        return helicopters.size();
    }
}