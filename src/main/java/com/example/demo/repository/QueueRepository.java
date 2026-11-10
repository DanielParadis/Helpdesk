package com.example.demo.repository;

import com.example.demo.entity.Queue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QueueRepository extends JpaRepository<Queue, Long> {
    Queue findByNameAndSub(String name, String sub);
    List<Queue> findByNameIn(List<String> names);
}
