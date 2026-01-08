package pt.unl.fct.pds.proj1server.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pt.unl.fct.pds.proj1server.controller.dto.*;

import java.security.SecureRandom;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class DifferentialPrivacyService {

    private final JdbcTemplate jdbc;
    private final AtomicReference<Double> remainingBudget;
    private final double epsilon;
    private final SecureRandom rng = new SecureRandom();

    public DifferentialPrivacyService(JdbcTemplate jdbc, AtomicReference<Double> remainingBudget, double epsilon) {
        this.jdbc = jdbc;
        this.remainingBudget = remainingBudget;
        this.epsilon = epsilon;
    }

 

    public Map<String, Object> getBudget() {
        Map<String, Object> m = new HashMap<>();
        m.put("epsilonPerQuery", epsilon);
        m.put("budgetRemaining", remainingBudget.get());
        return m;
    }

    public DPResponse dpCount(DPCountRequest req) {
        String table = tableName(req.table());
        Clause c = whereClause(req.filters());

    
        double sensitivity = 1.0;
        double eps = consumeOrThrow();

        long exact = jdbc.queryForObject(
                "SELECT COUNT(*) FROM " + table + c.sql(), Long.class, c.params().toArray());

        double noisy = exact + laplace(scale(sensitivity, eps));

        return new DPResponse(
                Map.of("type", "count", "table", req.table(), "filters", nullSafe(req.filters())),
                noisy,
                sensitivity,
                eps,
                remainingBudget.get()
        );
    }

    public DPResponse dpAverage(DPAverageRequest req) {
        String table = tableName(req.table());
        Clause c = whereClause(req.filters());
        String col = sanitizeIdentifier(req.column());


        Long n = jdbc.queryForObject(
                "SELECT COUNT(*) FROM " + table + c.sql(), Long.class, c.params().toArray());
        if (n == null || n == 0) {
            throw new ResponseStatusException(NOT_FOUND, "Sem dados para calcular a média com os filtros dados.");
        }


        double L = req.lowerBound();
        double U = req.upperBound();
        if (U <= L) throw new ResponseStatusException(NOT_FOUND, "upperBound deve ser > lowerBound");


        Double exact = jdbc.queryForObject(
                "SELECT AVG(LEAST(GREATEST(" + col + ", ?), ?)) FROM " + table + c.sql(),
                Double.class, mergeParams(List.of(L, U), c.params()).toArray());

        // Sensitivity: (U - L) / n
        double sensitivity = (U - L) / (double) n;
        double eps = consumeOrThrow();
        double noisy = exact + laplace(scale(sensitivity, eps));

        return new DPResponse(
                Map.of("type", "average", "table", req.table(), "column", req.column(),
                        "filters", nullSafe(req.filters()), "lowerBound", L, "upperBound", U, "n", n),
                noisy,
                sensitivity,
                eps,
                remainingBudget.get()
        );
    }

    public DPHistogramResponse dpHistogram(DPHistogramRequest req) {
        String table = tableName(req.table());
        Clause c = whereClause(req.filters());
        String groupBy = sanitizeIdentifier(req.groupBy());

        // Exact grouped counts
        String sql = "SELECT " + groupBy + " AS grp, COUNT(*) AS cnt FROM " + table + c.sql() +
                " GROUP BY " + groupBy + " ORDER BY " + groupBy;

        List<Map<String, Object>> rows = jdbc.queryForList(sql, c.params().toArray());
        if (rows.isEmpty()) {
            throw new ResponseStatusException(NOT_FOUND, "Sem dados para os filtros/groupBy dados.");
        }

        double sensitivity = 1.0;
        double eps = consumeOrThrow();
        double sc = scale(sensitivity, eps);

        List<DPHistogramResponse.Bin> bins = new ArrayList<>();
        for (Map<String, Object> r : rows) {
            Object key = r.get("grp");
            long exact = ((Number) r.get("cnt")).longValue();
            double noisy = exact + laplace(sc);
            long clipped = Math.max(0L, Math.round(noisy));
            bins.add(new DPHistogramResponse.Bin(key, exact, clipped));
        }

        return new DPHistogramResponse(
                Map.of("type", "histogram", "table", req.table(), "groupBy", req.groupBy(),
                        "filters", nullSafe(req.filters())),
                bins,
                sensitivity,
                eps,
                remainingBudget.get()
        );
    }

  

    private String tableName(String t) {
        return switch (t) {
            case "med" -> "med_data";
            case "work" -> "work_data";
            case "anon" -> "med_data_anon";
            default -> throw new ResponseStatusException(NOT_FOUND, "Tabela inválida: " + t);
        };
    }

    private static String sanitizeIdentifier(String id) {
        if (id == null || !id.matches("[a-zA-Z0-9_]+")) {
            throw new ResponseStatusException(NOT_FOUND, "Identificador inválido: " + id);
        }
        return id;
    }

    private Clause whereClause(Map<String, String> filters) {
        if (filters == null || filters.isEmpty()) return new Clause("", List.of());

        StringBuilder sb = new StringBuilder(" WHERE ");
        List<Object> params = new ArrayList<>();
        int i = 0;
        for (var e : filters.entrySet()) {
            if (i++ > 0) sb.append(" AND ");
            String col = sanitizeIdentifier(e.getKey());
            sb.append("LOWER(").append(col).append(") = LOWER(?)");
            params.add(e.getValue());
        }
        return new Clause(sb.toString(), params);
    }

    private double consumeOrThrow() {
        double cur = remainingBudget.get();
        if (cur < epsilon) {
        
            throw new ResponseStatusException(NOT_FOUND, "Sem budget de privacidade suficiente.");
        }
        remainingBudget.set(cur - epsilon);
        return epsilon;
    }

    private static double scale(double sensitivity, double epsilon) {
        return sensitivity / epsilon;
    }

    private double laplace(double b) {
        // Laplace(0, b)
        double u = rng.nextDouble() - 0.5; // (-0.5, 0.5)
        return -b * Math.signum(u) * Math.log(1 - 2 * Math.abs(u));
    }

    private static Map<String, Object> nullSafe(Map<String, String> m) {
        return m == null ? Map.of() : new HashMap<>(m);
    }

    private static List<Object> mergeParams(List<Object> head, List<Object> tail) {
        List<Object> out = new ArrayList<>(head);
        out.addAll(tail);
        return out;
    }

    private record Clause(String sql, List<Object> params) {}


    

    public Map<String, Object> resetBudget(double to) {
        remainingBudget.set(to);
        return getBudget();
    }

}
