package pt.unl.fct.pds.proj1server.controller.dto;

import java.util.Map;

public record DPResponse(
        Map<String, Object> attributes, 
        Double noisedResponse,          
        Double sensitivity,             
        Double epsilonUsed,             
        Double budgetRemaining          
) {}
