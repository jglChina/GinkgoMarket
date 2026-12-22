package uestc.ginkgomarket.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import uestc.ginkgomarket.entity.Category;
import uestc.ginkgomarket.entity.Order;
import uestc.ginkgomarket.entity.Product;
import uestc.ginkgomarket.entity.User;
import uestc.ginkgomarket.mapper.CategoryMapper;
import uestc.ginkgomarket.mapper.OrderMapper;
import uestc.ginkgomarket.mapper.ProductMapper;
import uestc.ginkgomarket.mapper.UserMapper;
import uestc.ginkgomarket.service.StatsService;
import uestc.ginkgomarket.vo.DashboardVO;
import uestc.ginkgomarket.vo.NameValueVO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据统计业务实现
 */
@Service
public class StatsServiceImpl implements StatsService {

    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("MM-dd");

    /** 订单状态名称，下标对应 status 0~3 */
    private static final String[] ORDER_STATUS_NAMES = {"待卖家确认", "待买家收货", "已完成", "已取消"};

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public DashboardVO dashboard() {
        DashboardVO vo = new DashboardVO();

        // ===== 1. 概览统计 =====
        // selectCount(null) 表示无条件，逻辑删除的 deleted=0 会自动带上
        vo.setUserCount(userMapper.selectCount(null));
        vo.setProductCount(productMapper.selectCount(null));
        vo.setOnSaleCount(productMapper.selectCount(
                new LambdaQueryWrapper<Product>().eq(Product::getStatus, 1)));
        vo.setOrderCount(orderMapper.selectCount(null));

        // 已完成订单的成交总额：用 SQL 聚合 SUM(amount)，不必把所有订单查到内存里再加
        // QueryWrapper 用字符串列名；selectObjs 取查询结果的第一列
        QueryWrapper<Order> sumWrapper = new QueryWrapper<>();
        sumWrapper.select("IFNULL(SUM(amount), 0)")
                .eq("status", 2);
        List<Object> sumResult = orderMapper.selectObjs(sumWrapper);
        BigDecimal total = (sumResult.isEmpty() || sumResult.get(0) == null)
                ? BigDecimal.ZERO
                : new BigDecimal(sumResult.get(0).toString());
        vo.setCompletedAmount(total);

        // ===== 2. 近 7 天趋势（含今天，共 7 天） =====
        List<String> dates = new ArrayList<>();
        List<Long> productCounts = new ArrayList<>();
        List<Long> orderCounts = new ArrayList<>();
        List<Long> userCounts = new ArrayList<>();

        LocalDate today = LocalDate.now();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = today.minusDays(i);
            LocalDateTime dayStart = day.atStartOfDay();          // 当天 00:00:00
            LocalDateTime nextDayStart = dayStart.plusDays(1);    // 次日 00:00:00

            dates.add(day.format(DAY_FORMAT));

            // 左闭右开区间 [dayStart, nextDayStart)：避免 23:59:59 到次日 00:00 的边界重复/遗漏
            productCounts.add(productMapper.selectCount(new LambdaQueryWrapper<Product>()
                    .ge(Product::getCreateTime, dayStart)
                    .lt(Product::getCreateTime, nextDayStart)));
            orderCounts.add(orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                    .ge(Order::getCreateTime, dayStart)
                    .lt(Order::getCreateTime, nextDayStart)));
            userCounts.add(userMapper.selectCount(new LambdaQueryWrapper<User>()
                    .ge(User::getCreateTime, dayStart)
                    .lt(User::getCreateTime, nextDayStart)));
        }
        vo.setDates(dates);
        vo.setProductCounts(productCounts);
        vo.setOrderCounts(orderCounts);
        vo.setUserCounts(userCounts);

        // ===== 3. 分类商品数量（饼图） =====
        List<Category> categories = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>().orderByAsc(Category::getSort));
        List<NameValueVO> categoryStats = new ArrayList<>();
        for (Category category : categories) {
            Long count = productMapper.selectCount(new LambdaQueryWrapper<Product>()
                    .eq(Product::getCategoryId, category.getId()));
            NameValueVO item = new NameValueVO();
            item.setName(category.getName());
            item.setValue(count);
            categoryStats.add(item);
        }
        vo.setCategoryStats(categoryStats);

        // ===== 4. 订单状态分布（环形图） =====
        List<NameValueVO> orderStatusStats = new ArrayList<>();
        for (int status = 0; status <= 3; status++) {
            Long count = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                    .eq(Order::getStatus, status));
            NameValueVO item = new NameValueVO();
            item.setName(ORDER_STATUS_NAMES[status]);
            item.setValue(count);
            orderStatusStats.add(item);
        }
        vo.setOrderStatusStats(orderStatusStats);

        return vo;
    }
}
