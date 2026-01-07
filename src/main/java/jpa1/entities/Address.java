package jpa1.entities;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;

@Entity
public class Address {
    @Id
    @GeneratedValue
    private Long id;

    private String city;
    private String zipCode;
    private String num;

    private Coordinate coord;


    @OneToMany(fetch = FetchType.EAGER,mappedBy = "address")
    private List<Person> persons = new ArrayList<>();
    
    public Address() {}

    public Address(String city, String zipCode, String num) {
        this.city = city;
        this.zipCode = zipCode;
        this.num = num;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getCity() {
        return city;
    }
    public void setCity(String city) {
        this.city = city;
    }
    public String getZipCode() {
        return zipCode;
    }
    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }
    public String getNum() {
        return num;
    }
    public void setNum(String num) {
        this.num = num;
    }
    public List<Person> getPersons() {
        return persons;
    }

    
}
