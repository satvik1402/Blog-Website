package net.sample.wordpress.service;

import net.sample.wordpress.entity.Blog;
import net.sample.wordpress.entity.Likes;
import net.sample.wordpress.entity.User;
import net.sample.wordpress.repository.LikesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class LikesService {
    @Autowired
    private LikesRepository likesRepository;

    public void setLikeStatus(User user, Blog blog) {
        Optional<Likes> existingLike = likesRepository.findByBlogAndUser(blog, user);
        if (existingLike.isPresent()) {
            Likes like = existingLike.get();
            // Toggle: if currently liked (1), set to dislike (0); otherwise, set to like (1)
            like.setLikes(like.getLikes() == 1 ? 0 : 1);
            likesRepository.save(like);
        } else {
            Likes like = new Likes();
            like.setUser(user);
            like.setBlog(blog);
            like.setLikes(1); // First click is like
            likesRepository.save(like);
        }
    }

    public int countLikesForBlog(Blog blog) {
        return likesRepository.countByBlogAndLikes(blog, 1);
    }

    public boolean userLikedBlog(User user, Blog blog) {
        Optional<Likes> like = likesRepository.findByBlogAndUser(blog, user);
        return like.isPresent() && like.get().getLikes() == 1;
    }
}
