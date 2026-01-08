package pt.unl.fct.pds.proj1server.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import pt.unl.fct.pds.proj1server.service.LinkageService;

import java.util.Map;

@RestController
@RequestMapping("/api/linkage")
public class LinkageController {

    private final LinkageService linkageService;

    @Autowired
    public LinkageController(LinkageService linkageService) {
        this.linkageService = linkageService;
    }


    @PostMapping("/run")
    public Map<String, Object> runLinkage(
            @RequestParam(name = "prefix", defaultValue = "3") int prefix,
            @RequestParam(name = "sample", defaultValue = "10") int sample,
            @RequestParam(name = "useAnon", defaultValue = "false") boolean useAnon) {

        if (prefix < 1 || prefix > 10)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "prefix deve estar entre 1 e 10");

        if (sample < 0 || sample > 1000)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "sample deve estar entre 0 e 1000");

        return linkageService.runLinkage(prefix, sample, useAnon);
    }
}
