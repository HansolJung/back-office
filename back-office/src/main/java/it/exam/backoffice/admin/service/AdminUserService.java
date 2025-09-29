package it.exam.backoffice.admin.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import it.exam.backoffice.admin.dto.AdminUserDTO;
import it.exam.backoffice.common.dto.PageVO;
import it.exam.backoffice.user.entity.UserEntity;
import it.exam.backoffice.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UserRepository userRepository;

    /**
     * 회원 리스트 가져오기
     * @param pageable 페이징 객체
     * @return
     * @throws Exception
     */
    @Transactional
    public Map<String, Object> getUserList(Pageable pageable) throws Exception {
        Map<String, Object> resultMap = new HashMap<>();

        Page<UserEntity> pageList = userRepository.findAll(pageable);

        List<AdminUserDTO> userList = pageList.getContent().stream().map(AdminUserDTO::of).toList();

        PageVO pageVO = new PageVO();
        pageVO.setData(pageList.getNumber(), (int) pageList.getTotalElements());

        resultMap.put("total", pageList.getTotalElements());
        resultMap.put("content", userList);
        resultMap.put("pageHTML", pageVO.pageHTML());
        resultMap.put("page", pageList.getNumber());
        
        return resultMap;
    }
}
