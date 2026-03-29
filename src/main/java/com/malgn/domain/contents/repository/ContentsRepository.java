package com.malgn.domain.contents.repository;

import com.malgn.domain.contents.entity.Contents;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ContentsRepository extends JpaRepository<Contents, Long> {

    @Query("SELECT c FROM Contents c WHERE :keyword IS NULL OR c.title LIKE %:keyword% OR c.description LIKE %:keyword%")
    Page<Contents> findByKeyword(@Param("keyword") String keyword, Pageable pageable);

    @Modifying(clearAutomatically = true)
    @Query("update Contents c set c.viewCount = c.viewCount + 1 where c.id = :id")
    void incrementViewCount(@Param("id") Long id);
}
