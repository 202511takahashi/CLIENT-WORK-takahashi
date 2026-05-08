package com.example.demo.controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.form.LoginForm;
import com.example.demo.form.RecordForm;
import com.example.demo.form.SignupForm;
import com.example.demo.model.StudyRecord;
import com.example.demo.model.User;
import com.example.demo.service.RecordService;
import com.example.demo.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
public class PageController {

    private static final String THEME_SESSION_KEY = "theme";
    private static final DateTimeFormatter DASHBOARD_DATE_FORMATTER =
            DateTimeFormatter.ofPattern("M月d日（E）", Locale.JAPANESE);
    private static final List<String> BLOOM_MESSAGES = List.of(
            "小さな一歩も、書き残すとちゃんと芽になります。",
            "今日できたことをひとつ置くだけで、学びは育ちます。",
            "短い記録でも大丈夫。続ける力はそこから咲きます。",
            "まずは1行。今日の学びをBloomに増やしましょう。");
    private static final List<String> GROVE_MESSAGES = List.of(
            "深くなくても大丈夫。静かに残すことが次の集中につながります。",
            "今日の手触りを短く整えて、明日の自分へ渡しましょう。",
            "無理に広げず、今できたことをGroveに置いていきましょう。",
            "集中の跡を少し残すだけで、戻る場所が見つかります。");

    private final UserService userService;
    private final RecordService recordService;

    public PageController(UserService userService, RecordService recordService) {
        this.userService = userService;
        this.recordService = recordService;
    }

    @ModelAttribute("categories")
    public List<String> categories() {
        return List.of("英語", "資格勉強", "数学", "読書", "プログラミング", "ふり返り");
    }

    @GetMapping("/")
    public String index(Model model, @SessionAttribute(name = "loginUserId", required = false) Long loginUserId) {
        List<StudyRecord> allRecords = recordService.findAll();
        model.addAttribute("recentRecords", allRecords.stream().limit(8).toList());
        model.addAttribute("homeSummary", recordService.summarize(allRecords));
        model.addAttribute("homeAverageMinutes", recordService.averageMinutes(allRecords));
        model.addAttribute("homePrimaryCategory", recordService.primaryCategory(allRecords));
        addCommonModel(model, loginUserId);
        return "index";
    }

    @GetMapping("/signup")
    public String signup(Model model,
            @SessionAttribute(name = "loginUserId", required = false) Long loginUserId,
            @SessionAttribute(name = "theme", required = false) String theme) {
        if (!model.containsAttribute("signupForm")) {
            SignupForm signupForm = new SignupForm();
            signupForm.setTheme(userService.normalizeTheme(theme));
            model.addAttribute("signupForm", signupForm);
        }
        addCommonModel(model, loginUserId, theme);
        return "signup";
    }

    @GetMapping("/login")
    public String login(Model model,
            @SessionAttribute(name = "loginUserId", required = false) Long loginUserId,
            @SessionAttribute(name = "theme", required = false) String theme) {
        if (!model.containsAttribute("loginForm")) {
            LoginForm loginForm = new LoginForm();
            loginForm.setTheme(userService.normalizeTheme(theme));
            model.addAttribute("loginForm", loginForm);
        }
        addCommonModel(model, loginUserId, theme);
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model,
            @SessionAttribute(name = "loginUserId", required = false) Long loginUserId,
            @SessionAttribute(name = "theme", required = false) String theme) {
        User user = requireUser(loginUserId);
        RecordForm recordForm = new RecordForm();
        recordForm.setDate(LocalDate.now());
        prepareDashboard(model, user, recordForm, null, theme);
        return "dashboard";
    }

