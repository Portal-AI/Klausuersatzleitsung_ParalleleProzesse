package org.example;


import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Main{
    final static SplitDoubleBinaryOperator f = new SplitDoubleBinaryOperator(x -> Math.exp(Math.sin(x)), y -> Math.exp(Math.cos(y)));
    final static Domain domain = new Domain(-Math.PI, Math.PI, -Math.PI, Math.PI);
    final static Integrator_SplitDBO integrator = new Integrator_SplitDBO(f, domain);
    final static int K_MAX = 10;
    final static int[] n_values = new int[]{10, 100, 1000, 10000, 100000, 1000000};

    record Measurement(int n, int k, double result, double millis, int repeats){
        double diffExact(){return result - exactValue;}
    }

//    Der Wolfram-Alpha Wert ist zu ungenau für einen sinnvollen Vergleich
//    Zum Vergleichen wird der exakte Wert des Integrals gerundet auf die 13-te Nachkommastelle
//    Double erfäßt nur 15-17 signifikante Ziffern
//    Das Integral kann analytisch gelößt werden wenn man die Besselfunktion verwendet
    final static double exactValue = 99.96455487304227;
    public static void main(String[] args) throws Exception {
        Path outDir = Path.of("results");
        warmUp();
        List<Measurement> measurements = new ArrayList<>();
        for (int n: n_values){
            for(int k = 1; k <= K_MAX; k++){
                Measurement m = measure(n, k);
                measurements.add(m);
            }
            writeResults(outDir, measurements);
        }

    }
    private static void warmUp() throws InterruptedException {
        for (int i = 0; i < 5; i++) {
            integrator.integrate(1_000, 4);
        }
    }
    static Measurement measure(int n, int k) throws InterruptedException{
        List<Long> times = new ArrayList<>();
        double result = Double.NaN;
        long spent = 0;
        do{
            long start = System.nanoTime();
            result = integrator.integrate(n, k);
            long elapsed = System.nanoTime() - start;
            times.add(elapsed);
            spent += elapsed;
        } while (spent < 1_000_000_000L && times.size() < 25);

        long[] sorted = times.stream()
                .mapToLong(Long::longValue)
                .sorted()
                .toArray();
        double medianNanos = sorted.length % 2 == 1
                ? sorted[sorted.length / 2]
                : (sorted[sorted.length / 2 -1] + sorted[sorted.length / 2]) / 2.0;
        return new Measurement(n, k, result, medianNanos / 1e6, sorted.length);
    }


    private static void writeResults(Path outDir, List<Measurement> ms) throws IOException {
        Files.createDirectories(outDir);

        try (PrintWriter csv = new PrintWriter(Files.newBufferedWriter(outDir.resolve("results.csv"), StandardCharsets.UTF_8))) {
            csv.println("n;k;result;diff_exact;runtime_ms;repeats");
            for (Measurement m : ms) {
                csv.printf(Locale.ROOT, "%d;%d;%.12f;%.6e;%.3f;%d%n",
                        m.n(), m.k(), m.result(), m.diffExact(), m.millis(), m.repeats());
            }
        }

        try (PrintWriter md = new PrintWriter(Files.newBufferedWriter(outDir.resolve("results.md"), StandardCharsets.UTF_8))) {
            md.println("# Results: parallel numerical integration");
            md.println();
            md.println("f(x, y) = e^sin(x) + e^cos(y) on [-pi, pi] x [-pi, pi]");
            md.println();
            md.printf(Locale.ROOT, "- Generated: %s%n", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            md.printf(Locale.ROOT, "- Java: %s, available processors: %d%n",
                    System.getProperty("java.version"), Runtime.getRuntime().availableProcessors());
            md.printf(Locale.ROOT, "- Exact value 8·pi²·I0(1): %.12f%n", exactValue);
            md.println("- Grid: n x n cuboids, dx = dy = 2pi/n; n is rounded down to a multiple of k, each thread takes n/k columns");
            md.println("- Runtime: wall clock incl. thread start/join; median of `reps` runs (repeated while < 1 s total)");
            md.println();

            int[] ns = ms.stream().mapToInt(Measurement::n).distinct().toArray();
            for (int n : ns) {
                md.printf(Locale.ROOT, "## n = %,d%n%n", n);
                md.println("| k | result | diff to exact | runtime [ms] | reps |");
                md.println("|--:|-------:|--------------:|-------------:|-----:|");
                ms.stream().filter(m -> m.n() == n).forEach(m -> md.printf(Locale.ROOT,
                        "| %d | %.12f | %.6e | %.3f | %d |%n",
                        m.k(), m.result(), m.diffExact(), m.millis(), m.repeats()));
                md.println();
            }
        }
    }

}