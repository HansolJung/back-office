package it.exam.backoffice.notice.dto;

import java.time.LocalDateTime;

import it.exam.backoffice.notice.entity.NoticeFileEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NoticeFileDTO {

    private int nfId;
    private String fileName;
    private String storedName;
    private String filePath;
    private Long fileSize;
    private LocalDateTime createDate;

    public static NoticeFileDTO of(NoticeFileEntity entity) {
        return NoticeFileDTO.builder()
            .nfId(entity.getNfId())
            .fileName(entity.getFileName())
            .storedName(entity.getStoredName())
            .filePath(entity.getFilePath())
            .fileSize(entity.getFileSize())
            .createDate(entity.getCreateDate())
            .build();
    }
}
