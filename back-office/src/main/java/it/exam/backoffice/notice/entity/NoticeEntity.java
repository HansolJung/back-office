package it.exam.backoffice.notice.entity;

import java.util.HashSet;
import java.util.Set;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import it.exam.backoffice.common.entity.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "tb_notice")
public class NoticeEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int noId;

    private String title;

    private String contents;

    private String writer;

    private int readCount;

    @OneToMany(mappedBy = "notice", cascade = CascadeType.ALL, orphanRemoval = true)
    @Fetch(FetchMode.SUBSELECT)
    private Set<NoticeFileEntity> fileList;

    public void addFiles(NoticeFileEntity entity, boolean isUpdate) {
        if (fileList == null) {
            this.fileList = new HashSet<>();
        }

        entity.setNotice(this);
        fileList.add(entity);

        if (isUpdate) { // 만약 파일을 업데이트 했다면...
            this.preUpdate();  // notice 의 updateDate 갱신
        }
    }
}
