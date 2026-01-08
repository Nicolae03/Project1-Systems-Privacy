package pt.unl.fct.pds.proj1server.model;

import jakarta.persistence.*;

@Entity
@Table(name = "med_data_anon")
public class MedDataAnon {

    @Id
    private Long id; 

    @Column(name = "age_band", nullable = false)
    private String ageBand;

    @Column(name = "gender_gen", nullable = false)
    private String genderGen;

    @Column(name = "postal_prefix", nullable = false)
    private String postalPrefix;

    @Column(name = "diagnosis", nullable = false)
    private String diagnosis;

    @Column(name = "suppressed", nullable = false)
    private boolean suppressed;

    public MedDataAnon() {}

    // Getters / Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAgeBand() { return ageBand; }
    public void setAgeBand(String ageBand) { this.ageBand = ageBand; }

    public String getGenderGen() { return genderGen; }
    public void setGenderGen(String genderGen) { this.genderGen = genderGen; }

    public String getPostalPrefix() { return postalPrefix; }
    public void setPostalPrefix(String postalPrefix) { this.postalPrefix = postalPrefix; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public boolean isSuppressed() { return suppressed; }
    public void setSuppressed(boolean suppressed) { this.suppressed = suppressed; }
}
