package org.example;


public class SplitDoubleBinaryOperator implements DoubleBinaryOperator{
    public RealFunction g;
    public RealFunction h;

    public SplitDoubleBinaryOperator(RealFunction g, RealFunction h){
        this.g = g;
        this.h = h;
    }

    public double applyAsDouble(double x, double y){
        return g.apply(x) + h.apply(y);
    }
}
