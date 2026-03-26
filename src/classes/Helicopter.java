package classes;

import IA.Desastres.Centro;
import IA.Desastres.Grupo;
import java.util.ArrayList;
import java.util.List;

public class Helicopter {

    private Centro centreBase;
    private List<Viatge> viatges;
    private double tempsTotal;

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

    // Recalcula el tiempo sin limpiar viajes vacíos
    // Usar durante operadores del board para no invalidar índices
    public void recalcularTempsTotal() {
        double nouTemps = 0.0;
        for (Viatge v : viatges)
            nouTemps += v.obtenirTemps();
        nouTemps += (viatges.size() - 1) * 10.0;
        this.tempsTotal = nouTemps;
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



    // -- AUXILIAR / UTILS --

    public void netejarViatgesBuits() {
        viatges.removeIf(Viatge::isBuit);

        // Tenir sempre 1 viatge per que no peti res
        if (viatges.isEmpty()) {
            viatges.add(new Viatge(centreBase));
        }
    }
}