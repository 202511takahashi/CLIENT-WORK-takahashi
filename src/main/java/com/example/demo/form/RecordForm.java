package com.example.demo.form;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class RecordForm {

    @NotNull(message = "日付を選択してください。")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    @NotBlank(message = "カテゴリを入力してください。")
    private String category;

    @NotBlank(message = "学習内容を入力してください。")
    private String title;

    @NotNull(message = "学習時間を入力してください。")
    @Min(value = 1, message = "学習時間は1分以上で入力してください。")
    @Max(value = 1440, message = "学習時間は1440分以下で入力してください。")
    private Integer minutes;

    @NotBlank(message = "ひとことメモを入力してください。")
    private String memo;

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getMinutes() {
        return minutes;
    }

    public void setMinutes(Integer minutes) {
        this.minutes = minutes;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }
}
