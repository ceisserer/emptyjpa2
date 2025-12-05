package jpa1.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;

@Entity
public class Pupil extends Person {
    //@Column(nullable = false)
    private String matNr;

    public Pupil(String firstName, String lastName, Address address, String matNr) {
        super(firstName, lastName, address);
        this.matNr = matNr;
    }

    public Pupil() {}

    public String getMatNr() {
        return matNr;
    }

    public void setMatNr(String matNr) {
        this.matNr = matNr;
    }

}
