package uestc.ginkgomarket.service;

import uestc.ginkgomarket.common.PageResult;
import uestc.ginkgomarket.vo.FavoriteVO;

/**
 * 收藏业务接口
 */
public interface FavoriteService {

    void add(Long productId);

    void remove(Long productId);

    /** 当前用户是否已收藏该商品 */
    boolean isFavorite(Long productId);

    /** 我的收藏，分页 */
    PageResult<FavoriteVO> myList(Integer pageNum, Integer pageSize);
}