package org.example.careercoach.dto;

/**
 * 取消预约响应
 */
public class CancelBookingResponse {
    private String cancelUrl;

    public String getCancelUrl() {
        return cancelUrl;
    }

    public void setCancelUrl(String cancelUrl) {
        this.cancelUrl = cancelUrl;
    }
}
