package classes;

import aima.search.framework.Successor;
import aima.search.framework.SuccessorFunction;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DesastresSuccessorFunctionSA implements SuccessorFunction {

    private static final int OP_SWAP = 0;
    private static final int OP_MOVE = 1;
    private static final int OP_RO = 3;
    private final Random rnd = new Random();

    @Override
    public List<Successor> getSuccessors(Object aState) {
        List<Successor> retVal = new ArrayList<>();
        DesastresBoard board = (DesastresBoard) aState;

        int nGrupos = board.getNumGrupos();
        int nHelis  = board.getNumHelicopteros();

        int op = rnd.nextInt(3);
        DesastresBoard newBoard = board.copy();
        String desc = "NO_OP";

        if (op == OP_SWAP) {
            int g1 = rnd.nextInt(nGrupos);
            int g2;
            do { g2 = rnd.nextInt(nGrupos); } while (g2 == g1);

            if (newBoard.swap(g1, g2)) {
                desc = "SWAP " + g1 + " " + g2;
            }
        } else if (op == OP_MOVE){
            int g = rnd.nextInt(nGrupos);
            int h = rnd.nextInt(nHelis);
            int nViatges = board.getHelicopter(h).getViatges().size();
            int v = rnd.nextInt(nViatges + 1) - 1;

            if (newBoard.move(g, h, v)) {
                desc = "MOVE " + g + " -> heli " + h + " v " + v;
            }
        } else {
            int h = rnd.nextInt(nHelis);
            int nViatges = board.getHelicopter(h).getViatges().size();
            int v = rnd.nextInt(nViatges + 1) - 1;
            newBoard.reorder(h, v);
            desc = "REORDER " + h + " viatge " + v;
        }

        retVal.add(new Successor(desc, newBoard));
        return retVal;
    }
}
