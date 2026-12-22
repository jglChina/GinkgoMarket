package uestc.ginkgomarket.service;

import uestc.ginkgomarket.common.PageResult;
import uestc.ginkgomarket.dto.ProductCreateDTO;
import uestc.ginkgomarket.dto.ProductQueryDTO;
import uestc.ginkgomarket.vo.AdminProductVO;
import uestc.ginkgomarket.vo.ProductDetailVO;
import uestc.ginkgomarket.vo.ProductVO;

/**
 * 商品业务接口
 */
public interface ProductService {

    /** 发布商品，返回新商品 id */
    Long create(ProductCreateDTO dto);

    /** 分页查询在售商品 */
    PageResult<ProductVO> pageQuery(ProductQueryDTO dto);

    ProductDetailVO detail(Long id);

    /** 管理端：按状态分页查商品（status 为 null 表示查全部） */
    PageResult<AdminProductVO> adminList(Integer status, Integer pageNum, Integer pageSize);

    /** 管理端：审核通过（待审核 0 → 在售 1） */
    void approve(Long productId);

    /** 管理端：审核驳回（待审核 0 → 驳回 4） */
    void reject(Long productId);

    /** 我的商品列表（当前登录卖家，可按状态筛选） */
    PageResult<ProductVO> myList(Integer status, Integer pageNum, Integer pageSize);

    /** 卖家下架自己的商品：待审核(0)/在售(1) → 已下架(3) */
    void offline(Long productId);

    /** 卖家重新上架已下架商品：已下架(3) → 在售(1) */
    void online(Long productId);
}