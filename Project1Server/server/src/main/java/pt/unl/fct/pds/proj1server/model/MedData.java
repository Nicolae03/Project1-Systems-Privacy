package pt.unl.fct.pds.proj1server.model;

import jakarta.persistence.*;

@Entity
@Table(name = "med_data")
public class MedData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int age;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String gender;

    @Column(name = "postal_code", nullable = false)   
    private String postalCode;

    @Column(nullable = false)
    private String diagnosis;

    public MedData() {}

    public MedData(Long id,
                   String name,
                   int age,
                   String address,
                   String email,
                   String gender,
                   String postalCode,
                   String diagnosis) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.address = address;
        this.email = email;
        this.gender = gender;
        this.postalCode = postalCode;
        this.diagnosis = diagnosis;
    }

    // Getters
    public Long getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getAddress() { return address; }
    public String getEmail() { return email; }
    public String getGender() { return gender; }
    public String getPostalCode() { return postalCode; }
    public String getDiagnosis() { return diagnosis; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setAge(int age) { this.age = age; }
    public void setAddress(String address) { this.address = address; }       
    public void setEmail(String email) { this.email = email; }
    public void setGender(String gender) { this.gender = gender; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; } 
}
