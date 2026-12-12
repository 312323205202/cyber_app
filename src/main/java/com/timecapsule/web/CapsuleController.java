package com.timecapsule.web;

import com.timecapsule.model.Capsule;
import com.timecapsule.repository.CapsuleRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

// Dashboard, create capsule, view capsule.
// AuthInterceptor runs first, so the user is always signed in here.
@Controller
public class CapsuleController {

    private final CapsuleRepository capsules;

    public CapsuleController(CapsuleRepository capsules) {
        this.capsules = capsules;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        LocalDateTime now = LocalDateTime.now();

        // Split this user's capsules into locked and unlocked.
        List<Capsule> locked = new ArrayList<>();
        List<Capsule> unlocked = new ArrayList<>();
        for (Capsule capsule : capsules.findByUserIdOrderByUnlockAtAsc(userId)) {
            if (now.isBefore(capsule.getUnlockAt())) {
                locked.add(capsule);
            } else {
                unlocked.add(capsule);
            }
        }

        model.addAttribute("userName", session.getAttribute("userName"));
        model.addAttribute("locked", locked);
        model.addAttribute("unlocked", unlocked);
        return "dashboard";
    }

    @GetMapping("/capsule/new")
    public String newCapsulePage() {
        return "capsule-new";
    }

    @PostMapping("/capsule/new")
    public String createCapsule(@RequestParam("title") String title,
                                @RequestParam("body") String body,
                                @RequestParam("unlockAt") String unlockAt,
                                HttpSession session,
                                Model model) {
        title = title.trim();

        if (title.isEmpty() || body.trim().isEmpty() || unlockAt.isEmpty()) {
            model.addAttribute("error", "All fields are required.");
            return "capsule-new";
        }

        // The date-time input sends text like 2026-12-31T18:30
        LocalDateTime unlockTime;
        try {
            unlockTime = LocalDateTime.parse(unlockAt);
        } catch (DateTimeParseException e) {
            model.addAttribute("error", "Enter a valid unlock date and time.");
            return "capsule-new";
        }
        if (!unlockTime.isAfter(LocalDateTime.now())) {
            model.addAttribute("error", "Unlock time must be in the future.");
            return "capsule-new";
        }

        Capsule capsule = new Capsule();
        capsule.setUserId((Long) session.getAttribute("userId"));
        capsule.setTitle(title);
        capsule.setBody(body);
        capsule.setUnlockAt(unlockTime);
        capsule.setCreatedAt(LocalDateTime.now());
        capsules.save(capsule);

        return "redirect:/dashboard";
    }

    @GetMapping("/capsule/{id}")
    public String viewCapsule(@PathVariable("id") Long id, HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");

        // Search by capsule id AND owner, so another user's capsule is never found.
        Capsule capsule = capsules.findByIdAndUserId(id, userId);
        if (capsule == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        boolean locked = LocalDateTime.now().isBefore(capsule.getUnlockAt());
        model.addAttribute("title", capsule.getTitle());
        model.addAttribute("unlockAt", capsule.getUnlockAt());
        model.addAttribute("locked", locked);

        // The message is given to the page only after the unlock time has passed.
        if (!locked) {
            model.addAttribute("body", capsule.getBody());
        }
        return "capsule-view";
    }
}
