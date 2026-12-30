package org.example;

public class Integrator_SplitDBO {
    private final SplitDoubleBinaryOperator f;
    private final Domain domain;
    public Integrator_SplitDBO(SplitDoubleBinaryOperator f, Domain domain) {
        this.f = f;
        this.domain = domain;
    }
    public double integrate(int n, int k) throws InterruptedException {
        if (k < 1 || k > n){
            throw new IllegalArgumentException("k must be between 1 and n (n=" + n + ", k=" + k + ")");
        }
//        Define Work boundaries for Workers
        int n_div_k = n / k;
        n = n_div_k * k;
        double[] g_x_i = new double[n+1];
        double[] h_y_j = new double[n+1];

        double dx = (domain.xMax()-domain.xMin())/(n);
        double dy = (domain.yMax()-domain.yMin())/(n);

        FillTask[] fillTasks = new FillTask[k];
        Thread[] threads = new Thread[k];
        for(int s = 0; s < k; s++){
            fillTasks[s] = new FillTask(f, domain, s, n, k, dx, dy, g_x_i, h_y_j);
            threads[s] = new Thread(fillTasks[s], "fill-"+s);
        }
        for(Thread t : threads){
            t.start();
        }
        for(Thread t : threads) {
            t.join();
        }
        for (FillTask task : fillTasks){
            task.checkFailure();
        }


//        create k Workers StripTask
        StripTask[] stripTasks = new StripTask[k];
        for(int s = 0; s < k; s++){
            stripTasks[s] = new StripTask(s * n_div_k, n, k, dx, dy, g_x_i, h_y_j);
            threads[s] = new Thread(stripTasks[s], "strip-"+s);
        }

        for(Thread t : threads){
            t.start();
        }
        for(Thread t : threads) {
            t.join();
        }

        double sum = 0.0;
        for (StripTask task : stripTasks){
            sum += task.result();
        }
        return sum;
    }
}