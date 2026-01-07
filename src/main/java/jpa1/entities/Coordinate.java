package jpa1.entities;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Embeddable
public class Coordinate {
    private int xCoord;
    private int yCoord;

    public int getXCoordInWSG84() {
        return xCoord - 1000;
    }
}
