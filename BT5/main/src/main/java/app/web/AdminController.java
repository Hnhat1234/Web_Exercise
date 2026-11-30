package app.web;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import app.model.Category;
import app.model.User;
import app.service.CategoryService;
import app.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AdminController {

    private final UserService userService;
    private final CategoryService categoryService;

    public AdminController(UserService userService, CategoryService categoryService) {
        this.userService = userService;
        this.categoryService = categoryService;
    }

    @GetMapping("/admin")
    public String dashboard(HttpSession session, Model model,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "3") int size) {
        return showUsers(session, model, null, page, size);
    }

    @GetMapping("/search/username")
    public String search(HttpSession session, Model model,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "3") int size) {
        return showUsers(session, model, name, page, size);
    }

    private String showUsers(HttpSession session, Model model, String name, int page, int size) {
        int currentPage = Math.max(page, 1) - 1;
        int pageSize = size < 1 ? 3 : size;
        Pageable pageable = PageRequest.of(currentPage, pageSize, Sort.by("id").ascending());

        Page<User> result = StringUtils.hasText(name)
                ? userService.findByNameContaining(name.trim(), pageable)
                : userService.findAll(pageable);

        model.addAttribute("username", session.getAttribute("username"));
        model.addAttribute("name", name);
        model.addAttribute("users", result);
        model.addAttribute("currentPage", currentPage + 1);
        model.addAttribute("totalPages", result.getTotalPages());
        model.addAttribute("size", pageSize);
        return "admin";
    }

    @GetMapping("/admin/categories")
    public String categories(HttpSession session, Model model,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "3") int size) {
        int currentPage = Math.max(page, 1) - 1;
        int pageSize = size < 1 ? 3 : size;
        Pageable pageable = PageRequest.of(currentPage, pageSize, Sort.by("id").ascending());

        Page<Category> result = categoryService.search(name, pageable);

        model.addAttribute("username", session.getAttribute("username"));
        model.addAttribute("name", name);
        model.addAttribute("categories", result);
        model.addAttribute("currentPage", currentPage + 1);
        model.addAttribute("totalPages", result.getTotalPages());
        model.addAttribute("size", pageSize);
        return "categories";
    }

    @GetMapping("/admin/categories/new")
    public String newCategory(HttpSession session, Model model) {
        model.addAttribute("username", session.getAttribute("username"));
        model.addAttribute("category", new Category());
        return "category-form";
    }

    @PostMapping("/admin/categories")
    public String createCategory(HttpSession session, Model model,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "description", required = false) String description,
            RedirectAttributes redirectAttributes) {
        name = name == null ? "" : name.trim();
        description = description == null ? "" : description.trim();

        if (!StringUtils.hasText(name)) {
            return categoryFormError(session, model, null, name, description,
                    "Category name is required.");
        }
        if (categoryService.nameTaken(name)) {
            return categoryFormError(session, model, null, name, description,
                    "That category name already exists.");
        }

        categoryService.create(name, description);
        redirectAttributes.addFlashAttribute("message", "Category created.");
        return "redirect:/admin/categories";
    }

    @GetMapping("/admin/categories/{id}/edit")
    public String editCategory(@PathVariable Long id, HttpSession session, Model model,
            RedirectAttributes redirectAttributes) {
        Optional<Category> category = categoryService.findById(id);
        if (category.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Category not found.");
            return "redirect:/admin/categories";
        }

        model.addAttribute("username", session.getAttribute("username"));
        model.addAttribute("category", category.get());
        model.addAttribute("categoryId", id);
        return "category-form";
    }

    @PostMapping("/admin/categories/{id}")
    public String updateCategory(@PathVariable Long id, HttpSession session, Model model,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "description", required = false) String description,
            RedirectAttributes redirectAttributes) {
        name = name == null ? "" : name.trim();
        description = description == null ? "" : description.trim();

        if (categoryService.findById(id).isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Category not found.");
            return "redirect:/admin/categories";
        }
        if (!StringUtils.hasText(name)) {
            return categoryFormError(session, model, id, name, description,
                    "Category name is required.");
        }
        if (categoryService.nameTakenByOther(name, id)) {
            return categoryFormError(session, model, id, name, description,
                    "That category name already exists.");
        }

        categoryService.update(id, name, description);
        redirectAttributes.addFlashAttribute("message", "Category updated.");
        return "redirect:/admin/categories";
    }

    @PostMapping("/admin/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (categoryService.findById(id).isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Category not found.");
        } else {
            categoryService.delete(id);
            redirectAttributes.addFlashAttribute("message", "Category deleted.");
        }
        return "redirect:/admin/categories";
    }

    private String categoryFormError(HttpSession session, Model model, Long id,
            String name, String description, String error) {
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);

        model.addAttribute("username", session.getAttribute("username"));
        model.addAttribute("category", category);
        model.addAttribute("error", error);
        if (id != null) {
            model.addAttribute("categoryId", id);
        }
        return "category-form";
    }
}
