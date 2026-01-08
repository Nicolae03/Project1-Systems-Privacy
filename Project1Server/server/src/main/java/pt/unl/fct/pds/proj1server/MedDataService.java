package pt.unl.fct.pds.proj1server.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.unl.fct.pds.proj1server.repository.MedDataRepository;

@Service
public class MedDataService {

    private final MedDataRepository medDataRepository;

    public MedDataService(MedDataRepository medDataRepository) {
        this.medDataRepository = medDataRepository;
    }

    /* de-identificação.*/
    @Transactional
    public int anonymizeAllBasic() {
        return medDataRepository.bulkAnonymizeBasic();
    }


    @Transactional
    public int topBottomCodeAge() {
        return medDataRepository.bulkTopBottomCodeAge();
    }
}
