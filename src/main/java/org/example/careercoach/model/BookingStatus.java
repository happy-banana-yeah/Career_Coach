package org.example.careercoach.model;

/**
 * 预约状态枚举
 */
public enum BookingStatus {
    PENDING("待确认"),
    BOOKING_CREATED("已确认"),
    BOOKING_CANCELLED("已取消"),
    MEETING_ENDED("已结束"),
    NO_SHOW("未出席");

    private final String description;

    BookingStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 检查是否可以取消预约
     */
    public boolean canCancel() {
        return this == BOOKING_CREATED;
    }

    /**
     * 检查是否为终态
     */
    public boolean isTerminal() {
        return this == BOOKING_CANCELLED || this == MEETING_ENDED || this == NO_SHOW;
    }
}
