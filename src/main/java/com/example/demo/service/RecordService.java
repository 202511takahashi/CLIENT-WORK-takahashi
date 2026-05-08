package com.example.demo.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.form.RecordForm;
import com.example.demo.model.StudyRecord;
import com.example.demo.model.User;
import com.example.demo.repository.StudyRecordRepository;

@Service
@Transactional(readOnly = true)
public class RecordService {

    private final StudyRecordRepository studyRecordRepository;

    public RecordService(StudyRecordRepository studyRecordRepository) {
        this.studyRecordRepository = studyRecordRepository;
    }

    @Transactional
    public StudyRecord addRecord(User user, RecordForm form) {
        StudyRecord record = new StudyRecord(
                user,
                form.getDate(),
                form.getCategory().trim(),
                form.getTitle().trim(),
                form.getMinutes(),
                form.getMemo().trim(),
                LocalDateTime.now());
        return studyRecordRepository.save(record);
    }

    public List<StudyRecord> findAll() {
        return studyRecordRepository.findAllByOrderByDateDescCreatedAtDesc();
    }

    public List<StudyRecord> findRecent(int limit) {
        return findAll().stream().limit(limit).collect(Collectors.toList());
    }

    public List<StudyRecord> findByUser(Long userId) {
        if (userId == null) {
            return List.of();
        }
        return studyRecordRepository.findByUserIdOrderByDateDescCreatedAtDesc(userId);
    }

    public List<StudyRecord> search(String category, String keyword, String sort) {
        String normalizedCategory = normalize(category);
        String normalizedKeyword = normalize(keyword);
        return findAll().stream()
                .filter(record -> normalizedCategory.isEmpty() || normalize(record.getCategory()).equals(normalizedCategory))
                .filter(record -> normalizedKeyword.isEmpty() || containsKeyword(record, normalizedKeyword))
                .sorted(comparatorFor(sort))
                .toList();
    }

    public StudyRecord findOwnedRecord(Long recordId, Long userId) {
        StudyRecord record = studyRecordRepository.findById(recordId)
                .orElseThrow(() -> new IllegalArgumentException("指定された記録が見つかりません。"));
        if (record.getUser() == null || !record.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("他のユーザーの記録は操作できません。");
        }
        return record;
    }

    @Transactional
    public StudyRecord updateRecord(StudyRecord record, RecordForm form) {
        record.updateFrom(
                form.getCategory().trim(),
                form.getTitle().trim(),
                form.getMinutes(),
                form.getMemo().trim(),
                form.getDate());
        return studyRecordRepository.save(record);
    }

    @Transactional
    public void deleteRecord(StudyRecord record) {
        studyRecordRepository.delete(record);
    }

    public RecordSummary summarize(List<StudyRecord> target) {
        int totalMinutes = target.stream().mapToInt(StudyRecord::getMinutes).sum();
        long thisWeekCount = target.stream().filter(record -> !record.getDate().isBefore(LocalDate.now().minusDays(6))).count();
        int streakDays = calculateStreakDays(target);
        return new RecordSummary(streakDays, totalMinutes, (int) thisWeekCount, target.size());
    }

    public List<CategorySummary> summarizeByCategory(List<StudyRecord> target) {
        int totalMinutes = Math.max(1, target.stream().mapToInt(StudyRecord::getMinutes).sum());
        Map<String, List<StudyRecord>> byCategory = target.stream()
                .collect(Collectors.groupingBy(StudyRecord::getCategory));

        return byCategory.entrySet().stream()
                .map(entry -> {
                    int minutes = entry.getValue().stream().mapToInt(StudyRecord::getMinutes).sum();
                    int percentage = Math.round(minutes * 100f / totalMinutes);
                    return new CategorySummary(entry.getKey(), minutes, entry.getValue().size(), percentage);
                })
                .sorted(Comparator.comparingInt(CategorySummary::minutes).reversed()
                        .thenComparing(CategorySummary::category))
                .toList();
    }

    public int averageMinutes(List<StudyRecord> target) {
        if (target.isEmpty()) {
            return 0;
        }
        return Math.round(target.stream().mapToInt(StudyRecord::getMinutes).sum() / (float) target.size());
    }

    public String primaryCategory(List<StudyRecord> target) {
        return summarizeByCategory(target).stream()
                .findFirst()
                .map(CategorySummary::category)
                .orElse("未記録");
    }

    private boolean containsKeyword(StudyRecord record, String keyword) {
        return normalize(record.getTitle()).contains(keyword)
                || normalize(record.getMemo()).contains(keyword)
                || normalize(record.getCategory()).contains(keyword)
                || normalize(record.getUserName()).contains(keyword);
    }

    private Comparator<StudyRecord> comparatorFor(String sort) {
        if ("oldest".equals(sort)) {
            return Comparator.comparing(StudyRecord::getDate)
                    .thenComparing(StudyRecord::getCreatedAt);
        }
        if ("minutes".equals(sort)) {
            return Comparator.comparingInt(StudyRecord::getMinutes).reversed()
                    .thenComparing(StudyRecord::getDate, Comparator.reverseOrder())
                    .thenComparing(StudyRecord::getCreatedAt, Comparator.reverseOrder());
        }
        return Comparator.comparing(StudyRecord::getDate, Comparator.reverseOrder())
                .thenComparing(StudyRecord::getCreatedAt, Comparator.reverseOrder());
    }

    private int calculateStreakDays(List<StudyRecord> target) {
        Set<LocalDate> recordedDates = target.stream()
                .map(StudyRecord::getDate)
                .collect(Collectors.toSet());
        LocalDate cursor = LocalDate.now();
        if (!recordedDates.contains(cursor)) {
            cursor = cursor.minusDays(1);
        }

        int streakDays = 0;
        while (recordedDates.contains(cursor)) {
            streakDays++;
            cursor = cursor.minusDays(1);
        }
        return streakDays;
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    public record RecordSummary(int streakDays, int totalMinutes, int thisWeekCount, int totalCount) {
    }

    public record CategorySummary(String category, int minutes, int count, int percentage) {
    }
}
