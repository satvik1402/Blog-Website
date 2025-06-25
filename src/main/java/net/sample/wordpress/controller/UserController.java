package net.sample.wordpress.controller;

import net.sample.wordpress.entity.Blog;
import net.sample.wordpress.entity.User;
import net.sample.wordpress.service.BlogService;
import net.sample.wordpress.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/user/home-page")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private BlogService blogService;

    @Autowired
    private net.sample.wordpress.service.JwtService jwtService;



    @GetMapping("/")
    public String homePage(Model model, jakarta.servlet.http.HttpServletRequest request) {
        List<Blog> blogs = blogService.getAllBlogs();
        model.addAttribute("blogs", blogs);

        // Extract current user ID from JWT cookie
        String jwtToken = null;
        if (request.getCookies() != null) {
            for (jakarta.servlet.http.Cookie cookie : request.getCookies()) {
                if ("jwt".equals(cookie.getName())) {
                    jwtToken = cookie.getValue();
                    break;
                }
            }
        }
        Long currentUserId = null;
        if (jwtToken != null) {
            currentUserId = jwtService.extractUserId(jwtToken);
        }
        model.addAttribute("currentUserId", currentUserId);
        return "home-page";
    }

    @GetMapping("/register-user")
    public String registerUser(Model model) {
        User user =new User();
        model.addAttribute("user", user);
        return "register-user";
    }
    @PostMapping("/user-saved")
    public String addUserToDatabase(Model model, @ModelAttribute User user)
    {
        model.addAttribute("user", user);
        userService.saveUser(user);
        return "user-saved";

    }
}
