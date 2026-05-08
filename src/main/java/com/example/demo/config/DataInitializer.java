package com.example.demo.config;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.demo.model.StudyRecord;
import com.example.demo.model.User;
import com.example.demo.repository.StudyRecordRepository;
import com.example.demo.repository.UserRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final StudyRecordRepository studyRecordRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, StudyRecordRepository studyRecordRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.studyRecordRepository = studyRecordRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        userRepository.findAll().stream()
                .filter(user -> user.getTheme() == null || user.getTheme().isBlank())
                .forEach(user -> {
                    user.setTheme("soft");
                    userRepository.save(user);
                });

        if (userRepository.findByEmail("demo@growbit.local").isPresent()) {
            return;
        }

        User demoUser = new User("はなこ", "demo@growbit.local", passwordEncoder.encode("password123"), LocalDateTime.now().minusDays(14), "soft");
        demoUser = userRepository.save(demoUser);

        List<StudyRecord> samples = List.of(
                new StudyRecord(demoUser, LocalDate.now().minusDays(1), "ふり返り", "1週間の学習ログ整理と次週の計画", 25, "達成感を保ったまま計画を軽くできた", LocalDateTime.now().minusDays(1)),
                new StudyRecord(demoUser, LocalDate.now().minusDays(2), "資格勉強", "ITパスポート過去問 2024年春 午前問題", 65, "正答率が前回より8%アップ", LocalDateTime.now().minusDays(2)),
                new StudyRecord(demoUser, LocalDate.now().minusDays(3), "プログラミング", "HTML/CSS 模写コーディング 1セクション", 70, "細部の調整で見栄えが大きく変わった", LocalDateTime.now().minusDays(3))
        );
        studyRecordRepository.saveAll(samples);
    }
}
