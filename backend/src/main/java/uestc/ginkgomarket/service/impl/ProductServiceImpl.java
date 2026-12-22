package uestc.ginkgomarket.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uestc.ginkgomarket.common.BusinessException;
import uestc.ginkgomarket.common.PageResult;
import uestc.ginkgomarket.dto.ProductCreateDTO;
import uestc.ginkgomarket.dto.ProductQueryDTO;
import uestc.ginkgomarket.entity.Category;
import uestc.ginkgomarket.entity.Product;
import uestc.ginkgomarket.entity.ProductImage;
import uestc.ginkgomarket.entity.User;
import uestc.ginkgomarket.mapper.CategoryMapper;
import uestc.ginkgomarket.mapper.ProductImageMapper;
import uestc.ginkgomarket.mapper.ProductMapper;
import uestc.ginkgomarket.mapper.UserMapper;
import uestc.ginkgomarket.service.ProductService;
import uestc.ginkgomarket.util.UserContext;
import uestc.ginkgomarket.vo.AdminProductVO;
import uestc.ginkgomarket.vo.ProductVO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import uestc.ginkgomarket.vo.ProductDetailVO;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 商品业务实现
 */
@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private ProductImageMapper productImageMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(ProductCreateDTO dto) {
        Category category = categoryMapper.selectById(dto.getCategoryId());
        if (category == null) {
            throw new BusinessException("所选分类不存在");
        }

        Product product = new Product();
        product.setTitle(dto.getTitle());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setOriginalPrice(dto.getOriginalPrice());
        product.setCategoryId(dto.getCategoryId());
        product.setSellerId(UserContext.getUserId());
        product.setCoverImage(dto.getImageUrls().get(0));
        product.setItemCondition(dto.getItemCondition());
        product.setTradeLocation(dto.getTradeLocation());
        productMapper.insert(product);

        for (int i = 0; i < dto.getImageUrls().size(); i++) {
            ProductImage image = new ProductImage();
            image.setProductId(product.getId());
            image.setUrl(dto.getImageUrls().get(i));
            image.setSort(i);
            productImageMapper.insert(image);
        }
        return product.getId();
    }

    @Override
    public PageResult<ProductVO> pageQuery(ProductQueryDTO dto) {
        // 分页参数兜底，防止极端值
        int pageNum = (dto.getPageNum() == null || dto.getPageNum() < 1) ? 1 : dto.getPageNum();
        int pageSize = (dto.getPageSize() == null || dto.getPageSize() < 1) ? 12 : Math.min(dto.getPageSize(), 50);

        // 拼装查询条件（动态 SQL 由条件构造器生成）
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        // 状态：默认查"在售"(1)，也允许查"已售出"(2)，其他状态（待审核/下架/驳回）不对外展示
        int status = dto.getStatus() == null ? 1 : dto.getStatus();
        if (status != 1 && status != 2) {
            status = 1;
        }
        wrapper.eq(Product::getStatus, status);
        // 卖家主页：只查某个卖家的商品
        if (dto.getSellerId() != null) {
            wrapper.eq(Product::getSellerId, dto.getSellerId());
        }
        if (dto.getCategoryId() != null) {
            wrapper.eq(Product::getCategoryId, dto.getCategoryId());
        }
        if (StrUtil.isNotBlank(dto.getKeyword())) {
            // like 生成 title LIKE '%关键词%'
            wrapper.like(Product::getTitle, dto.getKeyword());
        }
        if (dto.getMinPrice() != null) {
            // ge = >=，le = <=
            wrapper.ge(Product::getPrice, dto.getMinPrice());
        }
        if (dto.getMaxPrice() != null) {
            wrapper.le(Product::getPrice, dto.getMaxPrice());
        }

        if ("priceAsc".equals(dto.getSort())) {
            wrapper.orderByAsc(Product::getPrice);
        } else if ("priceDesc".equals(dto.getSort())) {
            wrapper.orderByDesc(Product::getPrice);
        } else {
            // 默认：最新发布的排前面
            wrapper.orderByDesc(Product::getCreateTime);
        }

        Page<Product> page = new Page<>(pageNum, pageSize);
        IPage<Product> productPage = productMapper.selectPage(page, wrapper);

        List<ProductVO> voList = convertToVOList(productPage.getRecords());

        return new PageResult<>(productPage.getTotal(), productPage.getCurrent(), productPage.getSize(), voList);
    }

    /**
     * 把 Product 列表转成 ProductVO 列表
     * 分类名和卖家昵称要查另外两张表；
     * 注意做法：一次性批量查出来做成 Map，而不是每条商品去查一次（那叫 N+1 查询，10 条商品会发 20 条 SQL）
     */
    private List<ProductVO> convertToVOList(List<Product> products) {
        if (CollUtil.isEmpty(products)) {
            return new ArrayList<>();
        }

        // 分类数量很少，直接全查，做成 id → name 的映射
        Map<Long, String> categoryNameMap = categoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));

        // 收集当前页所有卖家 id，一次 selectBatchIds 查出来，做成 id → User 的映射
        Set<Long> sellerIds = products.stream()
                .map(Product::getSellerId)
                .collect(Collectors.toSet());
        Map<Long, User> userMap = userMapper.selectBatchIds(sellerIds).stream()
                .collect(Collectors.toMap(User::getId, user -> user));

        return products.stream().map(product -> {
            ProductVO vo = new ProductVO();
            vo.setId(product.getId());
            vo.setTitle(product.getTitle());
            vo.setCoverImage(product.getCoverImage());
            vo.setPrice(product.getPrice());
            vo.setOriginalPrice(product.getOriginalPrice());
            vo.setCategoryId(product.getCategoryId());
            vo.setCategoryName(categoryNameMap.get(product.getCategoryId()));
            vo.setSellerId(product.getSellerId());
            User seller = userMap.get(product.getSellerId());
            vo.setSellerNickname(seller == null ? null : seller.getNickname());
            vo.setItemCondition(product.getItemCondition());
            vo.setTradeLocation(product.getTradeLocation());
            vo.setStatus(product.getStatus());
            vo.setViewCount(product.getViewCount());
            vo.setCreateTime(product.getCreateTime());
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public ProductDetailVO detail(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }

        // 浏览量 +1
        //    用 SQL 表达式 view_count = view_count + 1 直接在数据库里自增，
        //    而不是"先查出来 +1 再 update"——那样两个用户同时点开，后写的会覆盖先写的（丢失更新）
        productMapper.update(null, new LambdaUpdateWrapper<Product>()
                .eq(Product::getId, id)
                .setSql("view_count = view_count + 1"));
        // 返回给前端的浏览量也 +1，和数据库保持一致
        product.setViewCount(product.getViewCount() + 1);

        List<String> images = productImageMapper.selectList(
                new LambdaQueryWrapper<ProductImage>()
                        .eq(ProductImage::getProductId, id)
                        .orderByAsc(ProductImage::getSort)
        ).stream().map(ProductImage::getUrl).collect(Collectors.toList());

        Category category = categoryMapper.selectById(product.getCategoryId());
        User seller = userMapper.selectById(product.getSellerId());

        ProductDetailVO vo = new ProductDetailVO();
        vo.setId(product.getId());
        vo.setTitle(product.getTitle());
        vo.setDescription(product.getDescription());
        vo.setPrice(product.getPrice());
        vo.setOriginalPrice(product.getOriginalPrice());
        vo.setCoverImage(product.getCoverImage());
        vo.setItemCondition(product.getItemCondition());
        vo.setTradeLocation(product.getTradeLocation());
        vo.setStatus(product.getStatus());
        vo.setViewCount(product.getViewCount());
        vo.setCreateTime(product.getCreateTime());
        vo.setUpdateTime(product.getUpdateTime());
        vo.setCategoryId(product.getCategoryId());
        vo.setCategoryName(category == null ? null : category.getName());
        vo.setSellerId(product.getSellerId());
        vo.setSellerNickname(seller == null ? null : seller.getNickname());
        vo.setSellerAvatar(seller == null ? null : seller.getAvatar());
        vo.setSellerCreditScore(seller == null ? null : seller.getCreditScore());
        vo.setImages(images);
        return vo;
    }

    /**
     * 管理端商品列表：按状态筛选 + 分页，带分类名、卖家昵称
     */
    @Override
    public PageResult<AdminProductVO> adminList(Integer status, Integer pageNum, Integer pageSize) {
        int pn = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int ps = (pageSize == null || pageSize < 1) ? 10 : Math.min(pageSize, 50);

        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Product::getStatus, status);
        }
        wrapper.orderByDesc(Product::getCreateTime);

        Page<Product> page = new Page<>(pn, ps);
        IPage<Product> productPage = productMapper.selectPage(page, wrapper);

        List<Product> products = productPage.getRecords();
        if (CollUtil.isEmpty(products)) {
            return new PageResult<>(productPage.getTotal(), productPage.getCurrent(),
                    productPage.getSize(), new ArrayList<>());
        }

        // 批量补分类名、卖家昵称（和 convertToVOList 相同的思路，避免 N+1）
        Map<Long, String> categoryNameMap = categoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));
        Set<Long> sellerIds = products.stream()
                .map(Product::getSellerId)
                .collect(Collectors.toSet());
        Map<Long, User> userMap = userMapper.selectBatchIds(sellerIds).stream()
                .collect(Collectors.toMap(User::getId, user -> user));

        List<AdminProductVO> voList = products.stream().map(product -> {
            AdminProductVO vo = new AdminProductVO();
            vo.setId(product.getId());
            vo.setTitle(product.getTitle());
            vo.setDescription(product.getDescription());
            vo.setCoverImage(product.getCoverImage());
            vo.setPrice(product.getPrice());
            vo.setOriginalPrice(product.getOriginalPrice());
            vo.setCategoryId(product.getCategoryId());
            vo.setCategoryName(categoryNameMap.get(product.getCategoryId()));
            vo.setSellerId(product.getSellerId());
            User seller = userMap.get(product.getSellerId());
            vo.setSellerNickname(seller == null ? null : seller.getNickname());
            vo.setItemCondition(product.getItemCondition());
            vo.setTradeLocation(product.getTradeLocation());
            vo.setStatus(product.getStatus());
            vo.setViewCount(product.getViewCount());
            vo.setCreateTime(product.getCreateTime());
            return vo;
        }).collect(Collectors.toList());

        return new PageResult<>(productPage.getTotal(), productPage.getCurrent(),
                productPage.getSize(), voList);
    }

    /**
     * 我的商品列表：当前登录卖家发布的商品，可按状态筛选
     */
    @Override
    public PageResult<ProductVO> myList(Integer status, Integer pageNum, Integer pageSize) {
        int pn = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int ps = (pageSize == null || pageSize < 1) ? 12 : Math.min(pageSize, 50);

        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getSellerId, UserContext.getUserId());
        // 状态可选筛选（待审核/在售/已售出/已下架/驳回）
        if (status != null) {
            wrapper.eq(Product::getStatus, status);
        }
        wrapper.orderByDesc(Product::getCreateTime);

        Page<Product> page = new Page<>(pn, ps);
        IPage<Product> productPage = productMapper.selectPage(page, wrapper);
        return new PageResult<>(productPage.getTotal(), productPage.getCurrent(),
                productPage.getSize(), convertToVOList(productPage.getRecords()));
    }

    /**
     * 卖家下架自己的商品：待审核(0) 或在售(1) → 已下架(3)
     * 用条件更新保证：不能下架已售出的商品，也防止并发状态错乱
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void offline(Long productId) {
        Long me = UserContext.getUserId();

        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (!product.getSellerId().equals(me)) {
            throw new BusinessException("只能下架自己发布的商品");
        }

        int rows = productMapper.update(null, new LambdaUpdateWrapper<Product>()
                .eq(Product::getId, productId)
                .eq(Product::getSellerId, me)
                .in(Product::getStatus, 0, 1)
                .set(Product::getStatus, 3));
        if (rows == 0) {
            throw new BusinessException("当前状态不能下架（已售出的商品无法下架）");
        }
    }

    /**
     * 卖家重新上架已下架商品：已下架(3) → 在售(1)
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void online(Long productId) {
        Long me = UserContext.getUserId();

        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (!product.getSellerId().equals(me)) {
            throw new BusinessException("只能操作自己发布的商品");
        }

        int rows = productMapper.update(null, new LambdaUpdateWrapper<Product>()
                .eq(Product::getId, productId)
                .eq(Product::getSellerId, me)
                .eq(Product::getStatus, 3)
                .set(Product::getStatus, 1));
        if (rows == 0) {
            throw new BusinessException("只有已下架的商品可以重新上架");
        }
    }

    /**
     * 审核通过：待审核 0 → 在售 1
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long productId) {
        changeAuditStatus(productId, 1);
    }

    /**
     * 审核驳回：待审核 0 → 驳回 4
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(Long productId) {
        changeAuditStatus(productId, 4);
    }

    /**
     * 审核状态变更：只有待审核(0)能改成目标状态
     * 用条件更新 WHERE id = ? AND status = 0 保证只有一个审核操作生效
     */
    private void changeAuditStatus(Long productId, int targetStatus) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }

        int rows = productMapper.update(null, new LambdaUpdateWrapper<Product>()
                .eq(Product::getId, productId)
                .eq(Product::getStatus, 0)
                .set(Product::getStatus, targetStatus));
        if (rows == 0) {
            throw new BusinessException("只能审核待审核状态的商品");
        }
    }
}