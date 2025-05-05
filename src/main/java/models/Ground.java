package models;

public enum Ground {
    SOIL("SO"),
    PLOWED_SOIL("PS"),
    MOSAIC("MO"),
    ROCK("RO"),
    WATER("WA");
    private String representation;
    private Ground(String representation) {
        this.representation = representation;
    }

    public String getRepresentation() {
        return representation;
    }

    public void setRepresentation(String representation) {
        this.representation = representation;
    }
}

