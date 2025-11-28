package com.javagrunt.service.pipeline.github;


import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@RestController
@RequestMapping("/api/installations")
public class CustomerInstallationController {

    private final CustomerInstallationRepository repo;

    public CustomerInstallationController(CustomerInstallationRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<CustomerInstallation> list() {
        return StreamSupport.stream(repo.findAll().spliterator(), false)
                .collect(Collectors.toList());
    }

    @PatchMapping("/{id}/activate")
    public void activate(@PathVariable String id) {
        repo.findById(id).ifPresent(inst -> {
            inst.setActive(true);
            repo.save(inst);
        });
    }

    @PatchMapping("/{id}/deactivate")
    public void deactivate(@PathVariable String id) {
        repo.findById(id).ifPresent(inst -> {
            inst.setActive(false);
            repo.save(inst);
        });
    }
}
