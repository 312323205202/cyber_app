package com.timecapsule.web;

import com.timecapsule.model.User;
import com.timecapsule.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;

// Handles the home page, sign up, sign in and sign out.
@Controller
public class AuthController {

    private final UserRepository users;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthController(UserRepository users) {
        this.users = users;
    }

    // Home: dashboard if signed in, otherwise the sign-in page.
    @GetMapping("/")
    public String home(HttpSession session) {
        if (session.getAttribute("userId") != null) {
            return "redirect:/dashboard";
        }
        return "redirect:/signin";
    }

    @GetMapping("/signup")
    public String signupPage() {
        return "signup";
    }

    @PostMapping("/signup")
    public String signup(@RequestParam("name") String name,
                         @RequestParam("email") String email,
                         @RequestParam("password") String password,
                         Model model) {
        name = name.trim();
        email = email.trim().toLowerCase();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            model.addAttribute("error", "All fields are required.");
            return "signup";
        }
        if (password.length() > 72) {
            // BCrypt cannot hash passwords longer than 72 bytes.
            model.addAttribute("error", "Password must be at most 72 characters.");
            return "signup";
        }
        if (users.existsByEmail(email)) {
            model.addAttribute("error", "An account with this email already exists.");
            return "signup";
        }

        // Save the new user. Only the BCrypt hash of the password is stored.
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(encoder.encode(password));
        user.setCreatedAt(LocalDateTime.now());
        users.save(user);

        return "redirect:/signin";
    }

    @GetMapping("/signin")
    public String signinPage() {
        return "signin";
    }

    @PostMapping("/signin")
    public String signin(@RequestParam("email") String email,
                         @RequestParam("password") String password,
                         HttpSession session,
                         Model model) {
        email = email.trim().toLowerCase();

        // Look the user up in the database and compare the password with the stored hash.
        User user = users.findByEmail(email);
        if (user == null || password.length() > 72 || !encoder.matches(password, user.getPasswordHash())) {
            model.addAttribute("error", "Invalid email or password");
            return "signin";
        }

        // Remember who is signed in.
        session.setAttribute("userId", user.getId());
        session.setAttribute("userName", user.getName());
        return "redirect:/dashboard";
    }

    @GetMapping("/signout")
    public String signout(HttpSession session) {
        session.invalidate();
        return "redirect:/signin";
    }
}
