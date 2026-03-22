package classes;

import aima.search.framework.HeuristicFunction;

public class DesastresHeuristicFunction2 implements HeuristicFunction {

    private final double peso;

    public DesastresHeuristicFunction2(double peso) {
        this.peso = peso;
    }

    @Override
    public double getHeuristicValue(Object n) {
        DesastresBoard board = (DesastresBoard) n;
        return board.heuristica2(peso);
    }
}
