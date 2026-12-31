package com.NexoraTech.Nexora.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
public abstract class BaseEntity {

    @CreatedDate
    @Column(
            name = "created_at",
            nullable = false,
            updatable = false,
            columnDefinition = "timestamp default current_timestamp"
    )
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(
            name = "modified_at",
            nullable = false,
            columnDefinition = "timestamp default current_timestamp"
    )
    private LocalDateTime modifiedAt;

    @CreatedBy
    @Column(name = "created_by", updatable = false, length = 150)
    private String createdBy;

    @LastModifiedBy
    @Column(name = "modified_by", length = 150)
    private String modifiedBy;

    @PrePersist
    protected void onAuditCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (this.createdAt == null) {
            this.createdAt = now;
        }
        if (this.modifiedAt == null) {
            this.modifiedAt = now;
        }
        if (this.createdBy == null || this.createdBy.isBlank()) {
            this.createdBy = "SYSTEM";
        }
        if (this.modifiedBy == null || this.modifiedBy.isBlank()) {
            this.modifiedBy = this.createdBy;
        }
    }

    @PreUpdate
    protected void onAuditUpdate() {
        this.modifiedAt = LocalDateTime.now();
        if (this.modifiedBy == null || this.modifiedBy.isBlank()) {
            this.modifiedBy = "SYSTEM";
        }
    }
}
