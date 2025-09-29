package it.exam.backoffice.notice.dto;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.annotation.JsonFormat;

import it.exam.backoffice.notice.entity.NoticeEntity;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

public class NoticeDTO {

    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    public static class Response {
        private int noId;
		private String title;
		private String writer;
		private int readCount;
		private int likeCount;
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
		private LocalDateTime createDate;
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
		private LocalDateTime updateDate;

        public static Response of(NoticeEntity entity) {
            return Response.builder()
                .noId(entity.getNoId())
                .title(entity.getTitle())
                .writer(entity.getWriter())
                .readCount(entity.getReadCount())
                .createDate(entity.getCreateDate())
                .updateDate(entity.getUpdateDate())
                .build();
        }

        // 마지막 수정날짜
        public LocalDateTime getModifiedDate() {
            //return this.updateDate == null ? this.createDate : this.updateDate;
            return this.updateDate;
        }
    }

    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    public static class Detail {
        private int noId;
		private String title;
        private String contents;
		private String writer;
		private int readCount;
		private LocalDateTime createDate;
		private LocalDateTime updateDate;
        private List<NoticeFileDTO> fileList;

        public static Detail of(NoticeEntity entity) {

            // 파일 엔티티를 파일 DTO 로 객체 변환
            // 바로 이때 파일 리스트가 SELECT 된다.
            List<NoticeFileDTO> fileList = 
                entity.getFileList().stream().map(NoticeFileDTO::of).toList();

            return Detail.builder()
                .noId(entity.getNoId())
                .title(entity.getTitle())
                .contents(entity.getContents())
                .writer(entity.getWriter())
                .readCount(entity.getReadCount())
                .fileList(fileList)
                .createDate(entity.getCreateDate())
                .updateDate(entity.getUpdateDate())
                .build();
        }

        // 마지막 수정날짜
        public LocalDateTime getModifiedDate() {
            //return this.updateDate == null ? this.createDate : this.updateDate;
            return this.updateDate;
        }
    }

    @Data
	public static class Request {
		private int noId;

        @NotBlank(message = "제목은 필수 항목입니다.")
		private String title;

        @NotBlank(message = "내용은 필수 항목입니다.")
		private String contents;
		private String writer;
		
		// 첨부파일
		private MultipartFile file;
	}
}
