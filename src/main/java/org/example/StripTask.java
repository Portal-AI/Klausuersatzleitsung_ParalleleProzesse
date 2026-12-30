package org.example;

public class StripTask implements Runnable{
    final int x_startIdx;
    final int n;
    final int k;
    final double dx;
    final double dy;
    final double[] g_of_x_i;
    final double[] h_of_y_j;
    private double result = Double.NaN;
    Throwable failure;


    public StripTask(int x_startIdx, int n, int k, double dx, double dy, double[] g_of_x_i, double[] h_of_y_j) {
        this.x_startIdx = x_startIdx;
        this.n = n;
        this.k = k;
        this.dx = dx;
        this.dy = dy;
        this.g_of_x_i = g_of_x_i;
        this.h_of_y_j = h_of_y_j;
    }

    @Override
    public void run() {
        try{
            result = integrate();
        } catch(Throwable t){
            failure = t;
        }
    }

    public double integrate(){
        double total = 0;

        int n_div_k = n/k;

        for(int i = 1; i < n; i++){
            if (i < n_div_k){
                total += g_of_x_i[x_startIdx+i] * n;
            }
            total += h_of_y_j[i] * n_div_k;
        }

        total += (g_of_x_i[x_startIdx] + g_of_x_i[x_startIdx+n_div_k]) * n/2;
        total += (h_of_y_j[0] + h_of_y_j[n]) * n_div_k/2 ;

        total = total * dx * dy;
        return total;
    }

    public double result(){
        if(failure != null){
            throw new IllegalStateException("StripComputation failed", failure);
        }
        return result;
    }
}
