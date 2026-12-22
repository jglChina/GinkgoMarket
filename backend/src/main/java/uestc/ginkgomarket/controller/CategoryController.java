package uestc.ginkgomarket.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uestc.ginkgomarket.common.Result;
import uestc.ginkgomarket.entity.Category;
import uestc.ginkgomarket.service.CategoryService;

import java.util.List;

/**
 * 分类接口
 */
@Tag(name = "03-分类")
@RestController
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @Operation(summary = "查询所有商品分类（公开接口，无需登录）")
    @GetMapping("/list")
    public Result<List<Category>> list() {
        return Result.ok(categoryService.listAll());
    }
}