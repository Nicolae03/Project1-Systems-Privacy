package pt.unl.fct.pds.proj1server.controller.dto;

import java.util.Map;

public record DPAverageRequest(
        String table,               
        String column,              
        Double lowerBound,          
        Double upperBound,          
        Map<String, String> filters 
) {}
