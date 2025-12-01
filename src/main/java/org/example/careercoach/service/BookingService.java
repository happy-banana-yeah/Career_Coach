package org.example.careercoach.service;

import org.example.careercoach.dto.BookingResponse;
import org.example.careercoach.mapper.BookingMapper;
import org.example.careercoach.model.Booking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 预约业务逻辑服务
 */
@Service
public class BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

    @Autowired
    private BookingMapper bookingMapper;

    @Value("${calcom.base-url}")
    private String calcomBaseUrl;

    @Value("${calcom.webhook-url}")
    private String webhookUrl;

    /**
     * 根据用户ID查询预约列表
     */
    public List<BookingResponse> getBookingsByUserId(String userId) {
        // 验证 userId
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("用户ID不能为空");
        }

        if (userId.length() > 100) {
            throw new IllegalArgumentException("用户ID长度不能超过100");
        }

        List<Booking> bookings = bookingMapper.findByUserId(userId);
        log.info("查询到 {} 条预约记录: userId={}", bookings.size(), userId);

        return bookings.stream()
                .map(BookingResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * 生成预约链接
     */
    public String generateBookingUrl(String userId) {
        // 验证 userId
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("用户ID不能为空");
        }

        if (userId.length() > 100) {
            throw new IllegalArgumentException("用户ID长度不能超过100");
        }

        try {
            String encodedWebhookUrl = URLEncoder.encode(webhookUrl, StandardCharsets.UTF_8.name());
            String bookingUrl = String.format("%s?metadata[userId]=%s&webhookUrl=%s",
                    calcomBaseUrl, userId, encodedWebhookUrl);

            log.info("生成预约链接: userId={}", userId);
            return bookingUrl;
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException("URL编码失败", e);
        }
    }

    /**
     * 生成取消预约链接
     */
    public String generateCancelUrl(Long bookingId) {
        // 查询预约记录
        Booking booking = bookingMapper.findById(bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("预约不存在");
        }

        // 验证状态(只有 BOOKING_CREATED 可以取消)
        if (!booking.getStatus().canCancel()) {
            throw new IllegalStateException("预约状态不允许取消,当前状态:" + booking.getStatus().getDescription());
        }

        String cancelUrl = "https://cal.com/booking/" + booking.getCalBookingId() + "/cancel";
        log.info("生成取消链接: bookingId={}, calBookingId={}", bookingId, booking.getCalBookingId());
        return cancelUrl;
    }
}
