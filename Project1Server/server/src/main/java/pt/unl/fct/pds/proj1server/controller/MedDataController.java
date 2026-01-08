package pt.unl.fct.pds.proj1server.controller;

import pt.unl.fct.pds.proj1server.model.MedData;
import pt.unl.fct.pds.proj1server.model.CountRequest;
import pt.unl.fct.pds.proj1server.model.CountResponse;
import pt.unl.fct.pds.proj1server.repository.MedDataRepository;
import pt.unl.fct.pds.proj1server.service.MedDataService;   

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/meddata")
public class MedDataController {

    @Autowired
    private MedDataRepository medDataRepository;

    @Autowired
    private MedDataService medDataService; 

    @GetMapping
    public List<MedData> getAllMedDatas() {
        return medDataRepository.findAll();
    }

    @GetMapping("/{id}")
    public MedData getMedDataById(@PathVariable Long id) {
        return medDataRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "MedData not found with id: " + id));
    }

    @PostMapping("/count")
    public CountResponse getMedDataCount(@RequestBody CountRequest req) {
        String attribute = req.getAttribute();
        String value = req.getValue();
        if (attribute == null || value == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "attribute e value são obrigatórios");
        }

        long count;
        switch (attribute.toLowerCase()) {
            case "gender" -> count = medDataRepository.countByGenderIgnoreCase(value);
            case "diagnosis" -> count = medDataRepository.countByDiagnosisIgnoreCase(value);
            case "age" -> {
                try {
                    Integer age = Integer.valueOf(value);
                    count = medDataRepository.countByAge(age);
                } catch (NumberFormatException e) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "age precisa de um número inteiro");
                }
            }
            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Atributo não suportado: " + attribute + " (use gender, diagnosis ou age)"
            );
        }

        return new CountResponse(attribute, (int) count);
    }

    
    @PostMapping("/anonymize/basic")
    public String anonymizeBasic() {
        int updated = medDataService.anonymizeAllBasic();
        return "Anonymized " + updated + " med_data records (basic pseudonymization).";
    }
}
