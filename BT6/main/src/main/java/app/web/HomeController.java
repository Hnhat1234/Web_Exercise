package app.web;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import app.model.Category;
import app.service.CategoryService;

import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

    private final CategoryService categoryService;

    public HomeController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/")
    public String index(HttpSession session) {
        if (session.getAttribute("userId") == null) {
            return "redirect:/login";
        }
        return "ADMIN".equals(session.getAttribute("role")) ? "redirect:/admin" : "redirect:/home";
    }

    @GetMapping("/home")
    public String home(HttpSession session, Model model) {
        model.addAttribute("username", session.getAttribute("username"));
        model.addAttribute("role", session.getAttribute("role"));
        return "home";
    }

    @GetMapping("/categories")
    public String categories(Model model,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "6") int size) {
        int currentPage = Math.max(page, 1) - 1;
        int pageSize = size < 1 ? 6 : size;
        Pageable pageable = PageRequest.of(currentPage, pageSize, Sort.by("name").ascending());

        Page<Category> result = categoryService.search(name, pageable);

        model.addAttribute("name", name);
        model.addAttribute("categories", result);
        model.addAttribute("currentPage", currentPage + 1);
        model.addAttribute("totalPages", result.getTotalPages());
        model.addAttribute("size", pageSize);
        return "user-categories";
    }
}
