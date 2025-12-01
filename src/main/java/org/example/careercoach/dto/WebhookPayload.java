package org.example.careercoach.dto;

import java.util.List;
import java.util.Map;

/**
 * Cal.com Webhook 回调数据
 */
public class WebhookPayload {
    private String triggerEvent;
    private String createdAt;
    private PayloadData payload;

    public static class PayloadData {
        private String uid;
        private String title;
        private String startTime;
        private String endTime;
        private List<Attendee> attendees;
        private Organizer organizer;
        private Map<String, String> metadata;

        public String getUid() {
            return uid;
        }

        public void setUid(String uid) {
            this.uid = uid;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getStartTime() {
            return startTime;
        }

        public void setStartTime(String startTime) {
            this.startTime = startTime;
        }

        public String getEndTime() {
            return endTime;
        }

        public void setEndTime(String endTime) {
            this.endTime = endTime;
        }

        public List<Attendee> getAttendees() {
            return attendees;
        }

        public void setAttendees(List<Attendee> attendees) {
            this.attendees = attendees;
        }

        public Organizer getOrganizer() {
            return organizer;
        }

        public void setOrganizer(Organizer organizer) {
            this.organizer = organizer;
        }

        public Map<String, String> getMetadata() {
            return metadata;
        }

        public void setMetadata(Map<String, String> metadata) {
            this.metadata = metadata;
        }
    }

    public static class Attendee {
        private String name;
        private String email;
        private String timeZone;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getTimeZone() {
            return timeZone;
        }

        public void setTimeZone(String timeZone) {
            this.timeZone = timeZone;
        }
    }

    public static class Organizer {
        private String name;
        private String email;
        private String timeZone;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getTimeZone() {
            return timeZone;
        }

        public void setTimeZone(String timeZone) {
            this.timeZone = timeZone;
        }
    }

    public String getTriggerEvent() {
        return triggerEvent;
    }

    public void setTriggerEvent(String triggerEvent) {
        this.triggerEvent = triggerEvent;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public PayloadData getPayload() {
        return payload;
    }

    public void setPayload(PayloadData payload) {
        this.payload = payload;
    }
}
