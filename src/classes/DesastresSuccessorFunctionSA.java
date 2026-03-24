package classes;

import aima.search.framework.Successor;
import aima.search.framework.SuccessorFunction;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DesastresSuccessorFunctionSA implements SuccessorFunction {

    private static final int OP_SWAP = 0;
    private static final int OP_MOVE = 1;
    private final Random rnd = new Random();

    @Override
    public List getSuccessors(Object aState) {
        ArrayList retVal = new ArrayList();
        DesastresBoard board = (DesastresBoard) aState;

        int nGrupos = board.getNumGrupos();
        int nHelis  = board.getNumHelicopteros();

        // Elegir operador al azar
        int op = rnd.nextInt(2);

        DesastresBoard newBoard = board.copy();
        String desc;

        if (op == OP_SWAP) {
            // Dos grupos al azar distintos
            int g1 = rnd.nextInt(nGrupos);
            int g2;
            do { g2 = rnd.nextInt(nGrupos); } while (g2 == g1);

            if (newBoard.swap(g1, g2)) {
                desc = "SWAP " + g1 + " " + g2;
            } else {
                // Si no es válido, devolver estado igual (SA lo rechazará)
                desc = "SWAP NO-OP";
                newBoard = board.copy();
            }

        } else {
            // MOVE: grupo al azar, helicóptero al azar, viaje al azar o nuevo
            int g    = rnd.nextInt(nGrupos);
            int h    = rnd.nextInt(nHelis);
            int nViatges = board.getHelicopter(h).getViatges().size();

            // -1 = viaje nuevo, 0..nViatges-1 = viaje existente
            int v = rnd.nextInt(nViatges + 1) - 1;

            if (newBoard.move(g, h, v)) {
                desc = "MOVE " + g + " -> heli " + h + " viatge " + v;
            } else {
                desc = "MOVE NO-OP";
                newBoard = board.copy();
            }
        }

        retVal.add(new Successor(desc, newBoard));
        return retVal;
    }
}
