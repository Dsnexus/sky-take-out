package com.sky.controller.admin;


import com.sky.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@RestController
@RequestMapping("/admin/common")
@Slf4j
public class CommonController {

    /** 允许上传的图片后缀，防止上传可执行脚本等危险文件 */
    private static final List<String> ALLOWED_EXTENSIONS =
            Arrays.asList(".jpg", ".jpeg", ".png", ".gif", ".webp", ".bmp");

    @Value("${sky.upload.path}")
    private String uploadPath;

    @PostMapping("/upload")
    public Result<String> upload(MultipartFile file) throws IOException {
        log.info("接收到了文件: {}", file.getOriginalFilename());

        if (file == null || file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }

        // 获取原始文件名与后缀
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            return Result.error("文件名不合法");
        }
        String endFileName = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase(Locale.ROOT);
        if (!ALLOWED_EXTENSIONS.contains(endFileName)) {
            return Result.error("仅支持上传图片文件: " + ALLOWED_EXTENSIONS);
        }

        // 生成不重复的新文件名
        String newFileName = UUID.randomUUID().toString().replace("-", "") + endFileName;

        // 保存文件（用 File(parent, child) 拼接，避免路径分隔符问题）
        File dir = new File(uploadPath);
        if (!dir.exists() && !dir.mkdirs()) {
            log.error("创建上传目录失败: {}", dir.getAbsolutePath());
            return Result.error("上传目录创建失败");
        }
        file.transferTo(new File(dir, newFileName));

        return Result.success("/upload/" + newFileName);
    }

}
