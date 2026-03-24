package classes;

import aima.search.framework.Successor;
import aima.search.framework.SuccessorFunction;

import java.util.ArrayList;
import java.util.List;

public class DesastresSuccessorFunctionHC implements SuccessorFunction {

    @Override
    public List getSuccessors(Object aState) {
        ArrayList retVal = new ArrayList();
        DesastresBoard board = (DesastresBoard) aState;

        int nGrupos = board.getNumGrupos();
        int nHelis  = board.getNumHelicopteros();

        // SWAP: intercambiar cada par de grupos
        for (int g1 = 0; g1 < nGrupos; g1++) {
            for (int g2 = g1 + 1; g2 < nGrupos; g2++) {
                DesastresBoard newBoard = board.copy();
                if (newBoard.swap(g1, g2)) {
                    retVal.add(new Successor(
                            "SWAP " + g1 + " " + g2,
                            newBoard));
                }
            }
        }

        // MOVE: mover cada grupo a cada viaje existente de cada helicóptero
        // o a un viaje nuevo en cada helicóptero
        for (int g = 0; g < nGrupos; g++) {
            int heliOrig   = board.getGrupoAHeli(g);
            int viatgeOrig = board.getGrupoAViatge(g);

            for (int h = 0; h < nHelis; h++) {
                // Mover a viaje existente
                List viatges = board.getHelicopter(h).getViatges();
                for (int v = 0; v < viatges.size(); v++) {
                    if (h == heliOrig && v == viatgeOrig) continue;
                    DesastresBoard newBoard = board.copy();
                    if (newBoard.move(g, h, v)) {
                        retVal.add(new Successor(
                                "MOVE " + g + " -> heli " + h + " viatge " + v,
                                newBoard));
                    }
                }
                // Mover a viaje nuevo
                if (h != heliOrig) {
                    DesastresBoard newBoard = board.copy();
                    if (newBoard.move(g, h, -1)) {
                        retVal.add(new Successor(
                                "MOVE " + g + " -> heli " + h + " viatge nou",
                                newBoard));
                    }
                }
            }
        }

        return retVal;
    }
}
