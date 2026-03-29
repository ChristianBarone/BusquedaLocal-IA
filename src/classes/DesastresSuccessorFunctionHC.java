package classes;

import aima.search.framework.Successor;
import aima.search.framework.SuccessorFunction;
import java.util.ArrayList;
import java.util.List;

public class DesastresSuccessorFunctionHC implements SuccessorFunction {

    private final boolean usaSwap;
    private final boolean usaMove;
    private final boolean usaReorder;

    // Constructor per defecte: tots els operadors activats (compatibilitat enrere)
    public DesastresSuccessorFunctionHC() {
        this(true, true, false);  // comportament original: swap+move
    }

    public DesastresSuccessorFunctionHC(boolean usaSwap, boolean usaMove, boolean usaReorder) {
        this.usaSwap    = usaSwap;
        this.usaMove    = usaMove;
        this.usaReorder = usaReorder;
    }

    @Override
    public List getSuccessors(Object aState) {
        List retVal = new ArrayList<>();
        DesastresBoard board = (DesastresBoard) aState;

        int nGrupos = board.getNumGrupos();
        int nHelis  = board.getNumHelicopteros();

        // SWAP: tots els parells de grups
        if (usaSwap) {
            for (int g1 = 0; g1 < nGrupos; g1++) {
                for (int g2 = g1 + 1; g2 < nGrupos; g2++) {
                    DesastresBoard newBoard = board.copy();
                    if (newBoard.swap(g1, g2)) {
                        retVal.add(new Successor("SWAP " + g1 + " " + g2, newBoard));
                    }
                }
            }
        }

        // MOVE: cada grup a cada viatge existent o nou de cada helicòpter
        if (usaMove) {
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
                                    "MOVE " + g + " -> heli " + h + " viatge " + v, newBoard));
                        }
                    }
                    if (h != heliOrig) {
                        DesastresBoard newBoard = board.copy();
                        if (newBoard.move(g, h, -1)) {
                            retVal.add(new Successor(
                                    "MOVE " + g + " -> heli " + h + " viatge nou", newBoard));
                        }
                    }
                }
            }
        }

        // REORDER: el millor ordre intern de cada viatge de cada helicòpter
        if (usaReorder) {
            for (int h = 0; h < nHelis; h++) {
                int nViatges = board.getHelicopter(h).getViatges().size();
                for (int v = 0; v < nViatges; v++) {
                    if (board.getHelicopter(h).getViatge(v).getNumGrups() > 1) {
                        DesastresBoard newBoard = board.copy();
                        newBoard.reorder(h, v);
                        retVal.add(new Successor("REORDER heli " + h + " viatge " + v, newBoard));
                    }
                }
            }
        }

        return retVal;
    }
}