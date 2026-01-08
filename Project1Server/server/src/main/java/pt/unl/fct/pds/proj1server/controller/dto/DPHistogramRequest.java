package pt.unl.fct.pds.proj1server.controller.dto;

import java.util.Map;

public record DPHistogramRequest(
        String table,               
        String groupBy,             
        Map<String, String> filters 
) {}
