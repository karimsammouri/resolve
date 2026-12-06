package com.karimsammouri.resolve.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class KnowledgeDocument {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String filename;

    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String content;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uploaded_by_user_id", nullable = false)
    private User uploadedByUser;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected KnowledgeDocument() {
    }

    public KnowledgeDocument(String filename, String content, Organization organization, User uploadedByUser) {
        this.filename = filename;
        this.content = content;
        this.organization = organization;
        this.uploadedByUser = uploadedByUser;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getFilename() {
        return filename;
    }

    public String getContent() {
        return content;
    }

    public Organization getOrganization() {
        return organization;
    }

    public User getUploadedByUser() {
        return uploadedByUser;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
