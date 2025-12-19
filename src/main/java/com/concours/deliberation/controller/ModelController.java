package com.concours.deliberation.controller;

import com.concours.deliberation.model.ModelVersion;
import com.concours.deliberation.repository.ModelVersionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/models")
@CrossOrigin(origins = "*")
public class ModelController {
    @Autowired
    private ModelVersionRepository modelRepo;

    public ModelController(ModelVersionRepository modelRepo) {
        this.modelRepo = modelRepo;
    }

    @GetMapping
    public List<ModelVersion> list() {
        return modelRepo.findAll();
    }

    @PostMapping("/create-skeleton/{name}")
    public ResponseEntity<ModelVersion> createSkeleton(@PathVariable String name) {
        ModelVersion mv = ModelVersion.builder()
                .nom(name)
                .version("v1")
                .dateCreated(LocalDateTime.now())
                .status("CREATED")
                .precision(0.0)
                .parametres("{}")
                .build();
        return ResponseEntity.ok(modelRepo.save(mv));
    }
}

