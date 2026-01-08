package pt.unl.fct.pds.proj1server.controller.dto;

import java.util.List;
import java.util.Map;

public record DPHistogramResponse(
        Map<String, Object> attributes,
        List<Bin> bins,            
        Double sensitivity,
        Double epsilonUsed,
        Double budgetRemaining
) {
    public static record Bin(Object key, long exact, long noised) {}
}
