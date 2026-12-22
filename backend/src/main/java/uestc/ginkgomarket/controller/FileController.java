package uestc.ginkgomarket.controller;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import uestc.ginkgomarket.common.BusinessException;
import uestc.ginkgomarket.common.Result;

import java.io.File;
import java.io.IOException;
import java.util.Set;

/**
 * 文件上传接口
 * 属于 /api/** 所以会被拦截器拦截：必须登录才能上传
 */
@Tag(name = "04-文件")
@RestController
@RequestMapping("/api/file")
public class FileController {

    /** 读取上传目录 */
    @Value("${file.upload-path}")
    private String uploadPath;

    /** 允许的图片扩展名白名单 */
    private static final Set<String> ALLOWED_EXT = Set.of("jpg", "jpeg", "png", "gif", "webp");

    /**
     * @RequestParam("file") 取出表单里字段名为 file 的文件
     * authorization 参数只是为了让 Knife4j 文档显示这个 header（拦截器已经校验过它了），实际不使用
     */
    @Operation(summary = "上传图片，返回图片访问路径")
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file,
                                 @RequestHeader(value = "Authorization", required = false) String authorization) {
        // 文件非空校验
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的图片");
        }

        // 扩展名白名单校验
        //    不能信任前端传来的文件名，必须自己判断后缀
        String originalName = file.getOriginalFilename();
        String ext = originalName == null ? "" : StrUtil.subAfter(originalName, ".", true).toLowerCase();
        if (!ALLOWED_EXT.contains(ext)) {
            throw new BusinessException("只支持 jpg、jpeg、png、gif、webp 格式的图片");
        }

        // 生成新文件名：UUID + 扩展名
        //    不用原文件名，避免重名互相覆盖，也避免原文件名里带 ../ 之类的路径攻击字符
        String fileName = IdUtil.fastSimpleUUID() + "." + ext;

        // 确保目录存在并保存文件
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        try {
            file.transferTo(new File(dir, fileName));
        } catch (IOException e) {
            throw new BusinessException("图片保存失败，请稍后重试");
        }

        // 返回相对路径，前端展示时拼上后端地址即可
        //    数据库里只存 "/upload/xxx.png"，以后换域名/端口不用改数据库
        return Result.ok("/upload/" + fileName);
    }
}