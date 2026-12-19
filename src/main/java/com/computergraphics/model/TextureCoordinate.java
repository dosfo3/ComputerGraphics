package com.computergraphics.model;


public class TextureCoordinate {

    private final double u;
    private final double v;

    public TextureCoordinate(double u, double v) {
        this.u = u;
        this.v = v;
    }

    public double getU() {
        return u;
    }

    public double getV() {
        return v;
    }
}
