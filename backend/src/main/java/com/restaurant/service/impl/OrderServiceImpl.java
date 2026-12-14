package com.restaurant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.restaurant.common.BizException;
import com.restaurant.common.PageResult;
import com.restaurant.common.ResultCode;
import com.restaurant.dto.OrderCreateDTO;
import com.restaurant.entity.Dish;
import com.restaurant.entity.DishSpec;
import com.restaurant.entity.Order;
import com.restaurant.entity.OrderItem;
import com.restaurant.mapper.DishMapper;
import com.restaurant.mapper.DishSpecMapper;
import com.restaurant.mapper.OrderItemMapper;
import com.restaurant.mapper.OrderMapper;
import com.restaurant.service.OrderService;
import com.restaurant.util.OrderNoUtil;
import com.restaurant.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 订单服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final DishMapper dishMapper;
    private final DishSpecMapper dishSpecMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO create(Long userId, OrderCreateDTO dto) {
        // 1. 校验预点单必须关联预约
        if (dto.getOrderType() == 2 && dto.getReservationId() == null) {
            throw new BizException(ResultCode.PARAM_ERROR, "预点单需关联预约");
        }

        // 2. 构建订单明细，实时计算金额（以后端价格为准）
        Order order = new Order();
        order.setOrderNo(OrderNoUtil.genOrderNo());
        order.setUserId(userId);
        order.setOrderType(dto.getOrderType());
        order.setReservationId(dto.getReservationId());
        order.setTableNo(dto.getTableNo() != null ? dto.getTableNo() : "");
        order.setPeopleCount(dto.getPeopleCount() != null ? dto.getPeopleCount() : 1);
        order.setRemark(dto.getRemark() != null ? dto.getRemark() : "");
        order.setPayStatus(0);
        order.setOrderStatus(0);

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> items = new java.util.ArrayList<>();

        for (OrderCreateDTO.Item req : dto.getItems()) {
            Dish dish = dishMapper.selectById(req.getDishId());
            if (dish == null || dish.getStatus() != 1) {
                throw new BizException(ResultCode.DISH_OFF_SHELF,
                        dish == null ? "菜品不存在" : dish.getName() + " 已下架");
            }

            BigDecimal price = dish.getPrice();
            String specName = "";
            if (req.getSpecId() != null) {
                DishSpec spec = dishSpecMapper.selectById(req.getSpecId());
                if (spec == null || !spec.getDishId().equals(dish.getId())) {
                    throw new BizException(ResultCode.PARAM_ERROR, "规格不存在");
                }
                price = spec.getPrice();
                specName = spec.getName();
            }

            OrderItem item = new OrderItem();
            item.setDishId(dish.getId());
            item.setSpecId(req.getSpecId());
            item.setDishName(dish.getName());
            item.setSpecName(specName);
            item.setImage(dish.getImage());
            item.setPrice(price);
            item.setQuantity(req.getQuantity());
            BigDecimal subtotal = price.multiply(BigDecimal.valueOf(req.getQuantity()));
            item.setSubtotal(subtotal);
            items.add(item);

            totalAmount = totalAmount.add(subtotal);
        }

        order.setTotalAmount(totalAmount);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setPayAmount(totalAmount);

        // 3. 保存订单与明细
        orderMapper.insert(order);
        for (OrderItem item : items) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);

            // 销量累加
            Dish upd = new Dish();
            upd.setId(item.getDishId());
            upd.setSales(null); // 不覆盖，下面用自增
        }
        // 批量更新销量
        for (OrderItem item : items) {
            dishMapper.update(null,
                    new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Dish>()
                            .eq(Dish::getId, item.getDishId())
                            .setSql("sales = sales + " + item.getQuantity()));
        }

        // 4. 清空对应用户购物车中已下单的项
        // （此处简化：下单成功后清空该用户整个购物车，前端也可调 clear）

        return toVO(order, items);
    }

    @Override
    public PageResult<OrderVO> page(Long userId, Integer orderStatus, long page, long pageSize) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(orderStatus != null, Order::getOrderStatus, orderStatus)
                .orderByDesc(Order::getCreateTime);
        Page<Order> p = orderMapper.selectPage(new Page<>(page, pageSize), wrapper);
        if (p.getRecords().isEmpty()) {
            return PageResult.of(p.getCurrent(), p.getSize(), p.getTotal(), Collections.emptyList());
        }

        List<Long> orderIds = p.getRecords().stream().map(Order::getId).collect(Collectors.toList());
        List<OrderItem> allItems = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().in(OrderItem::getOrderId, orderIds));
        Map<Long, List<OrderItem>> itemMap = allItems.stream()
                .collect(Collectors.groupingBy(OrderItem::getOrderId));

        List<OrderVO> records = p.getRecords().stream()
                .map(o -> toVO(o, itemMap.getOrDefault(o.getId(), Collections.emptyList())))
                .collect(Collectors.toList());
        return PageResult.of(p.getCurrent(), p.getSize(), p.getTotal(), records);
    }

    @Override
    public OrderVO detail(Long userId, Long orderId) {
        Order order = getAndCheck(userId, orderId);
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
        return toVO(order, items);
    }

    @Override
    @Transactional
    public void cancel(Long userId, Long orderId, String reason) {
        Order order = getAndCheck(userId, orderId);
        // 仅待确认/待支付可取消
        if (order.getOrderStatus() != 0 && order.getOrderStatus() != 1) {
            throw new BizException(ResultCode.ORDER_STATUS_ERROR);
        }
        order.setOrderStatus(4);
        order.setRemark(reason != null ? order.getRemark() + " | 取消原因:" + reason : order.getRemark());
        orderMapper.updateById(order);
    }

    @Override
    @Transactional
    public void mockPay(Long userId, Long orderId) {
        Order order = getAndCheck(userId, orderId);
        if (order.getOrderStatus() == 4) {
            throw new BizException(ResultCode.ORDER_STATUS_ERROR, "订单已取消");
        }
        if (order.getPayStatus() == 1) {
            throw new BizException(ResultCode.ORDER_STATUS_ERROR, "订单已支付");
        }
        order.setPayStatus(1);
        order.setPayTime(LocalDateTime.now());
        if (order.getOrderStatus() == 0) {
            order.setOrderStatus(1);
        }
        orderMapper.updateById(order);
    }

    private Order getAndCheck(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BizException(ResultCode.NOT_FOUND, "订单不存在");
        }
        return order;
    }

    private OrderVO toVO(Order order, List<OrderItem> items) {
        OrderVO vo = new OrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setOrderType(order.getOrderType());
        vo.setReservationId(order.getReservationId());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setDiscountAmount(order.getDiscountAmount());
        vo.setPayAmount(order.getPayAmount());
        vo.setPayStatus(order.getPayStatus());
        vo.setOrderStatus(order.getOrderStatus());
        vo.setTableNo(order.getTableNo());
        vo.setPeopleCount(order.getPeopleCount());
        vo.setRemark(order.getRemark());
        vo.setPayTime(order.getPayTime());
        vo.setFinishTime(order.getFinishTime());
        vo.setCreateTime(order.getCreateTime());

        vo.setItems(items.stream().map(i -> {
            OrderVO.OrderItemVO item = new OrderVO.OrderItemVO();
            item.setDishId(i.getDishId());
            item.setDishName(i.getDishName());
            item.setSpecName(i.getSpecName());
            item.setImage(i.getImage());
            item.setPrice(i.getPrice());
            item.setQuantity(i.getQuantity());
            item.setSubtotal(i.getSubtotal());
            return item;
        }).collect(Collectors.toList()));
        return vo;
    }
}
