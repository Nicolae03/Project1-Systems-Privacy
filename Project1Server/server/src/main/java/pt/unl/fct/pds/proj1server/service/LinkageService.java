package pt.unl.fct.pds.proj1server.service;

import org.springframework.stereotype.Service;
import pt.unl.fct.pds.proj1server.repository.WorkDataRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LinkageService {

    private final WorkDataRepository workRepo;

    public LinkageService(WorkDataRepository workRepo) {
        this.workRepo = workRepo;
    }

    /*** Run linkage attack. 
    
       @param prefixLen
       @param sampleSize 
       @param useAnon 
       @return 
     */
    public Map<String, Object> runLinkage(int prefixLen, int sampleSize, boolean useAnon) {
        List<Object[]> rows = useAnon
            ? workRepo.findUniqueUniqueMatchesAnon(prefixLen)
            : workRepo.findUniqueUniqueMatches(prefixLen);


        int totalMatches = rows.size();
        int n = Math.min(sampleSize, totalMatches);

        var sample = rows.subList(0, n).stream().map(r -> {
            Map<String, Object> m = new HashMap<>();
            m.put("medId", ((Number) r[0]).longValue());
            m.put("workId", ((Number) r[1]).longValue());
            m.put("gender", r[2] != null ? r[2].toString() : null);
            m.put("postalPrefix", r[3] != null ? r[3].toString() : null);
            return m;
        }).toList();

        Map<String, Object> result = new HashMap<>();
        result.put("prefixLen", prefixLen);
        result.put("matches", totalMatches);
        result.put("sample", sample);
        result.put("usedAnon", useAnon);
        return result;
    }
}
