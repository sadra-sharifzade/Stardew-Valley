package com.stardewValley.models;

public enum Ground {
    SOIL("\u001B[42m", "SO"),
    PLOWED_SOIL("\u001B[43m", "PS"),
    MOSAIC("\u001B[47m", "MO"),
    ROCK("\u001B[40m", "RO"),
    WATER("\u001B[44m", "WA");
    private final String representation;
    private final String color;

    Ground(String color, String representation) {
        this.color = color;
        this.representation = representation;
    }

    public String getRepresentation() {return representation;}

    public String getColor() {return color;}
}

