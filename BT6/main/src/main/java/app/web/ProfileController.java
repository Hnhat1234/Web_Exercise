package app.web;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import app.model.User;
import app.service.CloudinaryService;
import app.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
public class ProfileController {

    private static final Logger log = LoggerFactory.getLogger(ProfileController.class);

    private final UserService userService;
    private final CloudinaryService cloudinaryService;

    public ProfileController(UserService userService, CloudinaryService cloudinaryService) {
        this.userService = userService;
        this.cloudinaryService = cloudinaryService;
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        User user = userId == null ? null : userService.findById(userId).orElse(null);
        if (user == null) {
            session.invalidate();
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        return "profile";
    }

    @PostMapping("/profile/avatar")
    public String uploadAvatar(@RequestParam("image") MultipartFile image, HttpSession session,
            RedirectAttributes redirectAttributes) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }

        try {
            String avatarUrl = cloudinaryService.uploadAvatar(image);
            userService.updateAvatar(userId, avatarUrl);
            session.setAttribute("avatarUrl", avatarUrl);
            redirectAttributes.addFlashAttribute("message", "Avatar updated.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (IOException e) {
            log.error("Cloudinary upload failed for user {}", userId, e);
            redirectAttributes.addFlashAttribute("error",
                    "Could not upload the image. Please try again.");
        } catch (RuntimeException e) {
            log.error("Cloudinary rejected the upload for user {}", userId, e);
            redirectAttributes.addFlashAttribute("error",
                    "Could not upload the image. Check the Cloudinary configuration.");
        }

        return "redirect:/profile";
    }
}
