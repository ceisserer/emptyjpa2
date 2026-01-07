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

        Pupil h2 = new Pupil("Herbert", "Huber", huberAddress, "123456");        
        huberAddress.getPersons().add(h2);

        // Beispiel für Cascade - ohne Cascade müssen sämtliche Entitäten, die beim Persistieren von einer Entität referenziert werden, 
        // ebenfalls persistiert werden bzw. bzw. sich im Status "managed befinden"
        // über die Cascade-Option bei der Beziehungs-Annotation kann man diesen Schritt automatisieren
        // d.h. wird die "Haupt"-Entität persistiert, so wird diese Operation automatisch auch für die referenzierte Entität ausgeführt
        // (siehe Person.address - @ManyToOne(cascade = CascadeType.PERSIST))
        // Operationen für die dies geschehen soll sind wählbar, oder ALL

        //em.persist(huberAddress);
        em.persist(p1);
        em.persist(h2);

        em.getTransaction().commit();


        em.getTransaction().begin();
        // mit detach kann ein objekt vom Status "managed" -> "transient" überführt werden -> Entity-Manager kümmert sich nicht mehr darum
        em.detach(h2);

        //h2 ist nun transient = wird nicht mehr vom EnityManager verwaltet -> keine Change-Detection -> Änderungen am Java-Objekt werden nicht mehr automatisch mit der DB synchronisiert
        h2.setFirstName("Neuer Vorname");
        em.getTransaction().commit();


        em.getTransaction().begin();
            // mit merge kann eine transiente Entität (die aber schon in der Datenbank existiert!) wieder in den managed Status überführt werden.
            h2 = em.merge(h2);
            // da h2 nun wieder verwaltet ist -> change detection -> Änderung von vorhin wird gespeichert
        em.getTransaction().commit();


        em.getTransaction().begin();

        // Refresh lädt die Werte einer Entität aus der DB und überschreibt die Werte, die aktuell im Speicher stehen:
        
        h2.setFirstName("Falscher Vorname"); //Änderung nur im Speicher, da noch kein commit erfolgt ist, steht in der DB noch der ursprüngliche Wert
        em.refresh(h2); // Objekt im Speicher wird mit den Werten aus der Datenbank "refreshed"
        System.out.println("aktueller vorname: "+h2.getFirstName());

        em.getTransaction().commit();


        em.getTransaction().begin();
        // vorsicht bei CascadeType.REMOVE -> FK-Constraints können verletzt werden.
        em.remove(h2);

        em.getTransaction().commit();;
        em.getTransaction().begin();

        Address a3 = new Address("Leonding", "4060", "Larnhauserweg 12");
        Person p2 = new Person("Gerhard", "Berger", a3);
        a3.getPersons().add(p2);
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

        // Es können nicht nur Entitäten mittels Query geladen werden, auch Eigenschaften von Entitäten:
        List<String> cityList = em.createQuery("SELECT a.city FROM Address a", String.class).getResultList();


        // Navigation im Objektgraphen mittels .-Operator (wie bei Java/C# üblich)
        // eventuell notwendige JOINs (sowohl für Navigation im Objektgraph als auch aufgrund von Vererbung) werden automatisch von JPA generiert
        // select .. from Person p1_0 left join Pupil p1_1 on p1_0.id=p1_1.id left join Teacher p1_2 on p1_0.id=p1_2.id join Address a1_0 on a1_0.id=p1_0.address_id where a1_0.city='Linz'
        Person loadedPerson = em.createQuery("SELECT p FROM Person p WHERE p.address.city='Linz'", Person.class).getSingleResult();
        System.out.println(loadedPerson.getAddress().getCity());

        em.getTransaction().commit();

        em.clear();

        em.getTransaction().begin();

        // Vorsicht "Performance-Falle" / No. 1 Performanceproblem bei ORM-Mappern: 
        // Standardmäßig werden nur jene Entitäten geladen, die direkt in der Query angegeben werden + zusätzlich jene, 
        // die über Beziehungen referenziert werden und die bei der Beziehungs-Annotation fetch = FetchType.EAGER angegeben haben.
        // Wird auf Entitiäten, die über Beziehungen referenziert werden, später vom Java-Code aus zugegriffen, so werden diese einzeln nachgeladen.
        // Dies führt zum sogenannten "N + 1 Select"-Problem (1 select für die initiale Query, N selects für das Nachladen der über Beziehungen referenzierten Daten)
        // Generierte Queries:
        // 1. Haupt-Abfrage: select a1_0.id,a1_0.city,a1_0.num,a1_0.zipCode from Address a1_0
        // 2. N mal Nachladen der Personen jeder Adresse: select ... from Person p1_0 left join Pupil p1_1 on p1_0.id=p1_1.id left join Teacher p1_2 on p1_0.id=p1_2.id where p1_0.address_id=?
        List<Address> addressList = em.createQuery("SELECT a FROM Address a", Address.class).getResultList();
        for(Address a : addressList) {
            // Sobald auf die referenzierten Entitäten zugegriffen wird, werden diese im Hintergrund automatisch nachgeladen
             for(Person p : a.getPersons()) {
                 System.out.println(p.getLastName());
             }
        }

        em.clear();

        // Besser ist es, jene Entitäten die, von denen man weiß, dass auf sie später zugegriffen wird, mittels "join fetch" im Rahmen der ersten Query gleich mit-zu-laden
        // Generierte Query:
        // select a ... from Address a1_0 join Person p1_0 on a1_0.id=p1_0.address_id left join Pupil p1_1 on p1_0.id=p1_1.id left join Teacher p1_2 on p1_0.id=p1_2.id
        List<Address> addressList2 = em.createQuery("SELECT a FROM Address a JOIN FETCH a.persons", Address.class).getResultList();
        for(Address a : addressList2) {
            // Personen wurden bereits mittels JOIN durch die erste Query geladen, kein nachladen notwendig
             for(Person p : a.getPersons()) {
                 System.out.println(p.getLastName());
             }
        }

        // Query mittels Parameter
        // Werden Filter einfach mittels String-Operationen (+) in den Query-String integriert, kann es zu SQL-Injection-Attacken kommen!
        // Beispiel: Abfrage über WebInterface, Personen einer Stadt, aber keinesfalls alle Datensätze
         String city = "Linz' OR 1=1"; // String city wird per URL übergeben, Angreifer beendet die Selektion auf city vorzeitig und erweitert sie um OR 1=1
         // Generierte Query: where a1_0.city='Linz' or 1=1 -> Alle Personen, egal von welcher Stadt
         System.out.println(em.createQuery("SELECT p FROM Person p WHERE p.address.city='"+city+"'", Person.class)
             .getResultList().size());

        // Bessere Lösung: Parameter
        // Dabei werden veränderliche Werte der Query (z.B. Werte für die Selektion, aber auch Werte für Insert/Update etc) als separate Parameter übergeben,
        // anstatt direkt im Querystring. Das DBMS / der Datenbanktreiber weiß dann, dass es sich nur um Werte handelt und wird niemals versuchen, ev. enthaltenes SQL zu interpretieren.



        // Positional Parameters werden über deren Position (eine Zahl) referenziert
         System.out.println(em.createQuery("SELECT p FROM Person p WHERE p.address.city=?1", Person.class)
             .setParameter(1, city)
             .getResultList().size());
    
         System.out.println(em.createQuery("SELECT p FROM Person p WHERE p.address.city=:cityName", Person.class)
             .setParameter("cityName", city)
             .getResultList().size());
        
        em.createNamedQuery("Person.findByLastName")
            .setParameter("lastName", "Berger").getResultList();

        
        em.createQuery("SELECT a FROM Address a WHERE size(a.persons) > 1").getResultList();
        em.createQuery("SELECT p FROM Person p WHERE p.address=:address")
                                        .setParameter("address", huberAddress).getResultList();

        em.createQuery("SELECT a FROM Address a WHERE :person MEMBER OF a.persons")
            .setParameter("person", p1)
            .getResultList();

        em.createQuery("SELECT a FROM Address a WHERE a.coord.xCoord > 1000")
            .getResultList();
        

        //huberAddress.getPersons().size();


    }
}
