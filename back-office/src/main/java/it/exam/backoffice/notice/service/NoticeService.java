package it.exam.backoffice.notice.service;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.exam.backoffice.common.dto.PageVO;
import it.exam.backoffice.common.utils.FileUtils;
import it.exam.backoffice.notice.dto.NoticeDTO;
import it.exam.backoffice.notice.dto.NoticeFileDTO;
import it.exam.backoffice.notice.entity.NoticeEntity;
import it.exam.backoffice.notice.entity.NoticeFileEntity;
import it.exam.backoffice.notice.repository.NoticeFileRepository;
import it.exam.backoffice.notice.repository.NoticeRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NoticeService {

    @Value("${server.file.upload.path}")
    private String filePath;

    private final NoticeRepository noticeRepository;
    private final NoticeFileRepository fileRepository;
    private final FileUtils fileUtils;

    /**
     * 게시글 리스트 가져오기
     * @param pageable 페이징 정보
     * @return
     * @throws Exception
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getNoticeList(Pageable pageable) throws Exception {
        Map<String, Object> resultMap = new HashMap<>();

        Page<NoticeEntity> entityList = noticeRepository.findAll(pageable);
        List<NoticeDTO.Response> dtoList = entityList.getContent().stream().map(NoticeDTO.Response::of).toList(); 

        PageVO pageVO = new PageVO();
        pageVO.setData(entityList.getNumber(), (int) entityList.getTotalElements());

        resultMap.put("total", entityList.getTotalElements());
        resultMap.put("page", entityList.getNumber());
        resultMap.put("content", dtoList);
        resultMap.put("pageHTML", pageVO.pageHTML());

        return resultMap;
    }

    /**
     * 게시글 상세정보 가져오기
     * @param noId 게시글 아이디
     * @return
     * @throws Exception
     */
    @Transactional(readOnly = true)
    public NoticeDTO.Detail getNotice(int noId) throws Exception {
        return NoticeDTO.Detail.of(noticeRepository.getNotice(noId)
            .orElseThrow(()-> new RuntimeException("게시글 없음")));
    }

    /**
     * 게시글 쓰기
     * @param request
     * @return
     * @throws Exception
     */
    @Transactional
    public Map<String, Object> writeNotice(NoticeDTO.Request request) throws Exception {
        Map<String, Object> resultMap = new HashMap<>();

        // 물리적으로 파일을 저장
        Map<String, Object> fileMap = fileUtils.uploadFiles(request.getFile(), filePath);

        NoticeEntity entity = new NoticeEntity();
        entity.setTitle(request.getTitle());
        entity.setContents(request.getContents());
        entity.setWriter(request.getWriter());

        // 파일이 있을 경우에만 파일 엔티티 생성
        if (fileMap != null) {  
            NoticeFileEntity fileEntity = new NoticeFileEntity();
            fileEntity.setFileName(fileMap.get("fileName").toString());
            fileEntity.setStoredName(fileMap.get("storedFileName").toString());
            fileEntity.setFilePath(fileMap.get("filePath").toString());
            fileEntity.setFileSize(request.getFile().getSize());
            fileEntity.setCreateDate(LocalDateTime.now());  // 파일 엔티티는 BaseEntity 를 상속하지 않기 때문에 등록 일자를 직접 만들어줘야함
            entity.addFiles(fileEntity, false);  // 게시글 엔티티와 파일 엔티티 관계를 맺어줌
        }

        noticeRepository.save(entity);

        resultMap.put("resultCode", 200);
        resultMap.put("resultMsg", "OK");

        return resultMap;
    }


    /**
     * 게시글 수정
     * @param request
     * @return
     * @throws Exception
     */
    @Transactional
    public Map<String, Object> updateNotice(NoticeDTO.Request request) throws Exception {
        Map<String, Object> resultMap = new HashMap<>();

        // 1. 수정하기 위해 기존 정보를 불러온다 
        NoticeEntity entity = noticeRepository.getNotice(request.getNoId())   
            .orElseThrow(()-> new RuntimeException("게시글 없음"));

        entity.setTitle(request.getTitle());
        entity.setContents(request.getContents());

        NoticeDTO.Detail detail = NoticeDTO.Detail.of(entity);
        
        // 2. 업로드 할 파일이 있으면 업로드
        if (request.getFile() != null && !request.getFile().isEmpty()) {

            // 2-1. 파일 업로드
            Map<String, Object> fileMap = fileUtils.uploadFiles(request.getFile(), filePath);

            entity.getFileList().clear();  // 기존 파일 목록 비우기
            
            // 2-2. 파일 등록
            // 파일이 있을 경우에만 파일 엔티티 생성
            if (fileMap != null) {  
                NoticeFileEntity fileEntity = new NoticeFileEntity();
                fileEntity.setFileName(fileMap.get("fileName").toString());
                fileEntity.setStoredName(fileMap.get("storedFileName").toString());
                fileEntity.setFilePath(fileMap.get("filePath").toString());
                fileEntity.setFileSize(request.getFile().getSize());
                fileEntity.setCreateDate(LocalDateTime.now());

                // 파일만 수정했을 경우에도 게시글 entity 의 updateDate 를 갱신하기 위해서 isUpdate 값을 true 로 줌.
                entity.addFiles(fileEntity, true);  // 게시글 엔티티와 파일 엔티티 관계를 맺어줌
            }
        }

        noticeRepository.save(entity);

        if (request.getFile() != null && !request.getFile().isEmpty()) {
            // 2-3. 기존 파일 삭제 (작업 도중 DB에 문제가 생길 수도 있기 때문에 물리적 파일 삭제는 제일 마지막에 진행)
            // 게시글 상세 정보 DTO 가 가지고 있는 파일 DTO 리스트 순회
            if (detail.getFileList() != null && detail.getFileList().size() > 0) {
                for (NoticeFileDTO fileDTO : detail.getFileList()) {	
                    // 파일 정보
                    String fullPath = fileDTO.getFilePath() + fileDTO.getStoredName();

                    File file = new File(fullPath);

                    if (!file.exists()) {
                        throw new RuntimeException("파일이 경로에 없음");
                    }

                    // 실제 파일 삭제
                    fileUtils.deleteFile(fullPath);
                }
            }
        }

        resultMap.put("resultCode", 200);
        resultMap.put("resultMsg", "OK");

        return resultMap;
    }

    /**
     * 게시글 삭제
     * @param noId 게시글 아이디
     * @param request
     * @return
     * @throws Exception
     */
    @Transactional
    public Map<String, Object> deleteNotice(int noId) throws Exception {
        Map<String, Object> resultMap = new HashMap<>();

        NoticeEntity entity = noticeRepository.getNotice(noId)   // fetch join 을 사용한 getNotice 메서드 호출
            .orElseThrow(()-> new RuntimeException("게시글 없음"));
        
        NoticeDTO.Detail detail = NoticeDTO.Detail.of(entity);

        // 게시글 삭제. cascade = CascadeType.ALL, orphanRemoval = true 옵션으로 인해 파일 엔티티까지 같이 지워짐.
        noticeRepository.delete(entity);

        // 실제 파일 삭제는 제일 마지막에 진행
        if (detail.getFileList() != null && detail.getFileList().size() > 0) {
            for (NoticeFileDTO fileDTO : detail.getFileList()) {
                String fullPath = fileDTO.getFilePath() + fileDTO.getStoredName();
                File file = new File(fullPath);

                if (!file.exists()) {
                    throw new RuntimeException("파일이 경로에 없음");
                }

                // 실제 파일 삭제
                fileUtils.deleteFile(fullPath);
            }
        }

        resultMap.put("resultCode", 200);
        resultMap.put("resultMsg", "OK");

        return resultMap;
    }

    /**
     * 파일 다운로드
     * @param nfId 파일 아이디
     * @return
     * @throws Exception
     */
    public ResponseEntity<Resource> downloadFile(int nfId) throws Exception {
        // http 헤더 객체
        HttpHeaders header = new HttpHeaders();
        Resource resource = null;

        // 파일 정보 
        NoticeFileDTO fileDTO = NoticeFileDTO.of(fileRepository.findById(nfId)
                .orElseThrow(()-> new RuntimeException("파일 없음")));
        
        String fullPath = fileDTO.getFilePath() + fileDTO.getStoredName();
        String fileName = fileDTO.getFileName();  // 다운로드할 때 사용

        File file = new File(fullPath);

        if (!file.exists()) {
            throw new RuntimeException("파일이 경로에 없음");
        }

        // 파일 타입 > NIO 를 이용한 타입 찾기
        String mimeType = Files.probeContentType(Paths.get(file.getAbsolutePath()));

        if (mimeType == null) {
            mimeType = "application/octet-stream";  // 기본 바이너리 파일
        }

        // 리소스 객체에 url을 통해서 전송할 파일 저장
        resource = new FileSystemResource(file);

        // http 응답에서 브라우저가 콘텐츠를 처리하는 방식
        // inline > 브라우저 바에서 처리 > 다운로드가 아니라 브라우저에서 열기
        // attachment > 다운로드
        header.setContentDisposition(
            ContentDisposition.builder("attachment")
                .filename(fileName, StandardCharsets.UTF_8) 
                .build()
        );

        // mimeType 설정
        header.setContentType(MediaType.parseMediaType(mimeType));
        header.setContentLength(fileDTO.getFileSize());

        // 캐시 설정
        header.setCacheControl("no-cache, no-store, must-revalidate");
        header.set("Pragma", "no-cache");  // old browser 호환
        header.set("Expires", "0");  // 즉시 삭제

        return new ResponseEntity<>(resource, header, HttpStatus.OK);
    }


    /**
     * 파일 삭제
     * @param nfId 파일 아이디
     * @return
     * @throws Exception
     */
    @Transactional
    public Map<String, Object> deleteFile(int nfId) throws Exception {
        Map<String, Object> resultMap = new HashMap<>();
        
        // 파일 정보 
        NoticeFileEntity fileEntity = fileRepository.findById(nfId)
                .orElseThrow(()-> new RuntimeException("파일정보 DB에 없음"));

        NoticeFileDTO fileDTO = NoticeFileDTO.of(fileEntity);

        String fullPath = fileDTO.getFilePath() + fileDTO.getStoredName();
        
        // 파일 DB에서 삭제
        fileRepository.delete(fileEntity);

        // 게시글 엔티티 updateDate 갱신하기
        NoticeEntity noticeEntity = fileEntity.getNotice();
        noticeEntity.preUpdate();

        File file = new File(fullPath);
        if (!file.exists()) {
            throw new RuntimeException("파일이 경로에 없음");
        }

        // 실제 파일 삭제
        fileUtils.deleteFile(fullPath);

        resultMap.put("resultCode", 200);
        resultMap.put("resultMsg", "OK");

        return resultMap;
    }
}
