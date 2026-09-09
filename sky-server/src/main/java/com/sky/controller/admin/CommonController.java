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
import java.util.UUID;

@RestController
@RequestMapping("/admin/common")
@Slf4j
public class CommonController {

    @Value("${sky.upload.path}")        // ← 新增：从配置文件读路径
    private String uploadPath;
@PostMapping("/upload")
public Result<String> upload(MultipartFile file) throws IOException {

log.info("接收到了文件{}",file);
//获取原始文件名
    String originalFilename = file.getOriginalFilename();

    //获取新的文件名
    String endFileName=originalFilename.substring(originalFilename.lastIndexOf("."));
    String newFileName= UUID.randomUUID().toString()+endFileName;
    log.info("原始文件名{}{}",originalFilename,endFileName);
    //  保存文件
    File dir = new File(uploadPath);
    if (!dir.exists()) {
        dir.mkdirs();
    }
    file.transferTo(new File(uploadPath + newFileName));

    return Result.success("/upload/" + newFileName);
}

}
