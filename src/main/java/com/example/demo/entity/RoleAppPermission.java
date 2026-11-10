package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "role_app_permissions",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"role_id", "app_permission_id"})
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class RoleAppPermission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    Long id;

    @Column(name = "role_id", nullable = false)
    Long roleId;

    @Column(name = "app_permission_id", nullable = false)
    Long appPermissionId;
}
