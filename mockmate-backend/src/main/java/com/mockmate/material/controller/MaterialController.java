package com.mockmate.material.controller;

import com.mockmate.material.dto.MaterialDetailResponse;
import com.mockmate.material.dto.MaterialResponse;
import com.mockmate.material.service.MaterialService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/materials")
@RequiredArgsConstructor
public class MaterialController {

    private final MaterialService materialService;

    @PostMapping("/upload")
    public ResponseEntity<MaterialResponse> uploadMaterial(
            @RequestParam("type") String type,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(materialService.uploadMaterial(type, file));
    }

    @GetMapping
    public ResponseEntity<List<MaterialResponse>> listMaterials(@RequestParam(required = false) String type) {
        return ResponseEntity.ok(materialService.listMaterials(type));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MaterialDetailResponse> getMaterialDetail(@PathVariable Long id) {
        return ResponseEntity.ok(materialService.getMaterialDetail(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMaterial(@PathVariable Long id) {
        materialService.deleteMaterial(id);
        return ResponseEntity.noContent().build();
    }
}