    @GetMapping("/records")
    public String records(Model model,
            @SessionAttribute(name = "loginUserId", required = false) Long loginUserId,
            @SessionAttribute(name = "theme", required = false) String theme,
            @RequestParam(name = "category", required = false) String category,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "sort", defaultValue = "recent") String sort) {
        List<StudyRecord> records = recordService.search(category, keyword, sort);
        model.addAttribute("records", records);
        model.addAttribute("summary", recordService.summarize(records));
        model.addAttribute("categorySummaries", recordService.summarizeByCategory(records));
        model.addAttribute("totalRecordsCount", recordService.findAll().size());
        model.addAttribute("selectedCategory", category == null ? "" : category);
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("selectedSort", sort);
        addCommonModel(model, loginUserId, theme);
        return "records";
    }

    @GetMapping("/mypage")
    public String mypage(Model model,
            @SessionAttribute(name = "loginUserId", required = false) Long loginUserId,
            @SessionAttribute(name = "theme", required = false) String theme) {
        User user = requireUser(loginUserId);
        List<StudyRecord> myRecords = recordService.findByUser(user.getId());
        model.addAttribute("myRecords", myRecords);
        model.addAttribute("summary", recordService.summarize(myRecords));
        model.addAttribute("categorySummaries", recordService.summarizeByCategory(myRecords));
        addCommonModel(model, user.getId(), theme);
        return "mypage";
    }

    @PostMapping("/mypage/theme")
    public String updateTheme(@RequestParam(name = "theme", required = false) String theme,
            @SessionAttribute(name = "loginUserId", required = false) Long loginUserId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        User user = requireUser(loginUserId);
        User updatedUser = userService.updateTheme(user.getId(), theme);
        session.setAttribute(THEME_SESSION_KEY, userService.resolveTheme(updatedUser));
        redirectAttributes.addFlashAttribute("successMessage", "表示テーマを更新しました。次回ログイン時も同じテーマで表示されます。");
        return "redirect:/mypage";
    }

    @GetMapping("/faq")
    public String faq(Model model, @SessionAttribute(name = "loginUserId", required = false) Long loginUserId) {
        addCommonModel(model, loginUserId);
        return "faq";
    }

    @GetMapping("/contact")
    public String contact(Model model, @SessionAttribute(name = "loginUserId", required = false) Long loginUserId) {
        addCommonModel(model, loginUserId);
        return "contact";
    }

    @PostMapping("/contact")
    public String submitContact(@RequestParam String name,
            @RequestParam String email,
            @RequestParam String type,
            @RequestParam String message,
            RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("successMessage",
                "お問い合わせを受け付けました。内容を確認して順番にご案内します。");
        return "redirect:/contact";
    }

    public void prepareDashboard(Model model, User user, RecordForm recordForm, BindingResult bindingResult) {
        prepareDashboard(model, user, recordForm, bindingResult, null);
    }

    public void prepareDashboard(Model model, User user, RecordForm recordForm, BindingResult bindingResult, String theme) {
        List<StudyRecord> myRecords = recordService.findByUser(user.getId());
        LocalDate today = LocalDate.now();
        int messageIndex = Math.floorMod(today.getDayOfYear() - 1, BLOOM_MESSAGES.size());
        model.addAttribute("recordForm", recordForm);
        model.addAttribute("recentRecords", myRecords.stream().limit(5).toList());
        model.addAttribute("summary", recordService.summarize(myRecords));
        model.addAttribute("categorySummaries", recordService.summarizeByCategory(myRecords));
        model.addAttribute("formHasErrors", bindingResult != null && bindingResult.hasErrors());
        model.addAttribute("today", today);
        model.addAttribute("todayLabel", today.format(DASHBOARD_DATE_FORMATTER));
        model.addAttribute("bloomTodayMessage", BLOOM_MESSAGES.get(messageIndex));
        model.addAttribute("groveTodayMessage", GROVE_MESSAGES.get(messageIndex));
        addCommonModel(model, user.getId(), theme);
    }

    private void addCommonModel(Model model, Long loginUserId) {
        addCommonModel(model, loginUserId, null);
    }

    private void addCommonModel(Model model, Long loginUserId, String theme) {
        String resolvedTheme = userService.normalizeTheme(theme);
        if (loginUserId == null) {
            model.addAttribute("theme", resolvedTheme);
            model.addAttribute("loginUser", null);
            model.addAttribute("isLoggedIn", false);
            return;
        }
        User user = userService.findById(loginUserId).orElse(null);
        if (user != null && (theme == null || theme.isBlank())) {
            resolvedTheme = userService.resolveTheme(user);
        }
        model.addAttribute("theme", resolvedTheme);
        model.addAttribute("loginUser", user);
        model.addAttribute("isLoggedIn", user != null);
    }

    private User requireUser(Long loginUserId) {
        if (loginUserId == null) {
            throw new LoginRequiredException();
        }
        return userService.findById(loginUserId).orElseThrow(LoginRequiredException::new);
    }

}
