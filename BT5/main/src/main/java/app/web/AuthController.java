package app.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import app.model.Role;
import app.model.User;
import app.service.UserService;
import app.validation.InputChecks;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    private final UserService userService;
    private final String adminAccessCode;

    public AuthController(UserService userService,
                          @Value("${app.admin.access-code}") String adminAccessCode) {
        this.userService = userService;
        this.adminAccessCode = adminAccessCode;
    }

    @GetMapping("/login")
    public String loginForm(HttpSession session) {
        if (session.getAttribute("userId") != null) {
            return redirectForRole((String) session.getAttribute("role"));
        }
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {
        username = username == null ? "" : username.trim();

        if (InputChecks.isBlank(username) || password == null || password.isEmpty()) {
            model.addAttribute("error", "Please enter your username and password.");
            return "login";
        }

        User user = userService.authenticate(username, password);
        if (user == null) {
            model.addAttribute("error", "Invalid username or password.");
            return "login";
        }

        session.setAttribute("userId", user.getId());
        session.setAttribute("username", user.getUsername());
        session.setAttribute("role", user.getRole().name());
        return redirectForRole(user.getRole().name());
    }

    @GetMapping("/register")
    public String registerForm() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String email,
                           @RequestParam String password,
                           Model model) {
        return createAccount(username, email, password, Role.USER, "register", model);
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
                                Model model) {
        if (accessCode == null || !accessCode.equals(adminAccessCode)) {
            model.addAttribute("error", "Invalid admin access code.");
            model.addAttribute("username", username);
            model.addAttribute("email", email);
            return "admin-register";
        }
        return createAccount(username, email, password, Role.ADMIN, "admin-register", model);
    }

    @RequestMapping(value = "/logout", method = {RequestMethod.GET, RequestMethod.POST})
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    private String createAccount(String username, String email, String password, Role role,
                                 String view, Model model) {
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
            userService.register(username, email, password, role);
            return "redirect:/login?registered=1";
        }

        model.addAttribute("username", username);
        model.addAttribute("email", email);
        return view;
    }

    private String redirectForRole(String role) {
        return "ADMIN".equals(role) ? "redirect:/admin" : "redirect:/home";
    }
}
