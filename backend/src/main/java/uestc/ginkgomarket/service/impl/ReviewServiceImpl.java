package uestc.ginkgomarket.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uestc.ginkgomarket.common.BusinessException;
import uestc.ginkgomarket.common.PageResult;
import uestc.ginkgomarket.dto.ReviewCreateDTO;
import uestc.ginkgomarket.entity.Order;
import uestc.ginkgomarket.entity.Review;
import uestc.ginkgomarket.entity.User;
import uestc.ginkgomarket.mapper.OrderMapper;
import uestc.ginkgomarket.mapper.ReviewMapper;
import uestc.ginkgomarket.mapper.UserMapper;
import uestc.ginkgomarket.service.ReviewService;
import uestc.ginkgomarket.util.UserContext;
import uestc.ginkgomarket.vo.ReviewVO;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 评价业务实现
 */
@Service
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    /**
     * 发表评价（买家评价卖家）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(ReviewCreateDTO dto) {
        Long me = UserContext.getUserId();

        Order order = orderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        if (!order.getBuyerId().equals(me)) {
            throw new BusinessException("只有买家可以评价该订单");
        }

        // 订单必须已完成（status = 2）
        if (!Integer.valueOf(2).equals(order.getStatus())) {
            throw new BusinessException("订单完成后才能评价");
        }

        // 先查是否已评价，正常重复操作给出友好提示
        Long count = reviewMapper.selectCount(
                new LambdaQueryWrapper<Review>().eq(Review::getOrderId, dto.getOrderId())
        );
        if (count > 0) {
            throw new BusinessException("该订单已经评价过了");
        }

        Review review = new Review();
        review.setOrderId(order.getId());
        review.setProductId(order.getProductId());
        review.setFromUserId(me);
        review.setToUserId(order.getSellerId());
        review.setRating(dto.getRating());
        review.setContent(dto.getContent());

        try {
            reviewMapper.insert(review);
        } catch (DuplicateKeyException e) {
            // 并发场景下两个请求同时通过了已评价检查，数据库唯一索引 uk_order 会拦下第二条
            throw new BusinessException("该订单已经评价过了");
        }

        // 评价联动信用分：5星+2、4星+1、3星不变、2星-1、1星-2，结果限制在 0~150
        int rating = dto.getRating();
        int delta = 0;
        if (rating >= 5) {
            delta = 2;
        } else if (rating == 4) {
            delta = 1;
        } else if (rating == 2) {
            delta = -1;
        } else if (rating == 1) {
            delta = -2;
        }
        if (delta != 0) {
            // 用 SQL 表达式自减/自增，避免并发下的丢失更新；LEAST/GREATEST 保证分数在 0~150 之间
            userMapper.update(null, new LambdaUpdateWrapper<User>()
                    .eq(User::getId, order.getSellerId())
                    .setSql("credit_score = LEAST(150, GREATEST(0, credit_score + " + delta + "))"));
        }
    }

    /**
     * 查询某个订单的评价（只有买卖双方可看，没有则返回 null）
     */
    @Override
    public ReviewVO getByOrder(Long orderId) {
        Long me = UserContext.getUserId();

        // 订单存在 + 必须是买卖双方之一才能看
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getBuyerId().equals(me) && !order.getSellerId().equals(me)) {
            throw new BusinessException("无权查看该订单评价");
        }

        Review review = reviewMapper.selectOne(
                new LambdaQueryWrapper<Review>().eq(Review::getOrderId, orderId)
        );
        if (review == null) {
            return null;
        }
        return toVOList(List.of(review)).get(0);
    }

    @Override
    public PageResult<ReviewVO> listByProduct(Long productId, Integer pageNum, Integer pageSize) {
        int pn = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int ps = (pageSize == null || pageSize < 1) ? 10 : Math.min(pageSize, 50);

        Page<Review> page = new Page<>(pn, ps);
        IPage<Review> reviewPage = reviewMapper.selectPage(page,
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getProductId, productId)
                        .orderByDesc(Review::getCreateTime));

        List<ReviewVO> voList = toVOList(reviewPage.getRecords());
        return new PageResult<>(reviewPage.getTotal(), reviewPage.getCurrent(), reviewPage.getSize(), voList);
    }

    @Override
    public PageResult<ReviewVO> listBySeller(Long sellerId, Integer pageNum, Integer pageSize) {
        int pn = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int ps = (pageSize == null || pageSize < 1) ? 10 : Math.min(pageSize, 50);

        Page<Review> page = new Page<>(pn, ps);
        IPage<Review> reviewPage = reviewMapper.selectPage(page,
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getToUserId, sellerId)
                        .orderByDesc(Review::getCreateTime));

        List<ReviewVO> voList = toVOList(reviewPage.getRecords());
        return new PageResult<>(reviewPage.getTotal(), reviewPage.getCurrent(), reviewPage.getSize(), voList);
    }

    /**
     * Review → ReviewVO 批量转换，补上评价人昵称头像（一次批量查用户，避免 N+1）
     */
    private List<ReviewVO> toVOList(List<Review> reviews) {
        if (CollUtil.isEmpty(reviews)) {
            return new ArrayList<>();
        }

        Set<Long> userIds = reviews.stream()
                .map(Review::getFromUserId)
                .collect(Collectors.toSet());
        Map<Long, User> userMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, user -> user));

        return reviews.stream().map(review -> {
            ReviewVO vo = new ReviewVO();
            vo.setId(review.getId());
            vo.setOrderId(review.getOrderId());
            vo.setProductId(review.getProductId());
            vo.setFromUserId(review.getFromUserId());
            vo.setRating(review.getRating());
            vo.setContent(review.getContent());
            vo.setCreateTime(review.getCreateTime());

            User fromUser = userMap.get(review.getFromUserId());
            vo.setFromNickname(fromUser == null ? null : fromUser.getNickname());
            vo.setFromAvatar(fromUser == null ? null : fromUser.getAvatar());
            return vo;
        }).collect(Collectors.toList());
    }
}
