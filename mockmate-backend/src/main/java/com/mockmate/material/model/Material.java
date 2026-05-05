package com.mockmate.material.model;

import com.mockmate.common.model.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "materials")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Material extends BaseEntity {

    @Column(nullable = false, length = 20)
    private String type;  // RESUME or JD

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    @Column(name = "file_type", length = 50)
    private String fileType;

    @Column(name = "raw_file_path", length = 500)
    private String rawFilePath;

    @Column(name = "parsed_file_path", length = 500)
    private String parsedFilePath;

    @Column(length = 200)
    private String title;

    @Transient
    private String rawContent;

    @Transient
    private String parsedContent;
}
