package com.loopers.domain.material;

import com.loopers.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;

/**
 * ERD: materials_images. image_s3 에는 URL 이 아니라 S3 object key 를 저장한다.
 */
@Getter
@Entity
@Table(name = "materials_images")
public class MaterialImageModel extends BaseEntity {

    @Column(name = "image_s3", nullable = false, length = 500)
    private String imageS3;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "materials_id", nullable = false)
    private MaterialModel material;

    protected MaterialImageModel() {
    }

    MaterialImageModel(MaterialModel material, String imageS3, int sortOrder) {
        this.material = material;
        this.imageS3 = imageS3;
        this.sortOrder = sortOrder;
    }
}
