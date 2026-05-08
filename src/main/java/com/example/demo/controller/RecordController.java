package com.example.demo.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.form.RecordForm;
import com.example.demo.model.StudyRecord;
import com.example.demo.model.User;
import com.example.demo.service.RecordService;
import com.example.demo.service.UserService;

import jakarta.validation.Valid;

@Controller
public class RecordController {

    private final RecordService recordService;
    private final UserService userService;
    private final PageController pageController;

    public RecordController(RecordService recordService, UserService userService, PageController pageController) {
        this.recordService = recordService;
        this.userService = userService;
        this.pageController = pageController;
    }

    @ModelAttribute("categories")
    public List<String> categories() {
        return List.of("英語", "資格勉強", "数学", "読書", "プログラミング", "ふり返り");
    }

    @PostMapping("/records")
    public String createRecord(@Valid @ModelAttribute("recordForm") RecordForm recordForm, BindingResult bindingResult,
            @SessionAttribute(name = "loginUserId", required = false) Long loginUserId,
            @SessionAttribute(name = "theme", required = false) String theme,
            Model model,
            RedirectAttributes redirectAttributes) {

        User user = userService.findById(loginUserId).orElseThrow(LoginRequiredException::new);

        if (bindingResult.hasErrors()) {
            pageController.prepareDashboard(model, user, recordForm, bindingResult, theme);
            return "dashboard";
        }

        recordService.addRecord(user, recordForm);
        redirectAttributes.addFlashAttribute("recordComplete", true);
        redirectAttributes.addFlashAttribute("successMessage", successMessageFor(resolveTheme(user, theme)));
        return "redirect:/mypage";
    }

    @GetMapping("/records/{recordId}/edit")
    public String editRecordPage(@PathVariable Long recordId,
            @SessionAttribute(name = "loginUserId", required = false) Long loginUserId,
            @SessionAttribute(name = "theme", required = false) String theme,
            Model model) {
        User user = userService.findById(loginUserId).orElseThrow(LoginRequiredException::new);
        StudyRecord record = recordService.findOwnedRecord(recordId, user.getId());

        if (!model.containsAttribute("recordForm")) {
            RecordForm recordForm = new RecordForm();
            recordForm.setDate(record.getDate());
            recordForm.setCategory(record.getCategory());
            recordForm.setTitle(record.getTitle());
            recordForm.setMinutes(record.getMinutes());
            recordForm.setMemo(record.getMemo());
            model.addAttribute("recordForm", recordForm);
        }

        model.addAttribute("editingRecordId", record.getId());
        model.addAttribute("pageTitle", "学習記録を編集");
        model.addAttribute("submitLabel", "更新する");
        model.addAttribute("cancelUrl", "/mypage");
        model.addAttribute("loginUser", user);
        model.addAttribute("isLoggedIn", true);
        model.addAttribute("theme", resolveTheme(user, theme));
        return "record-edit";
    }

    @PostMapping("/records/{recordId}/edit")
    public String updateRecord(@PathVariable Long recordId,
            @Valid @ModelAttribute("recordForm") RecordForm recordForm,
            BindingResult bindingResult,
            @SessionAttribute(name = "loginUserId", required = false) Long loginUserId,
            @SessionAttribute(name = "theme", required = false) String theme,
            Model model,
            RedirectAttributes redirectAttributes) {
        User user = userService.findById(loginUserId).orElseThrow(LoginRequiredException::new);
        StudyRecord record = recordService.findOwnedRecord(recordId, user.getId());

        if (bindingResult.hasErrors()) {
            model.addAttribute("editingRecordId", record.getId());
            model.addAttribute("pageTitle", "学習記録を編集");
            model.addAttribute("submitLabel", "更新する");
            model.addAttribute("cancelUrl", "/mypage");
            model.addAttribute("loginUser", user);
            model.addAttribute("isLoggedIn", true);
            model.addAttribute("theme", resolveTheme(user, theme));
            return "record-edit";
        }

        recordService.updateRecord(record, recordForm);
        redirectAttributes.addFlashAttribute("successMessage", "学習記録を更新しました。");
        return "redirect:/mypage";
    }

    @PostMapping("/records/{recordId}/delete")
    public String deleteRecord(@PathVariable Long recordId,
            @SessionAttribute(name = "loginUserId", required = false) Long loginUserId,
            RedirectAttributes redirectAttributes) {
        User user = userService.findById(loginUserId).orElseThrow(LoginRequiredException::new);
        StudyRecord record = recordService.findOwnedRecord(recordId, user.getId());
        recordService.deleteRecord(record);
        redirectAttributes.addFlashAttribute("successMessage", "学習記録を削除しました。");
        return "redirect:/mypage";
    }

    private String resolveTheme(User user, String theme) {
        if (theme == null || theme.isBlank()) {
            return userService.resolveTheme(user);
        }
        return userService.normalizeTheme(theme);
    }

    private String successMessageFor(String theme) {
        if ("focus".equals(theme)) {
            return "今日の記録を静かに残しました 🌿";
        }
        return "今日の花がひとつ咲きました 🌸";
    }
}
