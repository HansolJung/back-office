package it.exam.backoffice.notice.controller;

import java.util.Map;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import it.exam.backoffice.notice.dto.NoticeDTO;
import it.exam.backoffice.notice.service.NoticeService;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/notice")
public class NoticeController {

    private final NoticeService noticeService;

    /**
     * 게시글 리스트 뷰
     * @param pageable 페이징 객체
     * @return
     */
    @GetMapping("/list")
    public ModelAndView getNoticeListView(@PageableDefault(page = 0, size = 10, 
            sort = "noId", direction = Direction.DESC) Pageable pageable) throws Exception {

        ModelAndView view = new ModelAndView();
        Map<String, Object> resultMap = noticeService.getNoticeList(pageable);
    
        view.addObject("data", resultMap);
        view.setViewName("views/notice/list");
        
        return view;
    }

    /**
     * 게시글 상세 페이지 뷰
     * @param noId 게시글 아이디
     * @return
     * @throws Exception
     */
    @GetMapping("/detail/{noId}")
    public ModelAndView getNoticeDetailView(@PathVariable(name = "noId") int noId) throws Exception {

        ModelAndView view = new ModelAndView();
        NoticeDTO.Detail detail = noticeService.getNotice(noId);
        
        view.addObject("vo", detail);
        view.setViewName("views/notice/detail");
        
        return view;
    }

    /**
     * 게시글 등록 폼
     * @return
     */
    @GetMapping("/create/form")
    public ModelAndView getCreateForm() throws Exception {

        ModelAndView view = new ModelAndView();

        view.setViewName("views/notice/createForm");
        
        return view;
    }

    /**
     * 게시글 수정 폼
     * @param noId 게시글 아이디
     * @return
     * @throws Exception
     */
    @GetMapping("/update/form/{noId}")
    public ModelAndView getUpdateForm(@PathVariable(name = "noId") int noId) throws Exception {

        ModelAndView view = new ModelAndView();
        NoticeDTO.Detail detail = noticeService.getNotice(noId);

        view.addObject("vo", detail);
        view.setViewName("views/notice/updateForm");
        
        return view;
    }
}
