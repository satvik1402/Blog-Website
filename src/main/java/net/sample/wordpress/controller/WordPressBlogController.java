package net.sample.wordpress.controller;

import jakarta.servlet.http.Cookie;
import net.sample.wordpress.entity.Blog;
import net.sample.wordpress.entity.User;
import net.sample.wordpress.service.BlogService;
import net.sample.wordpress.service.JwtService;
import net.sample.wordpress.service.UserService;
import net.sample.wordpress.service.LikesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


import java.util.*;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/user/home-page")
public class WordPressBlogController {

    @Autowired
    private UserService userService;

    @Autowired
    private BlogService blogService;

    @Autowired
    JwtService jwtService;

    @Autowired
    private LikesService likesService;

    @Autowired
    private net.sample.wordpress.service.CommentsService commentsService;

    @GetMapping("/add-blog/")
    public String addBlog(Model model, HttpServletRequest request) {
        String jwtToken = extractJwtFromCookies(request);
        if (jwtToken == null) {
            return "redirect:/login";
        }
        Long userId = jwtService.extractUserId(jwtToken);
        User user = userService.findById(userId);

        if (user == null) {
            return "user-not-found";
        }
        Blog blog = new Blog();
        model.addAttribute("user", user);
        model.addAttribute("userId", userId);
        model.addAttribute("blog", blog);
        return "add-blog";
    }

    @PostMapping("/blog/save/{userId}")
    public String saveBlog(@ModelAttribute Blog blog,
                          @PathVariable Long userId,
                          @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) {
        User user = userService.findById(userId);
        if (user == null) {
            return "user-not-found";
        }
        blog.setUser(user);
        // Set creation date if not already set
        if (blog.getCreatedDate() == null) {
            blog.setCreatedDate(new java.util.Date());
        }
        // Handle image upload
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                String uploadsDir = System.getProperty("user.dir") + "/uploads/";
                java.io.File dir = new java.io.File(uploadsDir);
                if (!dir.exists()) dir.mkdirs();
                String fileName = java.util.UUID.randomUUID() + "_" + imageFile.getOriginalFilename();
                String filePath = uploadsDir + fileName;
                imageFile.transferTo(new java.io.File(filePath));
                blog.setImagePath("/uploads/" + fileName);
            } catch (Exception e) {
                e.printStackTrace();
                // Optionally add error handling
            }
        }
        blogService.saveBlog(blog);
        return "redirect:/user/home-page/show-all-blogs";
    }

    // Serve uploaded images statically
    @GetMapping("/uploads/{filename:.+}")
    @ResponseBody
    public org.springframework.core.io.Resource serveImage(@PathVariable String filename) {
        try {
            java.nio.file.Path file = java.nio.file.Paths.get(System.getProperty("user.dir") + "/uploads/", filename);
            org.springframework.core.io.Resource resource = new org.springframework.core.io.UrlResource(file.toUri());
            if (resource.exists() || resource.isReadable()) {
                return resource;
            } else {
                throw new RuntimeException("Could not read file: " + filename);
            }
        } catch (Exception e) {
            throw new RuntimeException("Could not read file: " + filename, e);
        }
    }

    @GetMapping("/show-all-blogs")
    public String showAllBlogs(Model model, HttpServletRequest request) {
        List<Blog> blogList = blogService.getAllBlogs();
        List<Long> userIds = new ArrayList<>();
        Set<Long> uniqueValues = new HashSet<>();
        Map<Long, Integer> blogLikes = new HashMap<>();
        Map<Long, Boolean> userLiked = new HashMap<>();
        Map<Long, List<net.sample.wordpress.entity.Comments>> blogComments = new HashMap<>();

        // Get current user from JWT
        String jwtToken = extractJwtFromCookies(request);
        Long currentUserId = null;
        if (jwtToken != null) {
            currentUserId = jwtService.extractUserId(jwtToken);
        }
        User currentUser = (currentUserId != null) ? userService.findById(currentUserId) : null;

        for (Blog blog : blogList) {
            Long userId = blog.getUser().getUserId();
            if (uniqueValues.add(userId)) {
                userIds.add(userId);
            }
            blogLikes.put(blog.getBlogId(), likesService.countLikesForBlog(blog));
            // Check if current user liked this blog
            if (currentUser != null) {
                userLiked.put(blog.getBlogId(), likesService.userLikedBlog(currentUser, blog));
            } else {
                userLiked.put(blog.getBlogId(), false);
            }
            blogComments.put(blog.getBlogId(), commentsService.getCommentsByBlog(blog));
        }
        List<User> users = userService.findAllById(userIds);
        Map<Long, String> userIdToUsername = users.stream()
                .collect(Collectors.toMap(User::getUserId, User::getUsername));
        model.addAttribute("blogList", blogList);
        model.addAttribute("usernames", userIdToUsername);
        model.addAttribute("blogLikes", blogLikes);
        model.addAttribute("userLiked", userLiked);
        model.addAttribute("currentUserId", currentUserId);
        model.addAttribute("blogComments", blogComments);
        return "show-all-blogs";
    }

    @GetMapping("/show-blog/{userId}")
    public String showUserBlog(@PathVariable long userId, Model model, HttpServletRequest request) {
        User user = userService.findById(userId);
        if (user == null) {
            return "user-not-found";
        }
        List<Blog> blogList = user.getBlogs();
        Map<Long, Integer> blogLikes = new HashMap<>();
        Map<Long, List<net.sample.wordpress.entity.Comments>> blogComments = new HashMap<>();
        for (Blog blog : blogList) {
            blogLikes.put(blog.getBlogId(), likesService.countLikesForBlog(blog));
            blogComments.put(blog.getBlogId(), commentsService.getCommentsByBlog(blog));
        }
        // Extract current logged-in user ID from JWT in cookies
        String jwtToken = extractJwtFromCookies(request);
        Long currentUserId = null;
        if (jwtToken != null) {
            currentUserId = jwtService.extractUserId(jwtToken);
        }
        model.addAttribute("currentUserId", currentUserId);
        model.addAttribute("blogList", blogList);
        model.addAttribute("blogLikes", blogLikes);
        model.addAttribute("blogComments", blogComments);
        return "show-blog";
    }

    @PostMapping("/delete-blog/{blogId}")
