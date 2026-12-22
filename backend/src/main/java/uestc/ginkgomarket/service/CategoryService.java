package uestc.ginkgomarket.service;

import uestc.ginkgomarket.entity.Category;

import java.util.List;

/**
 * 分类业务接口
 */
public interface CategoryService {

    /** 查询所有分类，按 sort 升序 */
    List<Category> listAll();
}