package org.example.careercoach.controller;

import org.example.careercoach.dto.Result;
import org.example.careercoach.dto.WebhookPayload;
import org.example.careercoach.service.WebhookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Webhook 回调接口
 */
@RestController
@RequestMapping("/api/webhook")
public class WebhookController {

    private static final Logger log = LoggerFactory.getLogger(WebhookController.class);

    @Autowired
    private WebhookService webhookService;

    /**
     * 接收 Cal.com Webhook 回调
     */
    @PostMapping("/cal")
    public ResponseEntity<Result<Void>> handleCalWebhook(@RequestBody WebhookPayload webhookPayload) {
        String triggerEvent = webhookPayload.getTriggerEvent();
        log.info("接收到 Webhook: triggerEvent={}", triggerEvent);

        try {
            switch (triggerEvent) {
                case "BOOKING_CREATED":
                    webhookService.handleBookingCreated(webhookPayload);
                    return ResponseEntity.ok(Result.success("预约创建成功"));

                case "BOOKING_CANCELLED":
                    webhookService.handleBookingCancelled(webhookPayload);
                    return ResponseEntity.ok(Result.success("预约取消成功"));

                case "MEETING_ENDED":
                    webhookService.handleMeetingEnded(webhookPayload);
                    return ResponseEntity.ok(Result.success("会议结束"));

                case "BOOKING_NO_SHOW":
                    webhookService.handleNoShow(webhookPayload);
                    return ResponseEntity.ok(Result.success("预约未出席"));

                default:
                    log.warn("未知事件类型: {}", triggerEvent);
                    return ResponseEntity.ok(Result.success("事件已接收"));
            }
        } catch (IllegalArgumentException e) {
            log.error("Webhook 处理失败: {}", e.getMessage());
            throw e;
        }
    }
}
