package classes;

import IA.Desastres.Centro;
import IA.Desastres.Grupo;
import java.util.ArrayList;
import java.util.List;

public class Helicopter {

    private Centro centreBase;
    private List<Viatge> viatges;
    private double tempsTotal;
    private int ultimViatgeP1Index = -1;

    // Constructor per defecte
    public Helicopter(Centro centreBase) {
        this.centreBase = centreBase;
        this.viatges = new ArrayList<>();
        this.viatges.add(new Viatge(centreBase));
        this.tempsTotal = 0.0;
    }

    // Constructor de còpia
    public Helicopter(Helicopter altreHelicopter) {
        this.centreBase = altreHelicopter.centreBase;
        this.tempsTotal = altreHelicopter.tempsTotal;
        this.viatges = new ArrayList<>();
        this.ultimViatgeP1Index = altreHelicopter.getUltimViatgeP1Index();

        // Clonem cada viatge
        for (Viatge v : altreHelicopter.viatges) {
            this.viatges.add(new Viatge(v));
        }
    }

    // --- GETTERS ---
    public Centro getCentreBase() { return centreBase; }
    public List<Viatge> getViatges() { return viatges; }
    public double getTempsTotal() { return tempsTotal; }

    public Viatge getViatge(int index) {
        return viatges.get(index);
    }

    // --- MÈTODES PER ACTUALITZAR ESTAT ---

    public void recalcularTempsTotal() {
        double nouTemps = 0.0;
        this.ultimViatgeP1Index = -1; // Reset

        for (int i = 0; i < viatges.size(); i++) {
            Viatge v = viatges.get(i);
            nouTemps += v.obtenirTemps();

            if (v.tePrioritat1()) {
                this.ultimViatgeP1Index = i;
            }
        }
        nouTemps += (viatges.size() - 1) * 10.0;
        this.tempsTotal = nouTemps;
    }

    public int getUltimViatgeP1Index() {
        return ultimViatgeP1Index;
    }

    // Limpia viajes vacíos y recalcula
    // Usar solo al generar el estado inicial
    public void netejarIRecalcular() {
        netejarViatgesBuits();
        recalcularTempsTotal();
    }

    // -- PER ESTAT INICIAL

    // Cerca un forat disponible a l'ultim viatge
    public boolean assignarGrup(Grupo grup) {
        Viatge ultimViatge = viatges.get(viatges.size() - 1);

        if (ultimViatge.potPujarGrup(grup)) {
            ultimViatge.addGrup(grup);
            recalcularTempsTotal();
            return true;
        } else {
            // Si no hi cap, creem un viatge nou
            Viatge nouViatge = new Viatge(centreBase);
            if (nouViatge.potPujarGrup(grup)) {
                nouViatge.addGrup(grup);
                viatges.add(nouViatge);
                recalcularTempsTotal();
                return true;
            }
        }
        return false;
    }

    // Métode més eficient per la solució inicial
    public boolean assignarGrupSenseRecalcular(Grupo grup) {
        if (viatges.isEmpty()) {
            Viatge v = new Viatge(centreBase);
            v.addGrup(grup);
            viatges.add(v);
            return true;
        }

        Viatge ultim = viatges.get(viatges.size() - 1);
        if (ultim.potPujarGrup(grup)) {
            ultim.addGrup(grup);
            return true;
        } else {
            Viatge nouV = new Viatge(centreBase);
            nouV.addGrup(grup);
            viatges.add(nouV);
            return true;
        }
    }

    public double getTempsUltimP1ArribatACentre() {
        double tempsAcumulat = 0.0;
        double ultimTempsP1 = 0.0;

        for (Viatge v : viatges) {
            tempsAcumulat += v.obtenirTemps();
            if (v.tePrioritat1()) {
                ultimTempsP1 = tempsAcumulat;
            }
        }
        return ultimTempsP1;
    }



    // -- AUXILIAR / UTILS --

    public void netejarViatgesBuits() {
        viatges.removeIf(Viatge::isBuit);

        // Tenir sempre 1 viatge per que no peti res
        if (viatges.isEmpty()) {
            viatges.add(new Viatge(centreBase));
        }
    }
}