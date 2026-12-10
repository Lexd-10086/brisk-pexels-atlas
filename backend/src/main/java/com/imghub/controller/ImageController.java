package com.imghub.controller;

import com.imghub.dto.ImageQueryDTO;
import com.imghub.dto.R;
import com.imghub.entity.User;
import com.imghub.service.ImageService;
import com.imghub.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/images")
public class ImageController {

    @Autowired
    private ImageService imageService;

    @Autowired
    private UserService userService;

    @GetMapping
    public R<?> list(ImageQueryDTO query) {
        query.setStatus(1);
        return R.ok(imageService.getImageList(query));
    }

    @GetMapping("/random")
    public R<?> random(@RequestParam(defaultValue = "10") int size) {
        return R.ok(imageService.getRandomImages(size));
    }

    @GetMapping("/search")
    public R<?> search(ImageQueryDTO query) {
        query.setStatus(1);
        return R.ok(imageService.getImageList(query));
    }

    @GetMapping("/{id}")
    public R<?> detail(@PathVariable Long id) {
        return R.ok(imageService.getImageById(id));
    }

    /** 下载需要登录，登录用户名由 JWT 过滤器放进 SecurityContext */
    @PostMapping("/{id}/download")
    public R<?> download(@PathVariable Long id,
                         @RequestParam(defaultValue = "large") String quality,
                         HttpServletRequest request,
                         Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return R.unauthorized();
        }
        User user = userService.getByUsername(authentication.getName());
        R<?> result = R.ok(imageService.downloadImage(id, quality, request, user == null ? null : user.getId()));
        userService.recordDownload(authentication.getName());
        return result;
    }

    @GetMapping("/{id}/related")
    public R<?> related(@PathVariable Long id) {
        return R.ok(imageService.getRelatedImages(id));
    }
}