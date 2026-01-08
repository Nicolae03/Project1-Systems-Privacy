package pt.unl.fct.pds.proj1server.controller.dto;

public class MedAnonRow {
    public Long id;
    public String age_band;
    public String gender_gen;
    public String postal_prefix;
    public String diagnosis;
    public boolean suppressed;

    public MedAnonRow(Long id, String ageBand, String genderGen, String postalPrefix,
                      String diagnosis, boolean suppressed) {
        this.id = id;
        this.age_band = ageBand;
        this.gender_gen = genderGen;
        this.postal_prefix = postalPrefix;
        this.diagnosis = diagnosis;
        this.suppressed = suppressed;
    }
}
