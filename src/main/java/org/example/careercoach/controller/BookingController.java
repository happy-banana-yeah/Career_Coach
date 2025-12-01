package org.example.careercoach.controller;

import org.example.careercoach.dto.*;
import org.example.careercoach.service.BookingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 预约管理接口
 */
@RestController
@RequestMapping("/api")
public class BookingController {

    private static final Logger log = LoggerFactory.getLogger(BookingController.class);

    @Autowired
    private BookingService bookingService;

    /**
     * 查询我的预约列表
     */
    @GetMapping("/bookings")
    public ResponseEntity<Result<List<BookingResponse>>> getBookings(@RequestParam String userId) {
        log.info("查询预约列表: userId={}", userId);
        List<BookingResponse> bookings = bookingService.getBookingsByUserId(userId);
        return ResponseEntity.ok(Result.success("查询成功", bookings));
    }

    /**
     * 获取预约链接
     */
    @PostMapping("/booking-url")
    public ResponseEntity<Result<BookingUrlResponse>> getBookingUrl(@RequestBody BookingUrlRequest request) {
        log.info("生成预约链接: userId={}", request.getUserId());
        String bookingUrl = bookingService.generateBookingUrl(request.getUserId());

        BookingUrlResponse response = new BookingUrlResponse();
        response.setBookingUrl(bookingUrl);

        return ResponseEntity.ok(Result.success("预约链接生成成功", response));
    }

    /**
     * 取消预约
     */
    @PostMapping("/bookings/cancel")
    public ResponseEntity<Result<CancelBookingResponse>> cancelBooking(@RequestBody CancelBookingRequest request) {
        log.info("取消预约: bookingId={}", request.getBookingId());
        String cancelUrl = bookingService.generateCancelUrl(request.getBookingId());

        CancelBookingResponse response = new CancelBookingResponse();
        response.setCancelUrl(cancelUrl);

        return ResponseEntity.ok(Result.success("取消链接生成成功", response));
    }
}
