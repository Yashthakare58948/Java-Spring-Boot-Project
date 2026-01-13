package com.example.App;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

@Controller
public class testController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /* ---------------- LOGIN ---------------- */

    @GetMapping("/run")
    public String run() {
        return "NewFile";
    }

    @PostMapping("/submit")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {

        String sql = "SELECT COUNT(*) FROM users WHERE username=? AND password=?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, username, password);

        if (count != null && count > 0) {
            session.setAttribute("username", username);
            redirectAttributes.addFlashAttribute("name", username);
            return "redirect:/success";
        } else {
            redirectAttributes.addFlashAttribute("error", "Invalid username or password");
            return "redirect:/run";
        }
    }

    /* ---------------- REGISTER ---------------- */

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@RequestParam String username,
                               @RequestParam String password,
                               RedirectAttributes redirectAttributes) {

        String checkSql = "SELECT COUNT(*) FROM users WHERE username = ?";
        Integer count = jdbcTemplate.queryForObject(checkSql, Integer.class, username);

        if (count != null && count > 0) {
            redirectAttributes.addFlashAttribute("error", "Username already exists");
            return "redirect:/register";
        }

        String insertSql = "INSERT INTO users (username, password) VALUES (?, ?)";
        jdbcTemplate.update(insertSql, username, password);

        redirectAttributes.addFlashAttribute("message", "Registration successful! Please login.");
        return "redirect:/run";
    }

    /* ---------------- SUCCESS ---------------- */

    @GetMapping("/success")
    public String success() {
        return "success";
    }

    /* ---------------- UPDATE PASSWORD ---------------- */

    @GetMapping("/update-password")
    public String updatePasswordPage() {
        return "updatePassword";
    }

    @PostMapping("/update-password")
    public String updatePassword(@RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {

        String username = (String) session.getAttribute("username");

        if (username == null) {
            redirectAttributes.addFlashAttribute("error", "Session expired. Please login again.");
            return "redirect:/run";
        }

        String checkSql = "SELECT COUNT(*) FROM users WHERE username=? AND password=?";
        Integer count = jdbcTemplate.queryForObject(checkSql, Integer.class, username, oldPassword);

        if (count == null || count == 0) {
            redirectAttributes.addFlashAttribute("error", "Old password is incorrect");
            return "redirect:/update-password";
        }

        String updateSql = "UPDATE users SET password=? WHERE username=?";
        jdbcTemplate.update(updateSql, newPassword, username);

        redirectAttributes.addFlashAttribute("message", "Password updated successfully");
        return "redirect:/success";
    }

    /* ---------------- LOGOUT ---------------- */

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/run";
    }
}
