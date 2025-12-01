package org.example.careercoach.service;

import org.example.careercoach.dto.WebhookPayload;
import org.example.careercoach.mapper.BookingMapper;
import org.example.careercoach.model.Booking;
import org.example.careercoach.model.BookingStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Webhook 处理服务
 */
@Service
public class WebhookService {

    private static final Logger log = LoggerFactory.getLogger(WebhookService.class);

    @Autowired
    private BookingMapper bookingMapper;

    /**
     * 处理预约创建事件
     */
    public void handleBookingCreated(WebhookPayload webhookPayload) {
        WebhookPayload.PayloadData payload = webhookPayload.getPayload();

        // 字段验证
        validateBookingPayload(payload);

        // 幂等性检查
        String calBookingId = payload.getUid();
        Booking existingBooking = bookingMapper.findByCalBookingId(calBookingId);
        if (existingBooking != null) {
            log.warn("预约已存在,跳过处理: calBookingId={}", calBookingId);
            return;
        }

        // 解析预约数据
        Booking booking = new Booking();
        booking.setCalBookingId(calBookingId);

        // 从 metadata 获取 userId
        if (payload.getMetadata() != null && payload.getMetadata().containsKey("userId")) {
            booking.setUserId(payload.getMetadata().get("userId"));
        } else {
            throw new IllegalArgumentException("缺少必填字段: metadata.userId");
        }

        // 用户信息(从 attendees 获取)
        if (payload.getAttendees() != null && !payload.getAttendees().isEmpty()) {
            WebhookPayload.Attendee attendee = payload.getAttendees().get(0);
            booking.setUserName(attendee.getName());
            booking.setUserEmail(attendee.getEmail());
        } else {
            throw new IllegalArgumentException("缺少必填字段: attendees");
        }

        // 导师信息
        if (payload.getOrganizer() != null) {
            booking.setCoachName(payload.getOrganizer().getName());
            booking.setCoachEmail(payload.getOrganizer().getEmail());
        } else {
            throw new IllegalArgumentException("缺少必填字段: organizer");
        }

        // 时间信息(ISO 8601格式转换为LocalDateTime)
        booking.setStartTime(parseDateTime(payload.getStartTime()));
        booking.setEndTime(parseDateTime(payload.getEndTime()));

        // 设置状态
        booking.setStatus(BookingStatus.BOOKING_CREATED);

        // 保存到数据库
        bookingMapper.insertBooking(booking);
        log.info("预约创建成功: calBookingId={}, userId={}", calBookingId, booking.getUserId());
    }

    /**
     * 处理预约取消事件
     */
    public void handleBookingCancelled(WebhookPayload webhookPayload) {
        String calBookingId = webhookPayload.getPayload().getUid();
        if (calBookingId == null || calBookingId.isBlank()) {
            throw new IllegalArgumentException("缺少必填字段: payload.uid");
        }

        int updated = bookingMapper.updateStatus(calBookingId, BookingStatus.BOOKING_CANCELLED);
        if (updated > 0) {
            log.info("预约取消成功: calBookingId={}", calBookingId);
        } else {
            log.warn("预约不存在或已取消: calBookingId={}", calBookingId);
        }
    }

    /**
     * 处理会议结束事件
     */
    public void handleMeetingEnded(WebhookPayload webhookPayload) {
        String calBookingId = webhookPayload.getPayload().getUid();
        if (calBookingId == null || calBookingId.isBlank()) {
            throw new IllegalArgumentException("缺少必填字段: payload.uid");
        }

        int updated = bookingMapper.updateStatus(calBookingId, BookingStatus.MEETING_ENDED);
        if (updated > 0) {
            log.info("会议结束: calBookingId={}", calBookingId);
        } else {
            log.warn("预约不存在: calBookingId={}", calBookingId);
        }
    }

    /**
     * 处理未出席事件
     */
    public void handleNoShow(WebhookPayload webhookPayload) {
        String calBookingId = webhookPayload.getPayload().getUid();
        if (calBookingId == null || calBookingId.isBlank()) {
            throw new IllegalArgumentException("缺少必填字段: payload.uid");
        }

        int updated = bookingMapper.updateStatus(calBookingId, BookingStatus.NO_SHOW);
        if (updated > 0) {
            log.info("预约未出席: calBookingId={}", calBookingId);
        } else {
            log.warn("预约不存在: calBookingId={}", calBookingId);
        }
    }

    /**
     * 验证 Webhook 负载必填字段
     */
    private void validateBookingPayload(WebhookPayload.PayloadData payload) {
        if (payload.getUid() == null || payload.getUid().isBlank()) {
            throw new IllegalArgumentException("缺少必填字段: payload.uid");
        }
        if (payload.getStartTime() == null || payload.getStartTime().isBlank()) {
            throw new IllegalArgumentException("缺少必填字段: payload.startTime");
        }
        if (payload.getEndTime() == null || payload.getEndTime().isBlank()) {
            throw new IllegalArgumentException("缺少必填字段: payload.endTime");
        }
    }

    /**
     * 解析 ISO 8601 时间字符串为 LocalDateTime
     */
    private LocalDateTime parseDateTime(String dateTimeStr) {
        try {
            return ZonedDateTime.parse(dateTimeStr, DateTimeFormatter.ISO_DATE_TIME).toLocalDateTime();
        } catch (Exception e) {
            throw new IllegalArgumentException("时间格式错误: " + dateTimeStr, e);
        }
    }
}