public String deleteBlog(@PathVariable Long blogId, HttpServletRequest request, RedirectAttributes redirectAttributes) {
    String jwtToken = extractJwtFromCookies(request);
    }

    @PostMapping("/like-blog/{blogId}")
    @ResponseBody
    public Map<String, Object> likeBlog(@PathVariable Long blogId, HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        String jwtToken = extractJwtFromCookies(request);
        if (jwtToken == null) {
            response.put("success", false);
            response.put("message", "Not authenticated");
            return response;
        }
        Long userId = jwtService.extractUserId(jwtToken);
        User user = userService.findById(userId);
        Blog blog = blogService.getAllBlogs().stream()
                .filter(b -> Objects.equals(b.getBlogId(), blogId))
                .findFirst().orElse(null);

        if (user != null && blog != null) {
            likesService.setLikeStatus(user, blog);
            int newLikeCount = likesService.countLikesForBlog(blog);
            boolean liked = likesService.userLikedBlog(user, blog);
            response.put("success", true);
            response.put("liked", liked);
            response.put("newLikeCount", newLikeCount);
        } else {
            response.put("success", false);
            response.put("message", "User or blog not found");
        }
        return response;
    }

@PostMapping("/add-comment/{blogId}")
@ResponseBody
public Map<String, Object> addComment(@PathVariable Long blogId, @RequestParam("userId") Long userId, @RequestParam("comment") String commentText) {
    Map<String, Object> response = new HashMap<>();
    Blog blog = blogService.getAllBlogs().stream()
        .filter(b -> Objects.equals(b.getBlogId(), blogId))
        .findFirst().orElse(null);
    User user = userService.findById(userId);
    if (blog != null && user != null && commentText != null && !commentText.trim().isEmpty()) {
        net.sample.wordpress.entity.Comments comment = new net.sample.wordpress.entity.Comments();
        comment.setBlog(blog);
        comment.setUser(user);
        comment.setComment(commentText);
        commentsService.saveComment(comment);
        // Build HTML for the new comment
        String commentHtml = "<li class='list-group-item'><strong>" + user.getUsername() + "</strong>: <span>" + commentText + "</span></li>";
        response.put("success", true);
        response.put("commentHtml", commentHtml);
    } else {
        response.put("success", false);
        response.put("message", "Invalid comment or user");
    }
    return response;
}


    private String extractJwtFromCookies(HttpServletRequest request) {
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("jwt".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }
}