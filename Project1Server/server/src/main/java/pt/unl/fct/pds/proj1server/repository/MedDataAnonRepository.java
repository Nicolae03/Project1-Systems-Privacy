package pt.unl.fct.pds.proj1server.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import pt.unl.fct.pds.proj1server.model.MedDataAnon;

public interface MedDataAnonRepository extends JpaRepository<MedDataAnon, Long> {
    Page<MedDataAnon> findBySuppressedFalse(Pageable pageable);
    Page<MedDataAnon> findBySuppressed(boolean suppressed, Pageable pageable);
}
