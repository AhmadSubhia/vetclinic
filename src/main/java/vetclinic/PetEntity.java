
package vetclinic;

import jakarta.persistence.*;

@Entity
@Table(name = "pet")
public class PetEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pet_id")
    private int petId;

    @Column(name = "pet_name")
    private String petName;

    @Column(name = "species_id")
    private int speciesId;

    public PetEntity() {
    }

    public int getPetId() {
        return petId;
    }

    public String getPetName() {
        return petName;
    }

    public int getSpeciesId() {
        return speciesId;
    }
}
