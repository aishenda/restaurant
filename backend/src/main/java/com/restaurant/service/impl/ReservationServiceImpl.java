package com.restaurant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.restaurant.common.BizException;
import com.restaurant.common.PageResult;
import com.restaurant.common.ResultCode;
import com.restaurant.dto.ReservationCreateDTO;
import com.restaurant.entity.Reservation;
import com.restaurant.mapper.ReservationMapper;
import com.restaurant.service.ReservationService;
import com.restaurant.util.OrderNoUtil;
import com.restaurant.vo.ReservationVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 预约服务实现
 */
@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private final ReservationMapper reservationMapper;

    /** 状态文案 */
    private static final List<String> STATUS_TEXT =
            Arrays.asList("待确认", "已确认", "已取消", "已完成", "已拒绝");

    @Override
    public ReservationVO create(Long userId, ReservationCreateDTO dto) {
        LocalDate date = LocalDate.parse(dto.getReservationDate());
        if (date.isBefore(LocalDate.now())) {
            throw new BizException(ResultCode.PARAM_ERROR, "预约日期不能早于今天");
        }

        Reservation reservation = new Reservation();
        reservation.setReservationNo(OrderNoUtil.genReservationNo());
        reservation.setUserId(userId);
        reservation.setName(dto.getName());
        reservation.setPhone(dto.getPhone());
        reservation.setPeopleCount(dto.getPeopleCount());
        reservation.setReservationDate(date);
        reservation.setReservationTime(dto.getReservationTime());
        reservation.setRemark(dto.getRemark() != null ? dto.getRemark() : "");
        reservation.setStatus(0);
        reservationMapper.insert(reservation);

        return toVO(reservation);
    }

    @Override
    public PageResult<ReservationVO> page(Long userId, Integer status, long page, long pageSize) {
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getUserId, userId)
                .eq(status != null, Reservation::getStatus, status)
                .orderByDesc(Reservation::getCreateTime);
        Page<Reservation> p = reservationMapper.selectPage(new Page<>(page, pageSize), wrapper);
        List<ReservationVO> records = p.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return PageResult.of(p.getCurrent(), p.getSize(), p.getTotal(), records);
    }

    @Override
    public ReservationVO detail(Long userId, Long reservationId) {
        Reservation reservation = getAndCheck(userId, reservationId);
        return toVO(reservation);
    }

    @Override
    public void cancel(Long userId, Long reservationId, String reason) {
        Reservation reservation = getAndCheck(userId, reservationId);
        // 仅待确认/已确认可取消
        if (reservation.getStatus() != 0 && reservation.getStatus() != 1) {
            throw new BizException(ResultCode.RESERVATION_STATUS_ERROR);
        }
        reservation.setStatus(2);
        reservation.setCancelReason(reason != null ? reason : "用户取消");
        reservation.setUpdateTime(LocalDateTime.now());
        reservationMapper.updateById(reservation);
    }

    private Reservation getAndCheck(Long userId, Long reservationId) {
        Reservation reservation = reservationMapper.selectById(reservationId);
        if (reservation == null || !reservation.getUserId().equals(userId)) {
            // 越权或不存在统一返回"不存在"，防止横向越权探测
            throw new BizException(ResultCode.NOT_FOUND, "预约不存在");
        }
        return reservation;
    }

    private ReservationVO toVO(Reservation r) {
        ReservationVO vo = new ReservationVO();
        vo.setId(r.getId());
        vo.setReservationNo(r.getReservationNo());
        vo.setName(r.getName());
        vo.setPhone(r.getPhone());
        vo.setPeopleCount(r.getPeopleCount());
        vo.setReservationDate(r.getReservationDate());
        vo.setReservationTime(r.getReservationTime());
        vo.setRemark(r.getRemark());
        vo.setStatus(r.getStatus());
        vo.setStatusText(r.getStatus() != null && r.getStatus() >= 0 && r.getStatus() < STATUS_TEXT.size()
                ? STATUS_TEXT.get(r.getStatus()) : "未知");
        vo.setCancelReason(r.getCancelReason());
        vo.setCreateTime(r.getCreateTime());
        return vo;
    }
}
