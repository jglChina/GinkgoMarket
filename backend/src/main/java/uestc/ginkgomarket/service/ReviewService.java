package uestc.ginkgomarket.service;

import uestc.ginkgomarket.common.PageResult;
import uestc.ginkgomarket.dto.ReviewCreateDTO;
import uestc.ginkgomarket.vo.ReviewVO;

/**
 * 评价业务接口
 */
public interface ReviewService {

    /** 发表评价（买家评价卖家） */
    void create(ReviewCreateDTO dto);

    /** 查某个订单的评价，没有则返回 null */
    ReviewVO getByOrder(Long orderId);

    /** 某商品的评价列表，分页 */
    PageResult<ReviewVO> listByProduct(Long productId, Integer pageNum, Integer pageSize);

    /** 某卖家收到的评价列表，分页（卖家主页 / 商品详情展示卖家口碑） */
    PageResult<ReviewVO> listBySeller(Long sellerId, Integer pageNum, Integer pageSize);
}
