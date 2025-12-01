package org.example.careercoach.dto;

/**
 * 取消预约请求
 */
public class CancelBookingRequest {
    private Long bookingId;

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }
}
