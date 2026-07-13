package com.dnag4.app.starter.model;

import java.sql.Timestamp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "USER_ROLES", indexes = {
        @Index(name = "idx_user_roles_user_id", columnList = "USER_ID"),
        @Index(name = "idx_user_roles_role_id", columnList = "ROLE_ID")
})
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
public class UserRoles {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", updatable = false, nullable = false)
    private Integer id;

    @Column(name = "USER_ID")
    private Integer userId;

    @Column(name = "ROLE_ID")
    private Integer roleId;

    @Column(name = "CREATED_AT")
    private Timestamp createdAt;

    @Column(name = "CREATED_BY", nullable = true)
    private Integer createdBy;

    @Column(name = "UPDATED_AT")
    private Timestamp updatedAt;

    @Column(name = "UPDATED_BY", nullable = true)
    private Integer updatedBy;
}