package net.sample.wordpress.service;

import net.sample.wordpress.entity.Blog;
import net.sample.wordpress.entity.Comments;
import net.sample.wordpress.entity.User;
import net.sample.wordpress.repository.CommentsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentsService {
    @Autowired
    private CommentsRepository commentsRepository;

    public Comments saveComment(Comments comment) {
        return commentsRepository.save(comment);
    }

    public List<Comments> getCommentsByBlog(Blog blog) {
        return commentsRepository.findAllByBlog_BlogId(blog.getBlogId());
    }

    public List<Comments> getCommentsByUser(User user) {
        return commentsRepository.findAllByUser_UserId(user.getUserId());
    }
}
