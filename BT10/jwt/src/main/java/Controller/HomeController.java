package Controller;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import Model.User;
import Service.AuthService;

import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

    private final AuthService authService;

    public HomeController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping({"/", "/home"})
    public String home(HttpSession session, Model model) {
        String accessToken = (String) session.getAttribute("token");
        Optional<User> user = accessToken == null
                ? Optional.empty()
                : authService.userForToken(accessToken);

        if (user.isEmpty()) {
            session.invalidate();
            return "redirect:/login";
        }

        model.addAttribute("username", user.get().getUsername());
        model.addAttribute("email", user.get().getEmail());
        return "home";
    }
}
