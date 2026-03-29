package classes;

import IA.Desastres.Centro;
import IA.Desastres.Grupo;
import java.util.ArrayList;
import java.util.List;

public class Viatge {

    private Centro centreBase;
    private List<Grupo> grups;
    private int totalPersones;
    private double tempsViatge;
    private boolean tePrioritat1;

    // Constructor per defecte
    public Viatge(Centro centreBase) {
        this.centreBase = centreBase;
        this.grups = new ArrayList<>();
        this.totalPersones = 0;
        this.tempsViatge = 0.0;
        this.tePrioritat1 = false;
    }

    // Constructor de còpia
    public Viatge(Viatge altreViatge) {
        this.centreBase = altreViatge.centreBase;
        this.totalPersones = altreViatge.totalPersones;
        this.tempsViatge = altreViatge.tempsViatge;
        this.grups = new ArrayList<>(altreViatge.grups);
        this.tePrioritat1 = altreViatge.tePrioritat1;
    }

    // --- VALIDACIONS ---

    public boolean potPujarGrup(Grupo grup) {
        if (grups.size() >= 3) return false;
        if (totalPersones + grup.getNPersonas() > 15) return false;
        return true;
    }

    // --- MODIFICADORS ---

    public void addGrup(Grupo grup) {
        grups.add(grup);
        totalPersones += grup.getNPersonas();
        recalcularTemps();
    }

    public void insertGrup(int index, Grupo grup) {
        grups.add(index, grup);
        totalPersones += grup.getNPersonas();
        recalcularTemps();
    }

    public Grupo removeGrup(int index) {
        Grupo g = grups.remove(index);
        totalPersones -= g.getNPersonas();
        recalcularTemps();
        return g;
    }

    // --- CÀLCUL DE LA HEURÍSTICA ---

    private void recalcularTemps() {
        if (grups.isEmpty()) {
            this.tempsViatge = 0.0;
            this.tePrioritat1 = false;
            return;
        }
        double temps = 0.0;
        this.tePrioritat1 = false;

        int actualX = centreBase.getCoordX();
        int actualY = centreBase.getCoordY();

        for (Grupo g : grups) {
            double distancia = calcularDistancia(actualX, actualY, g.getCoordX(), g.getCoordY());

            // L'helicòpter va a 100 km/h (distancia * 0.6 per passar a minuts)
            temps += distancia * 0.6;

            // Temps d'embarcament segons prioritat
            if (g.getPrioridad() == 1) {
                temps += g.getNPersonas() * 2.0;
                this.tePrioritat1 = true;
            }
            else temps += g.getNPersonas() * 1.0;

            actualX = g.getCoordX(); actualY = g.getCoordY();
        }

        double distanciaTornada = calcularDistancia(actualX, actualY, centreBase.getCoordX(), centreBase.getCoordY());
        temps += distanciaTornada * 0.6;

        this.tempsViatge = temps;
    }

    // --- GETTERS ---

    public double obtenirTemps() { return this.tempsViatge; }
    public List<Grupo> getGrups() { return grups; }
    public int getNumGrups() { return grups.size(); }
    public boolean isBuit() { return grups.isEmpty(); }

    public boolean tePrioritat1() {
        return tePrioritat1;
    }


    // -- AUXILIARAS --

    private double calcularDistancia(int x1, int y1, int x2, int y2) {
        return Math.sqrt(Math.pow(x1 - x2, 2) + Math.pow(y1 - y2, 2));
    }
}