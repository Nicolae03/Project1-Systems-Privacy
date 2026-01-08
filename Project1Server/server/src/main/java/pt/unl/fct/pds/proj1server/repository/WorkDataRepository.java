package pt.unl.fct.pds.proj1server.repository;

import pt.unl.fct.pds.proj1server.model.WorkData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkDataRepository extends JpaRepository<WorkData, Long> {

    long countByDepartment(String department);
    long countByGender(String gender);

   
    // LINKAGE ATTACK (pré k-anonymity)

    @Query(value = """
        SELECT m.id AS med_id, 
               w.id AS work_id, 
               m.gender AS gender, 
               SUBSTRING(m.postal_code FROM 1 FOR :pfx) AS pc_prefix
        FROM med_data m
        JOIN work_data w
          ON SUBSTRING(m.postal_code FROM 1 FOR :pfx) = SUBSTRING(w.postal_code FROM 1 FOR :pfx)
         AND LOWER(m.gender) = LOWER(w.gender)
        WHERE
          (SELECT COUNT(*) 
             FROM med_data m2
            WHERE SUBSTRING(m2.postal_code FROM 1 FOR :pfx) = SUBSTRING(m.postal_code FROM 1 FOR :pfx)
              AND LOWER(m2.gender) = LOWER(m.gender)) = 1
          AND
          (SELECT COUNT(*) 
             FROM work_data w2
            WHERE SUBSTRING(w2.postal_code FROM 1 FOR :pfx) = SUBSTRING(w.postal_code FROM 1 FOR :pfx)
              AND LOWER(w2.gender) = LOWER(w.gender)) = 1
        """, nativeQuery = true)
    List<Object[]> findUniqueUniqueMatches(@Param("pfx") int prefixLen);

    //LINKAGE ATTACK (pós k-anonymity)
  

    @Query(value = """
        SELECT m.id AS med_id, 
               w.id AS work_id, 
               w.gender AS gender,
               SUBSTRING(w.postal_code FROM 1 FOR :pfx) AS pc_prefix
        FROM med_data_anon m
        JOIN work_data w
          ON m.gender_gen = w.gender
         AND m.postal_prefix = SUBSTRING(w.postal_code FROM 1 FOR :pfx)
        WHERE
          (SELECT COUNT(*) 
             FROM med_data_anon m2
            WHERE m2.postal_prefix = m.postal_prefix
              AND m2.gender_gen = m.gender_gen) = 1
          AND
          (SELECT COUNT(*) 
             FROM work_data w2
            WHERE SUBSTRING(w2.postal_code FROM 1 FOR :pfx) = SUBSTRING(w.postal_code FROM 1 FOR :pfx)
              AND LOWER(w2.gender) = LOWER(w.gender)) = 1
        """, nativeQuery = true)
    List<Object[]> findUniqueUniqueMatchesAnon(@Param("pfx") int prefixLen);
}
