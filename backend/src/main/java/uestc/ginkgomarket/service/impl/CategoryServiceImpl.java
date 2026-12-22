package uestc.ginkgomarket.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import uestc.ginkgomarket.entity.Category;
import uestc.ginkgomarket.mapper.CategoryMapper;
import uestc.ginkgomarket.service.CategoryService;

import java.util.List;

/**
 * 分类业务实现
 */
@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public List<Category> listAll() {
        // orderByAsc 就是 ORDER BY sort ASC
        // 再按 id 升序兜底：两个分类 sort 相同时，保证每次返回顺序稳定
        return categoryMapper.selectList(
                new LambdaQueryWrapper<Category>()
                        .orderByAsc(Category::getSort)
                        .orderByAsc(Category::getId)
        );
    }
}