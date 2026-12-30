package org.example;

public class FillTask implements Runnable{
    private final SplitDoubleBinaryOperator f;
    private final Domain domain;
    private final int s;
    private final int n;
    private final int k;
    private final double dx;
    private final double dy;
    private final double[] g_x_i;
    private final double[] h_y_j;
    private Throwable failure;

    public FillTask(SplitDoubleBinaryOperator f, Domain domain, int s, int n, int k, double dx, double dy, double[] g_x_i, double[] h_y_j){
        this.f = f;
        this.domain = domain;
        this.s = s;
        this.n = n;
        this.k = k;
        this.dx = dx;
        this.dy = dy;
        this.g_x_i = g_x_i;
        this.h_y_j = h_y_j;
    }
    @Override
    public void run(){
        try{
            fill();
        } catch(Throwable t){
            failure = t;
        }
    }

    public void checkFailure(){
        if(failure != null){
            throw new IllegalStateException("FillTask " + s + " failed", failure);
        }
    }
    public void fill(){
        for(int i = s * (n/k); i < (s+1) * (n/k); i++){
            g_x_i[i] = f.g.apply(domain.xMin() + i * dx);
            h_y_j[i] = f.h.apply(domain.yMin() + i * dy);
        }
        if(s == k - 1){
            g_x_i[n] = f.g.apply(domain.xMax());
            h_y_j[n] = f.h.apply(domain.yMax());
        }
    }
}
