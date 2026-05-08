package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AppExceptionHandler {

    @ExceptionHandler(LoginRequiredException.class)
    public String handleLoginRequired(RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("errorMessage", "この機能を使うにはログインが必要です。");
        return "redirect:/login";
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArgument(IllegalArgumentException exception, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        return "redirect:/mypage";
    }
}
