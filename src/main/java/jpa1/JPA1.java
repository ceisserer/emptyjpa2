package jpa1;

import java.util.List;
import jakarta.persistence.*;
import jpa1.entities.Address;
import jpa1.entities.Person;
//import jpa1.entities.*;
import jpa1.entities.Pupil;
import jpa1.entities.Teacher;


public class JPA1 {
    public JPA1() {
    }
    
    public static void main(String[] args) throws Exception {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("JPA1PU");
        EntityManager em = emf.createEntityManager();
        
        em.getTransaction().begin();

        Address huberAddress = new Address("Linz", "4020", "Garnisonstraße 2");
        Pupil p1 = new Pupil("Hannes", "Huber", huberAddress, "it2025");
        huberAddress.getPersons().add(p1);

        //em.persist(huberAddress);


        em.persist(p1);

        Person p2 = new Person("Gerhard", "Berger", null);
        em.persist(p2);

        Teacher t1 = new Teacher("Hannes", "Androsch", null, 5000, "abc");
        em.persist(t1);

        em.getTransaction().commit();

        em.getTransaction().begin();

        var query = em.createQuery("SELECT p FROM Pupil p", Pupil.class);
        List<Pupil> pupils = query.getResultList();
        for(Pupil p : pupils) {
            System.out.println(p.getLastName());
        }

        var personQuery = em.createQuery("SELECT p FROM Person p", Person.class);
        List<Person> personList = personQuery.getResultList();
        for(Person p : personList) {
            System.out.println(p.getLastName());
            System.out.println(p.getClass());

            if(p instanceof Teacher) {
                System.out.println(((Teacher) p).getSalary());
            }
        }

        em.createQuery("SELECT p FROM Person p WHERE p.lastName='Huber'").getResultList();

        em.getTransaction().commit();

    }
}
