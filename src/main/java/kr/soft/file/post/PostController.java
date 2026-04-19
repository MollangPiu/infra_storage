package kr.soft.file.post;


import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;


@Controller
public class PostController {

    private final PostMapper postMapper;
    private final StorageService storageService;

    public PostController(PostMapper postMapper, StorageService storageService) {
        this.postMapper = postMapper;
        this.storageService = storageService;
    }

    // 메인 -> 목록으로 이동
    @GetMapping({"", "/"})
    public String redirectToList() {
        return "redirect:/post/list";
    }

    // 목록
    @GetMapping("/post/list")
    public String list(Model model) {
        List<PostDto> posts = postMapper.findAll();
        model.addAttribute("posts", posts);
        return "post/list";
    }

    // 작성 화면 이동
    @GetMapping("/post/write")
    public String writeForm() {
        return "post/form";
    }

    // 글 등록 처리
    @PostMapping("/post/write")
    public String write(@RequestParam("title") String title,
                        @RequestParam("content") String content,
                        @RequestParam("imageFile") MultipartFile imageFile) throws Exception {

        StorageService.FileInfo fileInfo = storageService.store(imageFile);

        PostDto postDto = new PostDto();
        postDto.setTitle(title);
        postDto.setContent(content);

        if (fileInfo != null) {
            postDto.setOriginalFileName(fileInfo.getOriginalFileName());
            postDto.setStoredFileName(fileInfo.getStoredFileName());
        }

        postMapper.insertPost(postDto);

        return "redirect:/post/list";
    }

    // 상세보기
    @GetMapping("/post/detail/{id}")
    public String detail(@PathVariable("id") Long id, Model model) {
        PostDto post = postMapper.findById(id);
        model.addAttribute("post", post);
        return "post/detail";
    }

    // 이미지 출력
    @GetMapping("/post/images/{fileName}")
    @ResponseBody
    public ResponseEntity<Resource> showImage(@PathVariable("fileName") String fileName) throws Exception {
        Resource resource = storageService.loadAsResource(fileName);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    // 이미지 다운로드
    @GetMapping("/post/download/{id}")
    public ResponseEntity<Resource> download(@PathVariable("id") Long id) throws Exception {
        PostDto postDto = postMapper.findById(id);

        Resource resource = storageService.loadAsResource(postDto.getStoredFileName());

        String encodedFileName = URLEncoder.encode(postDto.getOriginalFileName(), StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + encodedFileName + "\"")
                .body(resource);
    }
}