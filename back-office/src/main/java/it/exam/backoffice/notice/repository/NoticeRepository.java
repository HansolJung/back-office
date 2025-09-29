package it.exam.backoffice.notice.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import it.exam.backoffice.notice.entity.NoticeEntity;

public interface NoticeRepository extends JpaRepository<NoticeEntity, Integer> {

    // fetch join 사용해서 N + 1 문제 해결
    @Query(value = """
        select n from NoticeEntity n left join fetch n.fileList where n.noId =:noId
        """)
    Optional<NoticeEntity> getNotice(@Param("noId") int noId);
}
