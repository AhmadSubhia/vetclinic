package vetclinic;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PetJpa {

    public static void main(String[] args) {

        Map<String, Object> properties = new HashMap<>();
        properties.put("jakarta.persistence.jdbc.user", requiredEnvironmentVariable("VETCLINIC_DB_USER"));
        properties.put("jakarta.persistence.jdbc.password", requiredEnvironmentVariable("VETCLINIC_DB_PASSWORD"));

        EntityManagerFactory emf =
                Persistence.createEntityManagerFactory("vetclinic-unit", properties);

        EntityManager em = emf.createEntityManager();

        List<PetEntity> pets = em.createQuery(
                "SELECT p FROM PetEntity p", PetEntity.class
        ).getResultList();

        for (PetEntity pet : pets) {
            System.out.println(
                    pet.getPetId() + " | " +
                            pet.getPetName() + " | " +
                            pet.getSpeciesId()
            );
        }

        em.close();
        emf.close();
    }

    private static String requiredEnvironmentVariable(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Set the " + name + " environment variable before running this application.");
        }
        return value;
    }
}
