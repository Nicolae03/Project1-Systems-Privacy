package pt.unl.fct.pds.proj1server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pt.unl.fct.pds.proj1server.model.MedData;

import java.util.List;

@Repository
public interface MedDataRepository extends JpaRepository<MedData, Long> {

    // usado no linkage attack
    List<MedData> findByPostalCodeStartingWith(String prefix);

    // usadas no controller
    long countByGenderIgnoreCase(String gender);
    long countByDiagnosisIgnoreCase(String diagnosis);
    long countByAge(Integer age);

    // k-anonymity
    @Query(
      "SELECT m.postalCode, m.age, m.gender, COUNT(m) " +
      "FROM MedData m " +
      "GROUP BY m.postalCode, m.age, m.gender"
    )
    List<Object[]> countEquivalenceClasses();


    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query(
      "UPDATE MedData m " +
      "SET m.name = 'REDACTED', " +
      "    m.address = 'REDACTED', " +
      "    m.email = CONCAT('redacted+', m.id, '@example.invalid'), " +
      "    m.postalCode = CASE " +
      "        WHEN LENGTH(m.postalCode) >= 5 THEN SUBSTRING(m.postalCode, 1, 5) " +
      "        WHEN LENGTH(m.postalCode) >= 3 THEN CONCAT(SUBSTRING(m.postalCode, 1, 3), 'xx') " +
      "        ELSE m.postalCode " +
      "    END"
    )
    int bulkAnonymizeBasic();

 
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query(
      value =
      "UPDATE med_data " +
      "SET age = CASE " +
      "  WHEN age < 18 THEN 18 " +
      "  WHEN age > 90 THEN 90 " +
      "  ELSE age " +
      "END",
      nativeQuery = true
    )
    int bulkTopBottomCodeAge();
}
