package pt.unl.fct.pds.proj1server.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.unl.fct.pds.proj1server.model.MedData;
import pt.unl.fct.pds.proj1server.model.MedDataAnon;
import pt.unl.fct.pds.proj1server.repository.MedDataAnonRepository;
import pt.unl.fct.pds.proj1server.repository.MedDataRepository;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class KAnonymityService {

  private final MedDataRepository medRepo;
  private final MedDataAnonRepository anonRepo;

  public KAnonymityService(MedDataRepository medRepo, MedDataAnonRepository anonRepo) {
    this.medRepo = medRepo;
    this.anonRepo = anonRepo;
  }

  @Value("${privacy.k:5}")                      private int k;
  @Value("${privacy.postal.initial-prefix:3}")  private int initPostalPrefix;
  @Value("${privacy.postal.min-prefix:1}")      private int minPostalPrefix;
  @Value("${privacy.age.initial-band:10}")      private int initAgeBand;
  @Value("${privacy.age.max-band:40}")          private int maxAgeBand;
  @Value("${privacy.max-iterations:6}")         private int maxIterations;
  @Value("${privacy.suppress-on-limit:true}")   private boolean suppressOnLimit;

  public static final class Summary {
    private final int k, iterations, total, suppressed, eqClasses, minClassSize, maxClassSize;
    public Summary(int k, int iterations, int total, int suppressed,
                   int eqClasses, int minClassSize, int maxClassSize) {
      this.k = k; this.iterations = iterations; this.total = total; this.suppressed = suppressed;
      this.eqClasses = eqClasses; this.minClassSize = minClassSize; this.maxClassSize = maxClassSize;
    }
    public int k() { return k; }
    public int iterations() { return iterations; }
    public int total() { return total; }
    public int suppressed() { return suppressed; }
    public int eqClasses() { return eqClasses; }
    public int minClassSize() { return minClassSize; }
    public int maxClassSize() { return maxClassSize; }
  }

  

  private String genPostal(String postal, int keepPrefix) {
    if (postal == null) return "*";
    int n = Math.min(Math.max(keepPrefix, 0), postal.length());
    String head = postal.substring(0, n);
    int mask = Math.max(0, postal.length() - n);
    return head + "*".repeat(mask);
  }

  private String genAgeBand(Integer age, int band) {
    if (age == null) return "*";
    if (band <= 1) return age.toString();
    int lo = Math.floorDiv(age, band) * band;
    int hi = lo + band - 1;
    return lo + "-" + hi;
  }

  private String genGender(String g, boolean collapse) {
    if (g == null) return "*";
    return collapse ? "*" : g;
  }



  @Transactional
  public Summary run(Integer kParam,
                     Integer postalPrefixParam,
                     Integer ageBandParam,
                     Boolean collapseGenderParam) {

    if (kParam != null) this.k = kParam;
    int postalPrefix   = (postalPrefixParam   != null ? postalPrefixParam   : initPostalPrefix);
    int ageBand        = (ageBandParam        != null ? ageBandParam        : initAgeBand);
    boolean collapseGender = (collapseGenderParam != null ? collapseGenderParam : false);

    anonRepo.deleteAll();

    List<MedData> all = medRepo.findAll();
    int iterations = 0;

    while (iterations < maxIterations) {
      iterations++;

      Map<Long, MedDataAnon> current = new HashMap<>();
      for (MedData m : all) {
        MedDataAnon a = new MedDataAnon();
        a.setId(m.getId());
        a.setPostalPrefix(genPostal(m.getPostalCode(), postalPrefix));
        a.setAgeBand(genAgeBand(m.getAge(), ageBand));
        a.setGenderGen(genGender(m.getGender(), collapseGender));
        a.setDiagnosis(m.getDiagnosis());
        a.setSuppressed(false);
        current.put(m.getId(), a);
      }

    
      Map<String, List<MedDataAnon>> groups = current.values().stream()
          .collect(Collectors.groupingBy(a ->
              a.getPostalPrefix() + "|" + a.getAgeBand() + "|" + a.getGenderGen()));

      int minSize = groups.values().stream().mapToInt(List::size).min().orElse(0);
      int maxSize = groups.values().stream().mapToInt(List::size).max().orElse(0);


      if (minSize >= k) {
        anonRepo.saveAll(current.values());
        return new Summary(
            this.k, iterations, current.size(), 0,
            groups.size(), minSize, maxSize
        );
      }

  
      boolean changed = false;
      if (postalPrefix > minPostalPrefix) {
        postalPrefix--;
        changed = true;
      } else if (ageBand < maxAgeBand) {
        ageBand = Math.min(maxAgeBand, Math.max(2, ageBand * 2)); 
        changed = true;
      } else if (!collapseGender) {
        collapseGender = true;
        changed = true;
      }

     
      if (!changed) {
        if (!suppressOnLimit) {
          anonRepo.saveAll(current.values());
          return new Summary(this.k, iterations, current.size(), 0,
              groups.size(), minSize, maxSize);
        }

  
        List<MedDataAnon> out = new ArrayList<>();
        for (List<MedDataAnon> g : groups.values()) {
          if (g.size() < k) {
            for (MedDataAnon a : g) { a.setSuppressed(true); out.add(a); }
          } else {
            out.addAll(g);
          }
        }
        anonRepo.saveAll(out);

        int suppressed = (int) out.stream().filter(MedDataAnon::isSuppressed).count();


        List<MedDataAnon> notSuppressed = out.stream()
            .filter(a -> !a.isSuppressed())
            .toList();

        Map<String, List<MedDataAnon>> groupsAfter = notSuppressed.stream()
            .collect(Collectors.groupingBy(a ->
                a.getPostalPrefix() + "|" + a.getAgeBand() + "|" + a.getGenderGen()));

        int eqClassesAfter = groupsAfter.size();
        int minAfter = groupsAfter.values().stream().mapToInt(List::size).min().orElse(0);
        int maxAfter = groupsAfter.values().stream().mapToInt(List::size).max().orElse(0);

        return new Summary(
            this.k, iterations, out.size(), suppressed,
            eqClassesAfter, minAfter, maxAfter
        );
      }
    }

    return new Summary(this.k, iterations, 0, 0, 0, 0, 0);
  }


  public List<Map<String, Object>> preview(int limit) {
    return anonRepo.findAll().stream()
        .filter(a -> !a.isSuppressed())
        .limit(limit)
        .map(a -> {
            Map<String, Object> row = new HashMap<>();
            row.put("id", a.getId());
            row.put("age_band", a.getAgeBand());
            row.put("gender_gen", a.getGenderGen());
            row.put("postal_prefix", a.getPostalPrefix());
            row.put("diagnosis", a.getDiagnosis());
            return row;
        })
        .collect(Collectors.toList());
  }


}
