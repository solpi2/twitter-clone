package com.example.backend.repository;

import com.example.backend.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    /**
     * N+1 문제를 해결하기 위해 fetch join 사용.
     * 게시물 목록을 조회할 때 작성자 정보도 함께 가져온다. (최신순 정렬)
     */
    @Query(value = "SELECT p FROM Post p JOIN FETCH p.author",
            countQuery = "SELECT count(p) FROM Post p")
    Page<Post> findAllWithAuthor(Pageable pageable);

    @Query("SELECT DISTINCT p FROM Post p " +
            "JOIN FETCH p.author " +
            "LEFT JOIN FETCH p.likes " +
            "WHERE p.id = :postId")
    Optional<Post> findByIdWithAuthorAndLikes(@Param("postId") Long postId);

    @Query(value = "SELECT p FROM Post p JOIN FETCH p.author WHERE p.author.id = :userId",
            countQuery = "SELECT count(p) FROM Post p WHERE p.author.id = :userId")
    Page<Post> findByAuthorId(@Param("userId") Long userId, Pageable pageable);
}

