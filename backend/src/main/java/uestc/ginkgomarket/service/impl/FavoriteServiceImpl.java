package uestc.ginkgomarket.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import uestc.ginkgomarket.common.BusinessException;
import uestc.ginkgomarket.common.PageResult;
import uestc.ginkgomarket.entity.Favorite;
import uestc.ginkgomarket.entity.Product;
import uestc.ginkgomarket.mapper.FavoriteMapper;
import uestc.ginkgomarket.mapper.ProductMapper;
import uestc.ginkgomarket.service.FavoriteService;
import uestc.ginkgomarket.util.UserContext;
import uestc.ginkgomarket.vo.FavoriteVO;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 收藏业务实现
 */
@Service
public class FavoriteServiceImpl implements FavoriteService {

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private ProductMapper productMapper;

    @Override
    public void add(Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }

        Long userId = UserContext.getUserId();

        // 查是否已收藏 —— 幂等设计：重复点收藏不报错，直接当成功
        Long count = favoriteMapper.selectCount(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .eq(Favorite::getProductId, productId)
        );
        if (count > 0) {
            return;
        }

        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setProductId(productId);
        favoriteMapper.insert(favorite);
    }

    @Override
    public void remove(Long productId) {
        Long userId = UserContext.getUserId();
        // 删 0 条（本来就没收藏）也视为成功 —— 同样是幂等
        favoriteMapper.delete(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .eq(Favorite::getProductId, productId)
        );
    }

    @Override
    public boolean isFavorite(Long productId) {
        Long count = favoriteMapper.selectCount(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, UserContext.getUserId())
                        .eq(Favorite::getProductId, productId)
        );
        return count > 0;
    }

    @Override
    public PageResult<FavoriteVO> myList(Integer pageNum, Integer pageSize) {
        int pn = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int ps = (pageSize == null || pageSize < 1) ? 12 : Math.min(pageSize, 50);

        Page<Favorite> page = new Page<>(pn, ps);
        IPage<Favorite> favoritePage = favoriteMapper.selectPage(page,
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, UserContext.getUserId())
                        .orderByDesc(Favorite::getCreateTime));

        List<Favorite> favorites = favoritePage.getRecords();
        if (CollUtil.isEmpty(favorites)) {
            return new PageResult<>(favoritePage.getTotal(), favoritePage.getCurrent(),
                    favoritePage.getSize(), new ArrayList<>());
        }

        // 收集商品 id，一次批量查商品，做成 Map（避免 N+1）
        Set<Long> productIds = favorites.stream()
                .map(Favorite::getProductId)
                .collect(Collectors.toSet());
        Map<Long, Product> productMap = productMapper.selectBatchIds(productIds).stream()
                .collect(Collectors.toMap(Product::getId, product -> product));

        List<FavoriteVO> voList = favorites.stream().map(favorite -> {
            FavoriteVO vo = new FavoriteVO();
            vo.setId(favorite.getId());
            vo.setProductId(favorite.getProductId());
            vo.setFavoriteTime(favorite.getCreateTime());
            Product product = productMap.get(favorite.getProductId());
            if (product != null) {
                vo.setTitle(product.getTitle());
                vo.setCoverImage(product.getCoverImage());
                vo.setPrice(product.getPrice());
                vo.setStatus(product.getStatus());
            }
            return vo;
        }).collect(Collectors.toList());

        return new PageResult<>(favoritePage.getTotal(), favoritePage.getCurrent(),
                favoritePage.getSize(), voList);
    }
}