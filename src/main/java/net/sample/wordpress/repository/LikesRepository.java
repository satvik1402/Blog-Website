package net.sample.wordpress.repository;

import net.sample.wordpress.entity.Blog;
import net.sample.wordpress.entity.Likes;
import net.sample.wordpress.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LikesRepository extends JpaRepository<Likes, Long> {
    int countByBlogAndLikes(Blog blog, int likes); // count likes or dislikes for a blog
    Optional<Likes> findByBlogAndUser(Blog blog, User user);
}
