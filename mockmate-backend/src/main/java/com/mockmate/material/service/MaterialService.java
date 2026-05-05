package com.mockmate.material.service;

import com.mockmate.material.dto.MaterialDetailResponse;
import com.mockmate.material.dto.MaterialResponse;
import com.mockmate.material.model.Material;
import com.mockmate.material.repository.MaterialRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MaterialService {

    private final MaterialRepository materialRepository;

    @Value("${mockmate.storage.path:./data}")
    private String storageBasePath;

    @Transactional
    public MaterialResponse uploadMaterial(String type, MultipartFile file) {
        if (!List.of("RESUME", "JD").contains(type.toUpperCase())) {
            throw new IllegalArgumentException("资料类型必须是 RESUME 或 JD");
        }

        String fileName = file.getOriginalFilename();
        String fileType = getFileExtension(fileName);
        String rawContent = extractText(file, fileType);

        String fileId = UUID.randomUUID().toString().substring(0, 8);

        Path dir = Paths.get(storageBasePath, "materials");
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw new RuntimeException("无法创建存储目录: " + e.getMessage());
        }

        Path rawPath = dir.resolve(fileId + ".txt");
        Path parsedPath = dir.resolve(fileId + "_parsed.txt");

        try {
            Files.writeString(rawPath, rawContent, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("写入文件失败: " + e.getMessage());
        }

        String parsedContent = rawContent.length() > 3000 ?
                rawContent.substring(0, 3000) + "\n...(省略)" : rawContent;
        try {
            Files.writeString(parsedPath, parsedContent, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("写入解析文件失败: " + e.getMessage());
        }

        Material material = Material.builder()
                .type(type.toUpperCase())
                .fileName(fileName)
                .fileType(fileType)
                .rawFilePath(rawPath.toString())
                .parsedFilePath(parsedPath.toString())
                .build();

        material = materialRepository.save(material);

        material.setRawContent(rawContent);
        material.setParsedContent(parsedContent);

        return mapToResponse(material);
    }

    public List<MaterialResponse> listMaterials(String type) {
        List<Material> materials = (type != null && !type.isBlank())
                ? materialRepository.findByTypeOrderByCreatedAtDesc(type.toUpperCase())
                : materialRepository.findAllByOrderByCreatedAtDesc();
        return materials.stream().map(this::mapToResponse).toList();
    }

    public MaterialDetailResponse getMaterialDetail(Long materialId) {
        Material material = materialRepository.findById(materialId)
                .orElseThrow(() -> new IllegalArgumentException("资料不存在"));
        loadContentFromDisk(material);

        return MaterialDetailResponse.builder()
                .id(material.getId())
                .type(material.getType())
                .fileName(material.getFileName())
                .fileType(material.getFileType())
                .title(material.getTitle())
                .rawContent(material.getRawContent())
                .parsedContent(material.getParsedContent())
                .createdAt(material.getCreatedAt())
                .build();
    }

    @Transactional
    public void deleteMaterial(Long materialId) {
        Material material = materialRepository.findById(materialId)
                .orElseThrow(() -> new IllegalArgumentException("资料不存在"));
        if (material.getRawFilePath() != null)
            try { Files.deleteIfExists(Path.of(material.getRawFilePath())); } catch (IOException ignored) {}
        if (material.getParsedFilePath() != null)
            try { Files.deleteIfExists(Path.of(material.getParsedFilePath())); } catch (IOException ignored) {}
        materialRepository.delete(material);
    }

    public void loadContentFromDisk(Material material) {
        try {
            if (material.getRawFilePath() != null && material.getRawContent() == null) {
                material.setRawContent(Files.readString(Path.of(material.getRawFilePath()), StandardCharsets.UTF_8));
            }
            if (material.getParsedFilePath() != null && material.getParsedContent() == null) {
                material.setParsedContent(Files.readString(Path.of(material.getParsedFilePath()), StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            log.warn("Failed to load material content from disk: {}", e.getMessage());
        }
    }

    private MaterialResponse mapToResponse(Material material) {
        String summary = material.getParsedContent();
        if (summary != null && summary.length() > 100) summary = summary.substring(0, 100) + "...";
        return MaterialResponse.builder()
                .id(material.getId()).type(material.getType())
                .fileName(material.getFileName()).fileType(material.getFileType())
                .title(material.getTitle()).summary(summary)
                .createdAt(material.getCreatedAt()).build();
    }

    private String extractText(MultipartFile file, String fileType) {
        try {
            return switch (fileType.toLowerCase()) {
                case "pdf" -> extractPdfText(file);
                default -> new String(file.getBytes(), StandardCharsets.UTF_8);
            };
        } catch (IOException e) {
            throw new RuntimeException("文件解析失败: " + e.getMessage());
        }
    }

    private String extractPdfText(MultipartFile file) throws IOException {
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            return new PDFTextStripper().getText(document);
        }
    }

    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) return "txt";
        return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
    }
}
