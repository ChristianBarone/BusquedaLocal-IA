package classes;

import aima.search.framework.Successor;
import aima.search.framework.SuccessorFunction;
import java.util.ArrayList;
import java.util.List;

public class DesastresSuccessorFunctionHC implements SuccessorFunction {

    @Override
    public List<Successor> getSuccessors(Object aState) {
        List<Successor> retVal = new ArrayList<>();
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

        // MOVE: mover cada grupo a cada viaje existente de cada helicóptero o nuevo
        for (int g = 0; g < nGrupos; g++) {
            int heliOrig   = board.getGrupoAHeli(g);
            int viatgeOrig = board.getGrupoAViatge(g);

            for (int h = 0; h < nHelis; h++) {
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