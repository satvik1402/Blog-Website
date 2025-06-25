package net.sample.wordpress.repository;

import net.sample.wordpress.entity.Blog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BlogRepository extends JpaRepository<Blog, Long> {
    @Query("SELECT b FROM Blog b JOIN FETCH b.user WHERE b.user.userId = :userId")
    List<Blog> findAllByUser_UserId(@Param("userId") Long userId);

    @Query("SELECT DISTINCT b.user.userId FROM Blog b")
    List<Long> findAllUserIds();

}
