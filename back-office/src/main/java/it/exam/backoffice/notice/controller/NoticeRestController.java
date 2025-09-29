package it.exam.backoffice.notice.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.core.io.Resource;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import it.exam.backoffice.notice.dto.NoticeDTO;
import it.exam.backoffice.notice.service.NoticeService;
import it.exam.backoffice.security.dto.UserSecureDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class NoticeRestController {
    
    private final NoticeService noticeService;

    /**
     * 게시글 리스트 가져오기
     * @param pageable
     * @return
     * @throws Exception
     */
    @GetMapping("/notice/list")
    public ResponseEntity<Map<String, Object>> getNoticeList(@PageableDefault(page = 0, size = 10,
        sort = "noId", direction = Direction.DESC) Pageable pageable) throws Exception {

        Map<String, Object> resultMap = noticeService.getNoticeList(pageable);
        
        return new ResponseEntity<>(resultMap, HttpStatus.OK);
    }

    /**
     * 게시글 작성하기
     * @param request
     * @return
     * @throws Exception
     */
    @PostMapping("/notice")
    public ResponseEntity<Map<String, Object>> writeNotice(@Valid @ModelAttribute NoticeDTO.Request request,
            @AuthenticationPrincipal UserSecureDTO user) throws Exception {

        Map<String, Object> resultMap = new HashMap<>();
        HttpStatus status = HttpStatus.OK;
        
        // 로그인 사용자 아이디 얻어와서 글쓴이로 등록
        request.setWriter(user.getUserId());
        resultMap = noticeService.writeNotice(request);

        return new ResponseEntity<>(resultMap, status);
    }

    /**
     * 게시글 수정하기
     * @param request
     * @return
     * @throws Exception
     */
    @PutMapping("/notice")
    public ResponseEntity<Map<String, Object>> updateNotice(@Valid @ModelAttribute NoticeDTO.Request request) throws Exception {

        Map<String, Object> resultMap = new HashMap<>();
        HttpStatus status = HttpStatus.OK;

        resultMap = noticeService.updateNotice(request);

        return new ResponseEntity<>(resultMap, status);
    }

    /**
     * 게시글 삭제하기
     * @param noId 게시글 아이디
     * @return
     * @throws Exception
     */
    @DeleteMapping("/notice/{noId}")
    public ResponseEntity<Map<String, Object>> deleteNotice(@PathVariable(name = "noId") int noId) throws Exception {

        Map<String, Object> resultMap = new HashMap<>();
        HttpStatus status = HttpStatus.OK;

        resultMap = noticeService.deleteNotice(noId);

        return new ResponseEntity<>(resultMap, status);
    }

    /**
     * 파일 다운로드 하기
     * @param nfId 파일 아이디
     * @return
     * @throws Exception
     */
    @GetMapping("/notice/file/{nfId}")
    public ResponseEntity<Resource> downloadFile(@PathVariable(name = "nfId") int nfId) throws Exception {
        return noticeService.downloadFile(nfId);
    }

    /**
     * 파일 삭제하기
     * @param nfId 파일 아이디
     * @return
     * @throws Exception
     */
    @DeleteMapping("/notice/file/{nfId}")
    public ResponseEntity<Map<String, Object>> deleteFile(@PathVariable(name = "nfId") int nfId) throws Exception {
        Map<String, Object> resultMap = new HashMap<>();
        HttpStatus status = HttpStatus.OK;

        resultMap = noticeService.deleteFile(nfId);

        return new ResponseEntity<>(resultMap, status);
    }
}
