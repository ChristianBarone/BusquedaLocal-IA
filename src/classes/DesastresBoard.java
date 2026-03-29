package classes;

import IA.Desastres.Centro;
import IA.Desastres.Grupo;
import IA.Desastres.Grupos;
import IA.Desastres.Centros;

import java.util.*;

public class DesastresBoard {

    public static final int SOL_RANDOM   = 1;
    public static final int SOL_ORDENADA = 2;
    public static final int SOL_GREEDY   = 3;
    public static final int SOL_CERCANIA = 4;

    private static Centros centros;
    private static Grupos  grupos;
    private static int     numHelicopteros;

    private List<Helicopter> helicopters;
    private int[] grupoAHeli;
    private int[] grupoAViatge;
    private int[] grupoAPos;

    public DesastresBoard(int nGrupos, int nCentros, int nHelisPorCentro, int seed) {
        this(nGrupos, nCentros, nHelisPorCentro, seed, SOL_GREEDY);
    }

    public DesastresBoard(int nGrupos, int nCentros, int nHelisPorCentro, int seed, int tipoSolucion) {
        if (seed == -1) seed = (int)(Math.random() * Integer.MAX_VALUE);

        centros = new Centros(nCentros, nHelisPorCentro, seed);
        grupos  = new Grupos(nGrupos, seed);

        numHelicopteros = 0;
        for (int c = 0; c < centros.size(); c++)
            numHelicopteros += centros.get(c).getNHelicopteros();

        helicopters = new ArrayList<>(numHelicopteros);
        for (int c = 0; c < centros.size(); c++) {
            Centro centro = centros.get(c);
            for (int h = 0; h < centro.getNHelicopteros(); h++)
                helicopters.add(new Helicopter(centro));
        }

        int nG = grupos.size();
        grupoAHeli   = new int[nG];
        grupoAViatge = new int[nG];
        grupoAPos    = new int[nG];
        Arrays.fill(grupoAHeli,   -1);
        Arrays.fill(grupoAViatge, -1);
        Arrays.fill(grupoAPos,    -1);

        generarSolucionInicial(tipoSolucion);
    }

    public DesastresBoard(DesastresBoard other) {
        this.grupoAHeli   = other.grupoAHeli.clone();
        this.grupoAViatge = other.grupoAViatge.clone();
        this.grupoAPos    = other.grupoAPos.clone();

        this.helicopters = new ArrayList<>(numHelicopteros);
        for (Helicopter h : other.helicopters)
            this.helicopters.add(new Helicopter(h));
    }

    public DesastresBoard copy() { return new DesastresBoard(this); }

    private void generarSolucionInicial(int opt) {
        switch (opt) {
            case SOL_RANDOM:   generarSolucionRandom();   break;
            case SOL_ORDENADA: generarSolucionOrdenada(); break;
            case SOL_GREEDY:   generarSolucionGreedy();   break;
            case SOL_CERCANIA: generarSolucionCercania(); break;
        }
    }

    private void generarSolucionRandom() {
        List<Integer> idGrupos = new ArrayList<>();
        for (int i = 0; i < grupos.size(); i++) idGrupos.add(i);
        Collections.shuffle(idGrupos);

        for (int idG : idGrupos) {
            Grupo g = grupos.get(idG);

            int heliInicio = (int) (Math.random() * numHelicopteros);
            boolean asignado = false;

            for (int i = 0; i < numHelicopteros && !asignado; i++) {
                int hIdx = (heliInicio + i) % numHelicopteros;
                Helicopter heli = helicopters.get(hIdx);

                if (heli.assignarGrupSenseRecalcular(g)) {
                    int idxV = heli.getViatges().size() - 1;
                    grupoAHeli[idG] = hIdx;
                    grupoAViatge[idG] = idxV;
                    grupoAPos[idG] = heli.getViatge(idxV).getNumGrups() - 1;
                    asignado = true;
                }
            }
        }

        // 3. Recálculo final único: O(H * V) -> O(G) total
        for (Helicopter h : helicopters) {
            h.recalcularTempsTotal();
        }
    }

