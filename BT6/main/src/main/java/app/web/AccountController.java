package app.web;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import app.model.User;
import app.service.EmailService;
import app.service.UserService;
import app.validation.InputChecks;

@Controller
public class AccountController {

    private static final Logger log = LoggerFactory.getLogger(AccountController.class);

    private final UserService userService;
    private final EmailService emailService;

    public AccountController(UserService userService, EmailService emailService) {
        this.userService = userService;
        this.emailService = emailService;
    }

    @GetMapping("/verify-email")
    public String verifyForm(@RequestParam(name = "username", required = false) String username,
            Model model) {
        model.addAttribute("username", username == null ? "" : username);
        return "verify-email";
    }

    @PostMapping("/verify-email")
    public String verify(@RequestParam String username, @RequestParam String otp, Model model) {
        username = username == null ? "" : username.trim();
        otp = otp == null ? "" : otp.trim();

        if (userService.verifyEmail(username, otp)) {
            return "redirect:/login?verified=1";
        }

        model.addAttribute("username", username);
        model.addAttribute("error", "Invalid or expired verification code.");
        return "verify-email";
    }

    @PostMapping("/verify-email/resend")
    public String resendVerification(@RequestParam String username,
            RedirectAttributes redirectAttributes) {
        String normalizedUsername = username == null ? "" : username.trim();

        Optional<String> code = userService.reissueVerificationCode(normalizedUsername);
        boolean sent = code.map(value -> userService.findByUsername(normalizedUsername)
                .map(user -> sendVerificationCode(user, value))
                .orElse(false))
                .orElse(false);

        if (sent) {
            redirectAttributes.addFlashAttribute("message",
                    "A new verification code has been sent.");
        } else {
            redirectAttributes.addFlashAttribute("error",
                    "Could not send a verification code. Check the account and mail configuration.");
        }
        return "redirect:/verify-email?username=" + encode(normalizedUsername);
    }

    @GetMapping("/forgot-password")
    public String forgotForm() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgot(@RequestParam(name = "email", required = false) String email,
            RedirectAttributes redirectAttributes) {
        String normalizedEmail = email == null ? "" : email.trim();

        if (InputChecks.isValidEmail(normalizedEmail)) {
            userService.createPasswordResetCode(normalizedEmail).ifPresent(code -> userService
                    .findByEmail(normalizedEmail)
                    .ifPresent(user -> sendPasswordResetCode(user, code)));
        }

        redirectAttributes.addFlashAttribute("message",
                "If that email is registered, a reset code has been sent.");
        return "redirect:/reset-password?email=" + encode(normalizedEmail);
    }

    @GetMapping("/reset-password")
    public String resetForm(@RequestParam(name = "email", required = false) String email,
            Model model) {
        model.addAttribute("email", email == null ? "" : email);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String reset(@RequestParam String email, @RequestParam String otp,
            @RequestParam String password, @RequestParam String confirmPassword, Model model) {
        email = email == null ? "" : email.trim();
        otp = otp == null ? "" : otp.trim();

        String error = null;
        if (!InputChecks.isValidPassword(password)) {
            error = "Password must be at least 6 characters.";
        } else if (!password.equals(confirmPassword)) {
            error = "Passwords do not match.";
        } else if (!userService.resetPassword(email, otp, password)) {
            error = "Invalid or expired reset code.";
        }

        if (error == null) {
            return "redirect:/login?reset=1";
        }

        model.addAttribute("email", email);
        model.addAttribute("error", error);
        return "reset-password";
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

    private void sendPasswordResetCode(User user, String code) {
        try {
            emailService.sendPasswordResetCode(user.getEmail(), code);
        } catch (MailException e) {
            log.error("Could not send password reset email to {}", user.getEmail(), e);
        }
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
