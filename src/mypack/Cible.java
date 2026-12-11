package mypack;

import java.util.*;

public class Cible {
    private int indexBorne;
    private int indexBorneDest;
    private int carteVisee;

    public Cible(int indexBorne, int indexBorneDest, int carteVisee) {
        this.indexBorne = indexBorne;
        this.indexBorneDest = indexBorneDest;
        this.carteVisee = carteVisee;
    }

    // Getters and setters
    public int getIndexBorne() {
        return indexBorne;
    }

    public void setIndexBorne(int indexBorne) {
        this.indexBorne = indexBorne;
    }

    public int getIndexBorneDest() {
        return indexBorneDest;
    }

    public void setIndexBorneDest(int indexBorneDest) {
        this.indexBorneDest = indexBorneDest;
    }

    public int getCarteVisee() {
        return carteVisee;
    }

    public void setCarteVisee(int carteVisee) {
        this.carteVisee = carteVisee;
    }
}
