package com.atguigu.daijia.driver.controller;

import com.atguigu.daijia.common.login.Login;
import com.atguigu.daijia.common.result.Result;
import com.atguigu.daijia.driver.service.CosService;
import com.atguigu.daijia.driver.service.FileService;
import com.atguigu.daijia.model.vo.driver.CosUploadVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "上传管理接口")
@RestController
@RequestMapping("file")
public class FileController {

    @Resource
    private CosService cosService;
    @Resource
    private FileService fileService;

    //这是上传到腾讯COS中
//    @Operation(summary = "上传")
////    @Login
//    @PostMapping("/upload")
//    public Result<String> uploadVoResult(@RequestPart("file") MultipartFile file,
//                                              @RequestParam(value = "path",defaultValue = "auth") String path){
//        //得到上传文件,通过Springboot的MultipartFile获取
//        CosUploadVo cosUploadVo = cosService.upload(file,path);
//        String showUrl = cosUploadVo.getShowUrl();
//        return Result.ok(showUrl);
//    }

    //这个是上传到本地的minio私有云中
    @Operation(summary = "Minio文件上传")
    @PostMapping("upload")
    public Result<String> upload(@RequestPart("file") MultipartFile file) {
        String url = fileService.upload(file);
        return Result.ok(url);
    }

}
