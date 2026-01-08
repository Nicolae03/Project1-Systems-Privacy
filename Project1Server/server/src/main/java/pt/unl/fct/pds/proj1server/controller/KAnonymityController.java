package pt.unl.fct.pds.proj1server.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.*;
import org.springframework.http.MediaType;
import pt.unl.fct.pds.proj1server.service.KAnonymityService;
import pt.unl.fct.pds.proj1server.repository.MedDataAnonRepository;
import pt.unl.fct.pds.proj1server.model.MedDataAnon;
import pt.unl.fct.pds.proj1server.controller.dto.MedAnonRow;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/kanon")
public class KAnonymityController {

  private final KAnonymityService service;
  private final MedDataAnonRepository anonRepo;

  public KAnonymityController(KAnonymityService service, MedDataAnonRepository anonRepo) {
    this.service = service;
    this.anonRepo = anonRepo;
  }

 
  public static final class RunResponse {
    public final int k, iterations, total, suppressed, eqClasses, minClassSize, maxClassSize;
    public RunResponse(int k, int iterations, int total, int suppressed,
                       int eqClasses, int minClassSize, int maxClassSize) {
      this.k = k; this.iterations = iterations; this.total = total; this.suppressed = suppressed;
      this.eqClasses = eqClasses; this.minClassSize = minClassSize; this.maxClassSize = maxClassSize;
    }
  }

  @PostMapping("/run")
  public RunResponse run(
      @RequestParam(required = false) Integer k,
      @RequestParam(required = false, name = "postalPrefix") Integer postalPrefix,
      @RequestParam(required = false, name = "ageBand") Integer ageBand,
      @RequestParam(required = false, name = "collapseGender") Boolean collapseGender
  ) {
    var s = service.run(k, postalPrefix, ageBand, collapseGender);
    return new RunResponse(s.k(), s.iterations(), s.total(), s.suppressed(),
        s.eqClasses(), s.minClassSize(), s.maxClassSize());
  }

  /** Retorna tabela com 10 linhas */
  @GetMapping("/preview")
  public List<Map<String, Object>> preview(@RequestParam(defaultValue = "10") int limit) {
    return service.preview(limit);
  }

  /** Retorna tabela completa  */
  @GetMapping("/table")
  public Page<MedAnonRow> table(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size,
      @RequestParam(defaultValue = "false") boolean includeSuppressed,
      @RequestParam(defaultValue = "postal_prefix,age_band,gender_gen,id") String sort
  ) {

    Sort s = Sort.unsorted();
    for (String f : sort.split(",")) {
      String ff = f.trim();
      if (!ff.isEmpty()) s = s.and(Sort.by(ff));
    }
    Pageable pr = PageRequest.of(page, size, s);

    Page<MedDataAnon> pageData = includeSuppressed
        ? anonRepo.findAll(pr)
        : anonRepo.findBySuppressedFalse(pr);

    List<MedAnonRow> rows = pageData.getContent().stream()
        .map(a -> new MedAnonRow(
            a.getId(),
            a.getAgeBand(),
            a.getGenderGen(),
            a.getPostalPrefix(),
            a.getDiagnosis(),
            a.isSuppressed()))
        .collect(Collectors.toList());

    return new PageImpl<>(rows, pr, pageData.getTotalElements());
  }

  /** Exporta registos em CSV  */
  @GetMapping(value = "/export.csv", produces = MediaType.TEXT_PLAIN_VALUE)
  public byte[] exportCsv(
      @RequestParam(defaultValue = "false") boolean includeSuppressed
  ) {
    List<MedDataAnon> data = includeSuppressed
        ? anonRepo.findAll()
        : anonRepo.findAll().stream().filter(a -> !a.isSuppressed()).toList();

    StringBuilder sb = new StringBuilder();
    sb.append("id,age_band,gender_gen,postal_prefix,diagnosis,suppressed\n");
    for (MedDataAnon a : data) {
      sb.append(a.getId()).append(',')
        .append(a.getAgeBand()).append(',')
        .append(a.getGenderGen()).append(',')
        .append(a.getPostalPrefix()).append(',')
        .append(a.getDiagnosis().replace(",", " ")).append(',')
        .append(a.isSuppressed()).append('\n');
    }
    return sb.toString().getBytes(StandardCharsets.UTF_8);
  }
}
