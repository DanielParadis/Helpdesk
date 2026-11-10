package com.example.demo.repository;

import com.example.demo.entity.RoleQueue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoleQueueRepository extends JpaRepository<RoleQueue, Long> {
    List<RoleQueue> findByRoleIdIn(List<Long> ids);
    RoleQueue findByRoleIdAndQueueId(Long roleId, Long queueId);
    List<RoleQueue> findByQueueId(Long queueId);
    List<RoleQueue> findByQueueIdIn(List<Long> queueIds);
    List<RoleQueue> findByRoleId(Long roleId);
    void deleteByRoleId(Long roleId);
    void deleteByQueueId(Long queueId);
}
