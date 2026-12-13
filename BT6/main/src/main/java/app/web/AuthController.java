package app.web;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.WebAttributes;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import app.dto.LoginRequest;
import app.model.Role;
import app.model.User;
import app.security.AppUserDetails;
import app.service.EmailService;
import app.service.UserService;
import app.validation.InputChecks;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final UserService userService;
    private final EmailService emailService;
    private final String adminAccessCode;

    public AuthController(UserService userService, EmailService emailService,
                          @Value("${app.admin.access-code}") String adminAccessCode) {
        this.userService = userService;
        this.emailService = emailService;
        this.adminAccessCode = adminAccessCode;
    }

    @GetMapping("/login")
    @SuppressWarnings("unchecked")
    public String loginForm(HttpSession session, Model model) {
        syncRememberMeSession(session);
        if (session.getAttribute("userId") != null) {
            return redirectForRole((String) session.getAttribute("role"));
        }

        Object authenticationError = session.getAttribute(WebAttributes.AUTHENTICATION_EXCEPTION);
        if (authenticationError != null) {
            session.removeAttribute(WebAttributes.AUTHENTICATION_EXCEPTION);
            if (authenticationError instanceof DisabledException) {
                model.addAttribute("authError", "Please verify your email before signing in.");
            }
        }

        LoginRequest loginRequest = (LoginRequest) session.getAttribute("loginRequest");
        Map<String, String> loginErrors = (Map<String, String>) session.getAttribute("loginErrors");
        session.removeAttribute("loginRequest");
        session.removeAttribute("loginErrors");

        model.addAttribute("loginRequest", loginRequest != null ? loginRequest : new LoginRequest());
        model.addAttribute("loginErrors", loginErrors);
        return "login";
    }

    @GetMapping("/register")
    public String registerForm() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String email,
                           @RequestParam String password,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        return createAccount(username, email, password, Role.USER, "register", model,
                redirectAttributes);
    }

    @GetMapping("/admin/register")
    public String adminRegisterForm() {
        return "admin-register";
    }

    @PostMapping("/admin/register")
    public String adminRegister(@RequestParam String username,
                                @RequestParam String email,
                                @RequestParam String password,
                                @RequestParam(name = "accessCode", required = false) String accessCode,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (accessCode == null || !accessCode.equals(adminAccessCode)) {
            model.addAttribute("error", "Invalid admin access code.");
            model.addAttribute("username", username);
            model.addAttribute("email", email);
            return "admin-register";
        }
        return createAccount(username, email, password, Role.ADMIN, "admin-register", model,
                redirectAttributes);
    }

    private String createAccount(String username, String email, String password, Role role,
                                 String view, Model model, RedirectAttributes redirectAttributes) {
        username = username == null ? "" : username.trim();
        email = email == null ? "" : email.trim();

        if (!InputChecks.isValidUsername(username)) {
            model.addAttribute("error", "Username must be 3-30 characters (letters, digits, . _ -).");
        } else if (!InputChecks.isValidEmail(email)) {
            model.addAttribute("error", "Please enter a valid email address.");
        } else if (!InputChecks.isValidPassword(password)) {
            model.addAttribute("error", "Password must be at least 6 characters.");
        } else if (userService.usernameTaken(username)) {
            model.addAttribute("error", "That username is already taken.");
        } else if (userService.emailTaken(email)) {
            model.addAttribute("error", "That email is already registered.");
        } else {
            User user = userService.register(username, email, password, role);
            Optional<String> code = userService.reissueVerificationCode(user.getUsername());
            boolean sent = code.map(value -> sendVerificationCode(user, value)).orElse(false);
            if (!sent) {
                redirectAttributes.addFlashAttribute("error",
                        "Your account was created, but the verification email could not be sent. "
                                + "Please use Resend code.");
            }
            return "redirect:/verify-email?username=" + encode(user.getUsername());
        }

        model.addAttribute("username", username);
        model.addAttribute("email", email);
        return view;
    }

    private void syncRememberMeSession(HttpSession session) {
        if (session.getAttribute("userId") != null) {
            return;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof AppUserDetails user) {
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getUsername());
            session.setAttribute("role", user.getRole().name());
            session.setAttribute("avatarUrl", user.getAvatarUrl());
        }
    }

    private boolean sendVerificationCode(User user, String code) {
        try {
            emailService.sendVerificationCode(user.getEmail(), user.getUsername(), code);
            return true;
        } catch (MailException e) {
            log.error("Could not send verification email to {}", user.getEmail(), e);
            return false;
        }
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private String redirectForRole(String role) {
        return "ADMIN".equals(role) ? "redirect:/admin" : "redirect:/home";
    }
}
