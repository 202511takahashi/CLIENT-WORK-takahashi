package com.example.demo.controller;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.form.LoginForm;
import com.example.demo.form.SignupForm;
import com.example.demo.model.User;
import com.example.demo.service.UserService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
public class AuthController {

    private static final String THEME_SESSION_KEY = "theme";

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/signup")
    public String signup(@Valid @ModelAttribute("signupForm") SignupForm signupForm, BindingResult bindingResult,
            HttpSession session, RedirectAttributes redirectAttributes) {
        signupForm.setTheme(userService.normalizeTheme(signupForm.getTheme()));
        if (!signupForm.getPassword().equals(signupForm.getPasswordConfirm())) {
            bindingResult.rejectValue("passwordConfirm", "mismatch", "確認用パスワードが一致していません。");
        }
        if (userService.emailExists(signupForm.getEmail())) {
            bindingResult.rejectValue("email", "duplicate", "このメールアドレスはすでに登録されています。");
        }
        if (bindingResult.hasErrors()) {
            return "signup";
        }

        User user = userService.register(signupForm);
        session.setAttribute("loginUserId", user.getId());
        session.setAttribute(THEME_SESSION_KEY, userService.resolveTheme(user));
        redirectAttributes.addFlashAttribute("successMessage", "新規登録が完了しました。今日の学びを記録してみましょう。");
        return "redirect:/dashboard";
    }

    @PostMapping("/login")
    public String login(@Valid @ModelAttribute("loginForm") LoginForm loginForm, BindingResult bindingResult, HttpSession session) {
        if (bindingResult.hasErrors()) {
            return "login";
        }
        Optional<User> user = userService.authenticate(loginForm.getEmail(), loginForm.getPassword());
        if (user.isEmpty()) {
            bindingResult.reject("login.failed", "メールアドレスまたはパスワードが正しくありません。");
            return "login";
        }
        session.setAttribute("loginUserId", user.get().getId());
        session.setAttribute(THEME_SESSION_KEY, userService.resolveTheme(user.get()));
        return "redirect:/dashboard";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