    private void generarSolucionOrdenada() {
        int heliActual = 0;
        for (int idG = 0; idG < grupos.size(); idG++) {
            for (int intento = 0; intento < numHelicopteros; intento++) {
                int h = (heliActual + intento) % numHelicopteros;
                if (helicopters.get(h).assignarGrupSenseRecalcular(grupos.get(idG))) {
                    Helicopter heli = helicopters.get(h);
                    int idxV = heli.getViatges().size() - 1;
                    grupoAHeli[idG] = h;
                    grupoAViatge[idG] = idxV;
                    grupoAPos[idG] = heli.getViatge(idxV).getNumGrups() - 1;

                    heliActual = (h + 1) % numHelicopteros;
                    break;
                }
            }
        }
        for (Helicopter h : helicopters) h.recalcularTempsTotal();
    }
    private void generarSolucionGreedy() {
        List<Integer> orden = new ArrayList<>();
        for (int i = 0; i < grupos.size(); i++) orden.add(i);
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

    private void generarSolucionCercania() {
        for (int idG = 0; idG < grupos.size(); idG++) {
            Grupo gp = grupos.get(idG);
            List<Integer> heliOrder = new ArrayList<>();
            for (int h = 0; h < numHelicopteros; h++) heliOrder.add(h);

            heliOrder.sort((h1, h2) -> {
                Helicopter heli1 = helicopters.get(h1);
                Helicopter heli2 = helicopters.get(h2);
                double d1 = distancia(heli1.getCentreBase().getCoordX(), heli1.getCentreBase().getCoordY(), gp.getCoordX(), gp.getCoordY());
                double d2 = distancia(heli2.getCentreBase().getCoordX(), heli2.getCentreBase().getCoordY(), gp.getCoordX(), gp.getCoordY());
                return Double.compare(d1, d2);
            });

            for (int h : heliOrder) {
                Helicopter heli = helicopters.get(h);
                if (heli.assignarGrupSenseRecalcular(gp)) {
                    int idxV = heli.getViatges().size() - 1;
                    grupoAHeli[idG]   = h;
                    grupoAViatge[idG] = idxV;
                    grupoAPos[idG]    = heli.getViatge(idxV).getNumGrups() - 1;
                    break;
                }
            }
        }
        for (Helicopter h : helicopters) h.recalcularTempsTotal();
    }

    public boolean swap(int idGrupo1, int idGrupo2) {
        int h1 = grupoAHeli[idGrupo1], v1 = grupoAViatge[idGrupo1], p1 = grupoAPos[idGrupo1];
        int h2 = grupoAHeli[idGrupo2], v2 = grupoAViatge[idGrupo2], p2 = grupoAPos[idGrupo2];

        if (h1 == -1 || h2 == -1) return false;
        if (h1 == h2 && v1 == v2) return false;

        Helicopter heli1 = helicopters.get(h1);
        Helicopter heli2 = helicopters.get(h2);

        if (v1 >= heli1.getViatges().size() || v2 >= heli2.getViatges().size()) return false;

        Viatge viatge1 = heli1.getViatge(v1);
        Viatge viatge2 = heli2.getViatge(v2);

        if (p1 >= viatge1.getNumGrups() || p2 >= viatge2.getNumGrups()) return false;

        Grupo g1 = viatge1.getGrups().get(p1);
        Grupo g2 = viatge2.getGrups().get(p2);

        int personasV1 = 0;
        for (Grupo g : viatge1.getGrups()) personasV1 += g.getNPersonas();

        int personasV2 = 0;
        for (Grupo g : viatge2.getGrups()) personasV2 += g.getNPersonas();

        if ((personasV1 - g1.getNPersonas() + g2.getNPersonas() > 15) ||
                (personasV2 - g2.getNPersonas() + g1.getNPersonas() > 15)) {
            return false;
        }

        viatge1.removeGrup(p1);
        viatge1.insertGrup(p1, g2);
        viatge2.removeGrup(p2);
        viatge2.insertGrup(p2, g1);

        heli1.recalcularTempsTotal();
        if (h2 != h1) heli2.recalcularTempsTotal();

        grupoAHeli[idGrupo1] = h2; grupoAViatge[idGrupo1] = v2; grupoAPos[idGrupo1] = p2;
        grupoAHeli[idGrupo2] = h1; grupoAViatge[idGrupo2] = v1; grupoAPos[idGrupo2] = p1;

        return true;
    }

    public boolean move(int idGrupo, int heliDestino, int idViatgeDestino) {
        int hOrig = grupoAHeli[idGrupo];
        if (hOrig == -1) return false;

        if (grupoAViatge[idGrupo] >= helicopters.get(hOrig).getViatges().size()) return false;

        Grupo gp = (Grupo) helicopters.get(hOrig)
                .getViatge(grupoAViatge[idGrupo])
                .getGrups().get(grupoAPos[idGrupo]);

        if (idViatgeDestino >= 0) {
            if (idViatgeDestino >= helicopters.get(heliDestino).getViatges().size()) return false;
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
            int idx = heli.getUltimViatgeP1Index();

            if (idx != -1) {
                double tAcum = 0.0;
                List<Viatge> viatges = heli.getViatges();

                // Sumamos tiempos hasta el viaje crítico
                for (int v = 0; v <= idx; v++) {
                    tAcum += viatges.get(v).obtenirTemps();
                    if (v < idx) tAcum += 10.0; // Mantenimiento
                }

                if (tAcum > maxT) maxT = tAcum;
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

        grupoAHeli[idGrupo]   = -1;
        grupoAViatge[idGrupo] = -1;
        grupoAPos[idGrupo]    = -1;
    }

    private int getIdGrupoDe(int h, int v, int p) {
        for (int idG = 0; idG < grupos.size(); idG++)
            if (grupoAHeli[idG] == h && grupoAViatge[idG] == v && grupoAPos[idG] == p)
                return idG;
        return -1;
    }

    public double getMaxTempsArribadaP1() {
        double maxP1 = 0.0;
        for (Helicopter h : helicopters) {
            double tempsHeli = h.getTempsUltimP1ArribatACentre();
            if (tempsHeli > maxP1) maxP1 = tempsHeli;
        }
        return maxP1;
    }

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