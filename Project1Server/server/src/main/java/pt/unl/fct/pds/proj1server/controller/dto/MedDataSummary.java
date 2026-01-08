package pt.unl.fct.pds.proj1server.dto;

import pt.unl.fct.pds.proj1server.model.MedData;

public record MedDataSummary(Long id, String name, Integer age, String gender) {
    public static MedDataSummary from(MedData m) {
        return new MedDataSummary(m.getId(), m.getName(), m.getAge(), m.getGender());
    }
}
