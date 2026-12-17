package Controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import Service.AuthService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String loginForm(HttpSession session) {
        return session.getAttribute("token") != null ? "redirect:/home" : "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam(required = false) String username,
                        @RequestParam(required = false) String password,
                        HttpSession session, Model model) {
        String name = normalize(username);

        if (name.isEmpty() || password == null || password.isEmpty()) {
            model.addAttribute("error", "Please enter your username and password.");
            model.addAttribute("username", name);
            return "login";
        }

        try {
            String accessToken = authService.authenticate(name, password);
            session.setAttribute("token", accessToken);
            return "redirect:/home";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("username", name);
            return "login";
        }
    }

    @GetMapping("/register")
    public String registerForm(HttpSession session) {
        return session.getAttribute("token") != null ? "redirect:/home" : "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam(required = false) String username,
                           @RequestParam(required = false) String email,
                           @RequestParam(required = false) String password,
                           Model model, RedirectAttributes redirectAttributes) {
        String name = normalize(username);
        String mail = normalize(email);

        String error = null;
        if (!name.matches("[A-Za-z0-9._-]{3,30}")) {
            error = "Username must be 3-30 characters (letters, digits, . _ -).";
        } else if (!mail.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            error = "Please enter a valid email address.";
        } else if (password == null || password.length() < 6) {
            error = "Password must be at least 6 characters.";
        }

        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("username", name);
            model.addAttribute("email", mail);
            return "register";
        }

        try {
            authService.register(name, mail, password);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("username", name);
            model.addAttribute("email", mail);
            return "register";
        }

        redirectAttributes.addFlashAttribute("registered", true);
        return "redirect:/login";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        String accessToken = (String) session.getAttribute("token");
        if (accessToken != null) {
            try {
                authService.revoke(accessToken);
            } catch (IllegalArgumentException ignored) {
                // The token is already invalid or expired; clearing the session is enough.
            }
        }
        session.invalidate();
        return "redirect:/login?logout";
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }
}
