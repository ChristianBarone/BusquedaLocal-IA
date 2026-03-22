package classes;

import aima.search.framework.HeuristicFunction;

public class DesastresHeuristicFunction implements HeuristicFunction {

    @Override
    public double getHeuristicValue(Object n) {
        DesastresBoard board = (DesastresBoard) n;
        return board.heuristica1();
    }
}
