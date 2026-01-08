package pt.unl.fct.pds.proj1server.controller;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import pt.unl.fct.pds.proj1server.service.DifferentialPrivacyService;
import pt.unl.fct.pds.proj1server.controller.dto.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dp")
public class DifferentialPrivacyController {

    private final DifferentialPrivacyService dp;

    public DifferentialPrivacyController(DifferentialPrivacyService dp, JdbcTemplate jdbcTemplate) {
        this.dp = dp;
    }

 

    @GetMapping("/budget")
    public Map<String, Object> getBudget() {
        return dp.getBudget();
    }

    @PostMapping("/budget/reset")
    public Map<String, Object> resetBudget(
            @RequestParam(name = "to", defaultValue = "5.0") double to) {
        return dp.resetBudget(to);
    }


    @PostMapping("/count")
    public DPResponse count(@RequestBody DPCountRequest req) {
        validateTable(req.table());
        return dp.dpCount(req);
    }



    @PostMapping("/avg")
    public DPResponse average(@RequestBody DPAverageRequest req) {
        validateTable(req.table());
        if (req.column() == null || req.lowerBound() == null || req.upperBound() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "average: é obrigatório indicar column, lowerBound e upperBound");
        }
        return dp.dpAverage(req);
    }

  

    @PostMapping("/hist")
    public DPHistogramResponse histogram(@RequestBody DPHistogramRequest req) {
        validateTable(req.table());
        if (req.groupBy() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "hist: groupBy é obrigatório");
        }
        return dp.dpHistogram(req);
    }


    private void validateTable(String t) {
        if (t == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "table é obrigatório");

        switch (t) {
            case "med", "work", "anon" -> {}
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "table deve ser um de: med | work | anon");
        }
    }
}
