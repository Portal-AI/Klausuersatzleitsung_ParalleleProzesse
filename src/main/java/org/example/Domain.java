package org.example;

public record Domain(double xMin, double xMax, double yMin, double yMax) {
    public Domain {
        if (xMin > xMax) throw new IllegalArgumentException("xMin > xMax");
        if (yMin > yMax) throw new IllegalArgumentException("yMin > yMax");
    }
}
