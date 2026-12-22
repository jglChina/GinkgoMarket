package uestc.ginkgomarket.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import uestc.ginkgomarket.common.BusinessException;
import uestc.ginkgomarket.entity.Product;
import uestc.ginkgomarket.entity.Review;
import uestc.ginkgomarket.entity.User;
import uestc.ginkgomarket.mapper.ProductMapper;
import uestc.ginkgomarket.mapper.ReviewMapper;
import uestc.ginkgomarket.mapper.UserMapper;
import uestc.ginkgomarket.service.SellerService;
import uestc.ginkgomarket.vo.SellerVO;

import java.util.List;

/**
 * 卖家主页业务实现
 */
@Service
public class SellerServiceImpl implements SellerService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private ReviewMapper reviewMapper;

    @Override
    public SellerVO getProfile(Long sellerId) {
        User user = userMapper.selectById(sellerId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        SellerVO vo = new SellerVO();
        vo.setId(user.getId());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setCreditScore(user.getCreditScore());
        vo.setCreateTime(user.getCreateTime());

        vo.setOnSaleCount(productMapper.selectCount(
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getSellerId, sellerId)
                        .eq(Product::getStatus, 1)
        ));

        List<Review> reviews = reviewMapper.selectList(
                new LambdaQueryWrapper<Review>().eq(Review::getToUserId, sellerId)
        );
        long count = reviews.size();
        vo.setReviewCount(count);
        if (count == 0) {
            vo.setAvgRating(0.0);
            vo.setGoodRate(0);
        } else {
            double avg = reviews.stream().mapToInt(Review::getRating).average().orElse(0);
            // 保留一位小数，如 4.666 → 4.7
            vo.setAvgRating(Math.round(avg * 10) / 10.0);
            // 好评率：4星及以上算好评
            long good = reviews.stream().filter(r -> r.getRating() >= 4).count();
            vo.setGoodRate((int) Math.round(good * 100.0 / count));
        }
        return vo;
    }
}
