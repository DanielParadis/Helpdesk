package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "role_queues",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"role_id", "queue_id"})
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class RoleQueue {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long Id;
    @Column(name = "role_id", nullable = false)
    private Long roleId;
    @Column(name = "queue_id", nullable = false)
    private Long queueId;
}
