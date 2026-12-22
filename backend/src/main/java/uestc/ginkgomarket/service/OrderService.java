package uestc.ginkgomarket.service;

import uestc.ginkgomarket.common.PageResult;
import uestc.ginkgomarket.dto.OrderCreateDTO;
import uestc.ginkgomarket.dto.OrderQueryDTO;
import uestc.ginkgomarket.vo.OrderVO;

/**
 * 订单业务接口
 */
public interface OrderService {

    /** 下单，返回订单信息 */
    OrderVO create(OrderCreateDTO dto);

    /** 卖家确认订单：0-待卖家确认 → 1-待买家收货 */
    void confirm(Long orderId);

    /** 买家确认收货：1-待买家收货 → 2-已完成 */
    void receive(Long orderId);

    /** 取消订单（仅待卖家确认状态可取消，同时把商品恢复为在售） */
    void cancel(Long orderId);

    /** 我的订单列表：我买到的 / 我卖出的，支持状态筛选和分页 */
    PageResult<OrderVO> myList(OrderQueryDTO dto);

    /** 订单详情（只有买卖双方能看） */
    OrderVO detail(Long orderId);

    /** 管理端：全平台订单分页列表（状态、关键词筛选） */
    PageResult<OrderVO> adminList(Integer status, String keyword, Integer pageNum, Integer pageSize);
}
