package com.internship.tool.controller;

import com.internship.tool.dto.FineRequest;
import com.internship.tool.dto.StatsResponse;
import com.internship.tool.entity.RegulatoryFine;
import com.internship.tool.service.FineService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/fines")
public class FineController {
    private final FineService fineService;

    public FineController(FineService fineService) {
        this.fineService = fineService;
    }

    @GetMapping("/all")
    public Page<RegulatoryFine> all(Pageable pageable) {
        return fineService.list(pageable);
    }

    @GetMapping("/search")
    public Page<RegulatoryFine> search(@RequestParam(required = false) String q, @RequestParam(required = false) String status, Pageable pageable) {
        return fineService.search(q, status, pageable);
    }

    @GetMapping("/{id}")
    public RegulatoryFine get(@PathVariable Long id) {
        return fineService.get(id);
    }

    @PostMapping("/create")
    public ResponseEntity<RegulatoryFine> create(@Valid @RequestBody FineRequest request, Principal principal) {
        return ResponseEntity.status(201).body(fineService.create(request, principal));
    }

    @PutMapping("/{id}")
    public RegulatoryFine update(@PathVariable Long id, @Valid @RequestBody FineRequest request, Principal principal) {
        return fineService.update(id, request, principal);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Principal principal) {
        fineService.delete(id, principal);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stats")
    public StatsResponse stats() {
        return fineService.stats();
    }

    @GetMapping("/export")
    public ResponseEntity<String> export() {
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=regulatory-fines.csv")
            .contentType(MediaType.parseMediaType("text/csv"))
            .body(fineService.csv());
    }

    @PostMapping("/{id}/generate-report")
    public Map<String, Object> report(@PathVariable Long id) {
        return fineService.report(id);
    }

    @PostMapping("/{id}/analysis")
    public Map<String, Object> analysis(@PathVariable Long id) {
        return fineService.analysis(id);
    }
}
