package uestc.ginkgomarket.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uestc.ginkgomarket.common.BusinessException;
import uestc.ginkgomarket.common.PageResult;
import uestc.ginkgomarket.dto.OrderCreateDTO;
import uestc.ginkgomarket.dto.OrderQueryDTO;
import uestc.ginkgomarket.entity.Order;
import uestc.ginkgomarket.entity.Product;
import uestc.ginkgomarket.entity.Review;
import uestc.ginkgomarket.entity.User;
import uestc.ginkgomarket.mapper.OrderMapper;
import uestc.ginkgomarket.mapper.ProductMapper;
import uestc.ginkgomarket.mapper.ReviewMapper;
import uestc.ginkgomarket.mapper.UserMapper;
import uestc.ginkgomarket.service.OrderService;
import uestc.ginkgomarket.util.UserContext;
import uestc.ginkgomarket.vo.OrderVO;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 订单业务实现
 * 订单状态机：
 *   0-待卖家确认 ──卖家确认──► 1-待买家收货 ──买家收货──► 2-已完成
 *        │
 *        └──买家/卖家取消──► 3-已取消（商品恢复在售）
 */
@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ReviewMapper reviewMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO create(OrderCreateDTO dto) {
        Long buyerId = UserContext.getUserId();
        Long productId = dto.getProductId();

        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }

        if (product.getSellerId().equals(buyerId)) {
            throw new BusinessException("不能购买自己发布的商品");
        }

        if (!Integer.valueOf(1).equals(product.getStatus())) {
            throw new BusinessException("该商品当前不可购买");
        }

        // 条件更新抢占商品，防止并发重复卖出
        //    UPDATE product SET status = 2 WHERE id = ? AND status = 1
        int rows = productMapper.update(null, new LambdaUpdateWrapper<Product>()
                .eq(Product::getId, productId)
                .eq(Product::getStatus, 1)
                .set(Product::getStatus, 2));
        if (rows == 0) {
            throw new BusinessException("手慢了，该商品已被其他同学下单");
        }

        // 组装订单并插入（商品标题、封面、价格做成快照）
        Order order = new Order();
        order.setOrderNo("FM" + IdUtil.getSnowflakeNextIdStr());
        order.setProductId(productId);
        order.setBuyerId(buyerId);
        order.setSellerId(product.getSellerId());
        order.setProductTitle(product.getTitle());
        order.setProductCover(product.getCoverImage());
        order.setAmount(product.getPrice());
        order.setStatus(0);              // 0-待卖家确认
        order.setRemark(dto.getRemark());
        orderMapper.insert(order);

        return toVO(order);
    }

    /**
     * 卖家确认订单：0 → 1
     * 用 WHERE status = 0 的条件更新，防止重复点击或"确认"与"取消"同时发生
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirm(Long orderId) {
        Long me = UserContext.getUserId();

        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getSellerId().equals(me)) {
            throw new BusinessException("只有卖家可以确认订单");
        }

        // 状态机校验：只有 0（待卖家确认）才能变成 1（待买家收货）
        // 条件更新本身带 status = 0，所以并发时只有一个请求能成功
        int rows = orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                .eq(Order::getId, orderId)
                .eq(Order::getStatus, 0)
                .set(Order::getStatus, 1));
        if (rows == 0) {
            throw new BusinessException("订单状态已变化，请刷新后重试");
        }
    }

    /**
     * 买家确认收货：1 → 2（交易完成）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void receive(Long orderId) {
        Long me = UserContext.getUserId();

        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getBuyerId().equals(me)) {
            throw new BusinessException("只有买家可以确认收货");
        }

        // 只有 1（待买家收货）才能变成 2（已完成）
        int rows = orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                .eq(Order::getId, orderId)
                .eq(Order::getStatus, 1)
                .set(Order::getStatus, 2));
        if (rows == 0) {
            throw new BusinessException("订单状态已变化，请刷新后重试");
        }
    }

    /**
     * 取消订单：0 → 3，并把商品从"已售出(2)"恢复成"在售(1)"
     * 用 @Transactional 保证两步同成同败：如果商品状态恢复失败，订单也不会被取消
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long orderId) {
        Long me = UserContext.getUserId();

        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        // 只有买卖双方可以取消
        if (!order.getBuyerId().equals(me) && !order.getSellerId().equals(me)) {
            throw new BusinessException("无权操作该订单");
        }

        // 只有 0（待卖家确认）可以取消：条件更新 0 → 3
        int rows = orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                .eq(Order::getId, orderId)
                .eq(Order::getStatus, 0)
                .set(Order::getStatus, 3));
        if (rows == 0) {
            throw new BusinessException("只有待卖家确认的订单可以取消");
        }

        // 商品恢复在售：条件更新 2（已售出）→ 1（在售）
        int productRows = productMapper.update(null, new LambdaUpdateWrapper<Product>()
                .eq(Product::getId, order.getProductId())
                .eq(Product::getStatus, 2)
                .set(Product::getStatus, 1));
        if (productRows == 0) {
            // 抛异常 → 事务回滚 → 上面把订单改成已取消的操作也会撤销
            throw new BusinessException("商品状态异常，取消失败");
        }
    }

    @Override
    public PageResult<OrderVO> myList(OrderQueryDTO dto) {
        Long me = UserContext.getUserId();

        int pn = (dto.getPageNum() == null || dto.getPageNum() < 1) ? 1 : dto.getPageNum();
        int ps = (dto.getPageSize() == null || dto.getPageSize() < 1) ? 10 : Math.min(dto.getPageSize(), 50);

        // 组装条件：role 决定查"我买的"还是"我卖的"
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if ("sell".equals(dto.getRole())) {
            wrapper.eq(Order::getSellerId, me);    // 我卖出的
        } else {
            wrapper.eq(Order::getBuyerId, me);     // 我买到的（默认）
        }
        if (dto.getStatus() != null) {
            wrapper.eq(Order::getStatus, dto.getStatus());
        }
        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> page = new Page<>(pn, ps);
        IPage<Order> orderPage = orderMapper.selectPage(page, wrapper);

        List<OrderVO> voList = toVOList(orderPage.getRecords());
        return new PageResult<>(orderPage.getTotal(), orderPage.getCurrent(), orderPage.getSize(), voList);
    }

    /**
     * 订单详情：只有买卖双方可看
     */
    @Override
    public OrderVO detail(Long orderId) {
        Long me = UserContext.getUserId();

        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getBuyerId().equals(me) && !order.getSellerId().equals(me)) {
            throw new BusinessException("无权查看该订单");
        }
        return toVOList(List.of(order)).get(0);
    }

    /**
     * 管理端订单列表：全平台订单，支持状态筛选、关键词（订单号/商品标题）搜索
     */
    @Override
    public PageResult<OrderVO> adminList(Integer status, String keyword, Integer pageNum, Integer pageSize) {
        int pn = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int ps = (pageSize == null || pageSize < 1) ? 10 : Math.min(pageSize, 50);

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        if (StrUtil.isNotBlank(keyword)) {
            // AND (order_no LIKE ? OR product_title LIKE ?)
            wrapper.and(w -> w.like(Order::getOrderNo, keyword)
                    .or()
                    .like(Order::getProductTitle, keyword));
        }
        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> page = new Page<>(pn, ps);
        IPage<Order> orderPage = orderMapper.selectPage(page, wrapper);

        List<OrderVO> voList = toVOList(orderPage.getRecords());
        return new PageResult<>(orderPage.getTotal(), orderPage.getCurrent(), orderPage.getSize(), voList);
    }

    /**
     * Order → OrderVO 转换（不含昵称）
     */
    private OrderVO toVO(Order order) {
        OrderVO vo = new OrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setProductId(order.getProductId());
        vo.setProductTitle(order.getProductTitle());
        vo.setProductCover(order.getProductCover());
        vo.setAmount(order.getAmount());
        vo.setBuyerId(order.getBuyerId());
        vo.setSellerId(order.getSellerId());
        vo.setStatus(order.getStatus());
        vo.setRemark(order.getRemark());
        vo.setCreateTime(order.getCreateTime());
        vo.setReviewed(false);
        return vo;
    }

    /**
     * 批量转换并补充买卖双方昵称（一次查用户，避免 N+1）
     */
    private List<OrderVO> toVOList(List<Order> orders) {
        if (CollUtil.isEmpty(orders)) {
            return new ArrayList<>();
        }

        // 收集所有涉及的用户 id（买家 + 卖家）
        Set<Long> userIds = new HashSet<>();
        for (Order order : orders) {
            userIds.add(order.getBuyerId());
            userIds.add(order.getSellerId());
        }
        Map<Long, User> userMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, user -> user));

        // 一次查出本页订单哪些已经评价过，避免前端每条订单再请求一次（N+1）
        List<Long> orderIds = orders.stream().map(Order::getId).collect(Collectors.toList());
        Set<Long> reviewedOrderIds = reviewMapper.selectList(
                new LambdaQueryWrapper<Review>().in(Review::getOrderId, orderIds)
        ).stream().map(Review::getOrderId).collect(Collectors.toSet());

        return orders.stream().map(order -> {
            OrderVO vo = toVO(order);
            User buyer = userMap.get(order.getBuyerId());
            User seller = userMap.get(order.getSellerId());
            vo.setBuyerNickname(buyer == null ? null : buyer.getNickname());
            vo.setSellerNickname(seller == null ? null : seller.getNickname());
            vo.setReviewed(reviewedOrderIds.contains(order.getId()));
            return vo;
        }).collect(Collectors.toList());
    }
}
