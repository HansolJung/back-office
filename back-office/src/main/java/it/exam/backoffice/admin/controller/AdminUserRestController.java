package it.exam.backoffice.admin.controller;

import java.util.Map;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import it.exam.backoffice.admin.service.AdminUserService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class AdminUserRestController {

    private final AdminUserService userService;

    /**
     * 회원 리스트 가져오기
     * @param pageable 페이징 객체
     * @return
     * @throws Exception
     */
    @GetMapping("/admin/user")
    public ResponseEntity<Map<String, Object>> getUserList(@PageableDefault(page = 0, size = 10, 
            sort = "createDate", direction = Direction.DESC) Pageable pageable) throws Exception {
        
        Map<String, Object> resultMap = userService.getUserList(pageable);

        return new ResponseEntity<>(resultMap, HttpStatus.OK);
    }
}
