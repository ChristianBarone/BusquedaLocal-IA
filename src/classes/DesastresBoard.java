package classes;

import IA.Desastres.Centro;
import IA.Desastres.Grupo;
import IA.Desastres.Grupos;
import IA.Desastres.Centros;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class DesastresBoard {

    // identificadores tipo de solución    
    public static final int SOL_RANDOM   = 1;
    public static final int SOL_ORDENADA = 2;
    public static final int SOL_GREEDY   = 3;

    // estructuras de centros, grupos, y el numero de helicópteros
    private static Centros centros;
    private static Grupos  grupos;
    private static int     numHelicopteros;

    // lista de los helicópteros
    private List<Helicopter> helicopters;
    private int[] grupoAHeli; // Asigna los grupos a helicópteros
    private int[] grupoAViatge; // Asigna cada grupo a un orden de viaje
    private int[] grupoAPos; // Asigna cada grupo a una posición

    public DesastresBoard(int nGrupos, int nCentros, int nHelisPorCentro, int seed) {
        this(nGrupos, nCentros, nHelisPorCentro, seed, SOL_GREEDY);
    }

    // constructor Board
    public DesastresBoard(int nGrupos, int nCentros, int nHelisPorCentro, int seed, int tipoSolucion) {
        // genera seed para orden random
        if (seed == -1) seed = (int)(Math.random() * Integer.MAX_VALUE);

        // listas de centros y grupos con parámetros dados
        centros = new Centros(nCentros, nHelisPorCentro, seed);
        grupos  = new Grupos(nGrupos, seed);

        numHelicopteros = 0;
        //suma todos los helicópteros disponibles en cada centro para tener el numero final de helicopteros
        for (int c = 0; c < centros.size(); c++)
            numHelicopteros += centros.get(c).getNHelicopteros();

        // Inicializa array de helicópteros y rellena con los helicópteros disponibles
        helicopters = new ArrayList<>(numHelicopteros);
        for (int c = 0; c < centros.size(); c++) {
            Centro centro = centros.get(c);
            for (int h = 0; h < centro.getNHelicopteros(); h++)
                helicopters.add(new Helicopter(centro));
        }

        // numero de grupos
        int nG = grupos.size();
        grupoAHeli   = new int[nG]; 
        grupoAViatge = new int[nG];
        grupoAPos    = new int[nG];
        // vectores no inicializados
        Arrays.fill(grupoAHeli,   -1);
        Arrays.fill(grupoAViatge, -1);
        Arrays.fill(grupoAPos,    -1);

        generarSolucionInicial(tipoSolucion);
    }

    // copia una board ya existente
    public DesastresBoard(DesastresBoard other) {
        this.grupoAHeli   = other.grupoAHeli.clone();
        this.grupoAViatge = other.grupoAViatge.clone();
        this.grupoAPos    = other.grupoAPos.clone();

        this.helicopters = new ArrayList<>(numHelicopteros);
        for (Helicopter h : other.helicopters)
            this.helicopters.add(new Helicopter(h));
    }
    
    // copia la instancia de la board padre
    public DesastresBoard copy() { return new DesastresBoard(this); }

    private void generarSolucionInicial(int opt) {
        switch (opt) {
            case SOL_RANDOM:   generarSolucionRandom();   break;
            case SOL_ORDENADA: generarSolucionOrdenada(); break;
            case SOL_GREEDY:   generarSolucionGreedy();   break;
        }
    }

    /* Genera una solución con un orden random: genera una ordenación random de los grupos, y cada grupo resultante
    de la ordenación, se asigna un helicóptero en orden random
     */
    private void generarSolucionRandom() {
        List<Integer> orden = new ArrayList<>();
        for (int i = 0; i < grupos.size(); i++) orden.add(i);
        fisherYates(orden);
        for (int idG : orden) {
            List<Integer> hOrder = new ArrayList<>();
            for (int h = 0; h < numHelicopteros; h++) hOrder.add(h);
            fisherYates(hOrder);
            for (int h : hOrder) {
                if (asignarGrupoAHeli(idG, h)) break;
            }
        }
    }

    /* Genera una solución ordenada  
     */
    private void generarSolucionOrdenada() {
        int heliActual = 0;
        for (int idG = 0; idG < grupos.size(); idG++) {
            for (int intento = 0; intento < numHelicopteros; intento++) {
                int h = (heliActual + intento) % numHelicopteros;
                if (asignarGrupoAHeli(idG, h)) {
                    heliActual = (h + 1) % numHelicopteros;
                    break;
                }
            }
        }
    }

    private void generarSolucionGreedy() {
        List<Integer> orden = new ArrayList<>();
        for (int i = 0; i < grupos.size(); i++) orden.add(i);
        // grupos.get(i) según javadoc — Grupos extiende ArrayList 
        orden.sort((a, b) -> Integer.compare(
            grupos.get(a).getPrioridad(),
            grupos.get(b).getPrioridad()));

        for (int idG : orden) {
            Grupo gp = grupos.get(idG);
            int    mejorHeli   = -1;
            int    mejorViatge = -1;
            double mejorDist   = Double.MAX_VALUE;

            for (int h = 0; h < numHelicopteros; h++) {
                Helicopter heli = helicopters.get(h);
                List<Viatge> viatges = heli.getViatges();

                for (int v = 0; v < viatges.size(); v++) {
                    Viatge viatge = viatges.get(v);
                    if (viatge.potPujarGrup(gp)) {
                        List<Grupo> grups = viatge.getGrups();
                        double d;
                        if (grups.isEmpty()) {
                            d = distancia(heli.getCentreBase().getCoordX(),
                                          heli.getCentreBase().getCoordY(),
                                          gp.getCoordX(), gp.getCoordY());
                        } else {
                            Grupo ultim = grups.get(grups.size() - 1);
                            d = distancia(ultim.getCoordX(), ultim.getCoordY(),
                                          gp.getCoordX(), gp.getCoordY());
                        }
                        if (d < mejorDist) {
                            mejorDist   = d;
                            mejorHeli   = h;
                            mejorViatge = v;
                        }
                    }
                }

                double dNuevo = distancia(heli.getCentreBase().getCoordX(),
                                          heli.getCentreBase().getCoordY(),
                                          gp.getCoordX(), gp.getCoordY());
                if (dNuevo < mejorDist) {
                    mejorDist   = dNuevo;
                    mejorHeli   = h;
                    mejorViatge = -1;
                }
            }

            if (mejorHeli != -1) {
                Helicopter heli = helicopters.get(mejorHeli);
                if (mejorViatge == -1) {
                    Viatge nouViatge = new Viatge(heli.getCentreBase());
                    nouViatge.addGrup(gp);
                    heli.getViatges().add(nouViatge);
                    heli.recalcularTempsTotal();
                    grupoAHeli[idG]   = mejorHeli;
                    grupoAViatge[idG] = heli.getViatges().size() - 1;
                    grupoAPos[idG]    = 0;
                } else {
                    Viatge viatge = heli.getViatge(mejorViatge);
                    int pos = viatge.getNumGrups();
                    viatge.addGrup(gp);
                    heli.recalcularTempsTotal();
                    grupoAHeli[idG]   = mejorHeli;
                    grupoAViatge[idG] = mejorViatge;
                    grupoAPos[idG]    = pos;
                }
            }
        }
    }

    public boolean swap(int idGrupo1, int idGrupo2) {
        int h1 = grupoAHeli[idGrupo1], v1 = grupoAViatge[idGrupo1], p1 = grupoAPos[idGrupo1];
        int h2 = grupoAHeli[idGrupo2], v2 = grupoAViatge[idGrupo2], p2 = grupoAPos[idGrupo2];
        if (h1 == -1 || h2 == -1) return false;
        if (h1 == h2 && v1 == v2) return false;

        Viatge viatge1 = helicopters.get(h1).getViatge(v1);
        Viatge viatge2 = helicopters.get(h2).getViatge(v2);
        Grupo  g1      = (Grupo) viatge1.getGrups().get(p1);
        Grupo  g2      = (Grupo) viatge2.getGrups().get(p2);

        int personas1 = viatge1.getGrups().stream().mapToInt(g -> ((Grupo)g).getNPersonas()).sum()
                        - g1.getNPersonas() + g2.getNPersonas();
        int personas2 = viatge2.getGrups().stream().mapToInt(g -> ((Grupo)g).getNPersonas()).sum()
                        - g2.getNPersonas() + g1.getNPersonas();
        if (personas1 > 15 || personas2 > 15) return false;

        viatge1.removeGrup(p1);
        viatge1.insertGrup(p1, g2);
        viatge2.removeGrup(p2);
        viatge2.insertGrup(p2, g1);

        helicopters.get(h1).recalcularTempsTotal();
        if (h2 != h1) helicopters.get(h2).recalcularTempsTotal();

        grupoAHeli[idGrupo1] = h2; grupoAViatge[idGrupo1] = v2; grupoAPos[idGrupo1] = p2;
        grupoAHeli[idGrupo2] = h1; grupoAViatge[idGrupo2] = v1; grupoAPos[idGrupo2] = p1;
        return true;
    }

    public boolean move(int idGrupo, int heliDestino, int idViatgeDestino) {
        int hOrig = grupoAHeli[idGrupo];
        if (hOrig == -1) return false;

        Grupo gp = (Grupo) helicopters.get(hOrig)
                                      .getViatge(grupoAViatge[idGrupo])
                                      .getGrups().get(grupoAPos[idGrupo]);

        if (idViatgeDestino >= 0) {
            Viatge dest = helicopters.get(heliDestino).getViatge(idViatgeDestino);
            if (!dest.potPujarGrup(gp)) return false;
            quitarGrupo(idGrupo);
            int pos = dest.getNumGrups();
            dest.addGrup(gp);
            helicopters.get(heliDestino).recalcularTempsTotal();
            grupoAHeli[idGrupo]   = heliDestino;
            grupoAViatge[idGrupo] = idViatgeDestino;
            grupoAPos[idGrupo]    = pos;
        } else {
            quitarGrupo(idGrupo);
            Helicopter heliDest = helicopters.get(heliDestino);
            Viatge nouViatge = new Viatge(heliDest.getCentreBase());
            nouViatge.addGrup(gp);
            heliDest.getViatges().add(nouViatge);
            heliDest.recalcularTempsTotal();
            grupoAHeli[idGrupo]   = heliDestino;
            grupoAViatge[idGrupo] = heliDest.getViatges().size() - 1;
            grupoAPos[idGrupo]    = 0;
        }
        return true;
    }

    public void reorder(int idHeli, int idViatge) {
        Viatge viatge = helicopters.get(idHeli).getViatge(idViatge);
        int n = viatge.getNumGrups();
        if (n <= 1) return;

        Centro centre = helicopters.get(idHeli).getCentreBase();
        List<Grupo> grups = new ArrayList<>(viatge.getGrups());
        int[] indices   = new int[n];
        for (int i = 0; i < n; i++) indices[i] = i;

        double mejorDist  = Double.MAX_VALUE;
        int[]  mejorOrden = indices.clone();

        do {
            double d = distancia(centre.getCoordX(), centre.getCoordY(),
                                 grups.get(indices[0]).getCoordX(),
                                 grups.get(indices[0]).getCoordY());
            for (int i = 1; i < n; i++)
                d += distancia(grups.get(indices[i-1]).getCoordX(),
                               grups.get(indices[i-1]).getCoordY(),
                               grups.get(indices[i]).getCoordX(),
                               grups.get(indices[i]).getCoordY());
            d += distancia(grups.get(indices[n-1]).getCoordX(),
                           grups.get(indices[n-1]).getCoordY(),
                           centre.getCoordX(), centre.getCoordY());
            if (d < mejorDist) { mejorDist = d; mejorOrden = indices.clone(); }
        } while (nextPermutation(indices));

        for (int i = n - 1; i >= 0; i--) viatge.removeGrup(i);
        for (int i = 0; i < n; i++) {
            viatge.addGrup(grups.get(mejorOrden[i]));
            int idGrupo = getIdGrupoDe(idHeli, idViatge, i);
            if (idGrupo >= 0) grupoAPos[idGrupo] = i;
        }
        helicopters.get(idHeli).recalcularTempsTotal();
    }

    public double heuristica1() {
        double total = 0.0;
        for (Helicopter h : helicopters)
            total += h.getTempsTotal();
        return total;
    }

    public double heuristica2(double peso) {
        return heuristica1() + peso * tempsUltimPrioritat1();
    }

    public double tempsUltimPrioritat1() {
        double maxT = 0.0;
        for (Helicopter heli : helicopters) {
            double tAcum = 0.0;
            List<Viatge> viatges = heli.getViatges();
            for (int v = 0; v < viatges.size(); v++) {
                Viatge viatge = viatges.get(v);
                tAcum += viatge.obtenirTemps();
                if (v < viatges.size() - 1) tAcum += 10.0;
                for (Object obj : viatge.getGrups()) {
                    Grupo g = (Grupo) obj;
                    if (g.getPrioridad() == 1)
                        maxT = Math.max(maxT, tAcum);
                }
            }
        }
        return maxT;
    }

    private boolean asignarGrupoAHeli(int idGrupo, int h) {
        Grupo gp = grupos.get(idGrupo);
        Helicopter heli = helicopters.get(h);
        int vAntes = heli.getViatges().size();
        if (heli.assignarGrup(gp)) {
            int vDespues = heli.getViatges().size();
            int idxV, pos;
            if (vDespues > vAntes) {
                idxV = vDespues - 1;
                pos  = 0;
            } else {
                idxV = vAntes - 1;
                pos  = heli.getViatge(idxV).getNumGrups() - 1;
            }
            grupoAHeli[idGrupo]   = h;
            grupoAViatge[idGrupo] = idxV;
            grupoAPos[idGrupo]    = pos;
            return true;
        }
        return false;
    }

    private void quitarGrupo(int idGrupo) {
        int h = grupoAHeli[idGrupo];
        int v = grupoAViatge[idGrupo];
        int p = grupoAPos[idGrupo];
        if (h == -1) return;

        Viatge viatge = helicopters.get(h).getViatge(v);
        viatge.removeGrup(p);
        helicopters.get(h).recalcularTempsTotal();

        for (int idG = 0; idG < grupos.size(); idG++)
            if (grupoAHeli[idG] == h && grupoAViatge[idG] == v && grupoAPos[idG] > p)
                grupoAPos[idG]--;

        reconstruirIndicesViatge(h);

        grupoAHeli[idGrupo]   = -1;
        grupoAViatge[idGrupo] = -1;
        grupoAPos[idGrupo]    = -1;
    }

    private void reconstruirIndicesViatge(int h) {
        List<Viatge> viatges = helicopters.get(h).getViatges();
        for (int v = 0; v < viatges.size(); v++) {
            List<Grupo> grups = viatges.get(v).getGrups();
            for (int p = 0; p < grups.size(); p++) {
                int idGrupo = getIdGrupoDe(h, v, p);
                if (idGrupo >= 0) {
                    grupoAViatge[idGrupo] = v;
                    grupoAPos[idGrupo]    = p;
                }
            }
        }
    }

    private int getIdGrupoDe(int h, int v, int p) {
        for (int idG = 0; idG < grupos.size(); idG++)
            if (grupoAHeli[idG] == h && grupoAViatge[idG] == v && grupoAPos[idG] == p)
                return idG;
        return -1;
    }

    /* Algoritmo Fisher-Yates: aleatoriza el orden de una lista 
    en tiempo lineal
     */
    private void fisherYates(List<Integer> list) {
        for (int i = list.size() - 1; i > 0; i--) {
            int j   = (int)(Math.random() * (i + 1));
            int tmp = list.get(i); list.set(i, list.get(j)); list.set(j, tmp);
        }
    }

    private boolean nextPermutation(int[] arr) {
        int n = arr.length, i = n - 2;
        while (i >= 0 && arr[i] >= arr[i + 1]) i--;
        if (i < 0) { Arrays.sort(arr); return false; }
        int j = n - 1;
        while (arr[j] <= arr[i]) j--;
        int tmp = arr[i]; arr[i] = arr[j]; arr[j] = tmp;
        for (int l = i + 1, r = n - 1; l < r; l++, r--) {
            tmp = arr[l]; arr[l] = arr[r]; arr[r] = tmp;
        }
        return true;
    }

    private double distancia(double x1, double y1, double x2, double y2) {
        double dx = x1 - x2, dy = y1 - y2;
        return Math.sqrt(dx * dx + dy * dy);
    }

    public int        getNumGrupos()           { return grupos.size(); }
    public int        getNumCentros()          { return centros.size(); }
    public int        getNumHelicopteros()     { return numHelicopteros; }
    public Helicopter getHelicopter(int h)     { return helicopters.get(h); }
    public int        getGrupoAHeli(int idG)   { return grupoAHeli[idG]; }
    public int        getGrupoAViatge(int idG) { return grupoAViatge[idG]; }
    public int        getGrupoAPos(int idG)    { return grupoAPos[idG]; }
    public static Centros getCentros()         { return centros; }
    public static Grupos  getGrupos()          { return grupos; }

    public boolean todoAsignado() {
        for (int g : grupoAHeli) if (g == -1) return false;
        return true;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        sb.append("\"todosAsignados\":").append(todoAsignado())
          .append(",\"h1\":").append(String.format(Locale.US, "%.2f", heuristica1()))
          .append(",\"helicopteros\":[");
        for (int h = 0; h < numHelicopteros; h++) {
            Helicopter heli = helicopters.get(h);
            sb.append("{\"id\":").append(h)
              .append(",\"viajes\":").append(heli.getViatges().size())
              .append(",\"tTotal\":").append(String.format(Locale.US, "%.1f", heli.getTempsTotal()))
              .append("}");
            if (h < numHelicopteros - 1) sb.append(",");
        }
        sb.append("]}");
        return sb.toString();
    }
}
