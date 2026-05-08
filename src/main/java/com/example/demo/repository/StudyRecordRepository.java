package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.StudyRecord;

public interface StudyRecordRepository extends JpaRepository<StudyRecord, Long> {

    List<StudyRecord> findAllByOrderByDateDescCreatedAtDesc();

    List<StudyRecord> findByUserIdOrderByDateDescCreatedAtDesc(Long userId);
}
