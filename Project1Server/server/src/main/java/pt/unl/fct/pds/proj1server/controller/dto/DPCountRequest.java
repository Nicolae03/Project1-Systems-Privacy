package pt.unl.fct.pds.proj1server.controller.dto;

import java.util.Map;

public record DPCountRequest(
        String table,              
        Map<String, String> filters 
) {}
