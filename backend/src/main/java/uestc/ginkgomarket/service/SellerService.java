package uestc.ginkgomarket.service;

import uestc.ginkgomarket.vo.SellerVO;

/**
 * 卖家主页业务接口
 */
public interface SellerService {

    /** 查询卖家公开主页信息（基础资料 + 在售数 + 评价统计） */
    SellerVO getProfile(Long sellerId);
}
