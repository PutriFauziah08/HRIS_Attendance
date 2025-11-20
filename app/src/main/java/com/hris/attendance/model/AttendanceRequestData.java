package com.hris.attendance.model;

import java.util.List;

public class AttendanceRequestData {
    private List<RequestItem> data;
    private Pagination pagination;

    public List<RequestItem> getData() { return data; }
    public Pagination getPagination() { return pagination; }

    public static class RequestItem {
        private int id;
        private int employee_id;
        private String request_type;
        private String description;
        private String start_date;
        private String end_date;
        private String latitude;
        private String longitude;
        private String status;
        private String created_at;
        private String updated_at;

        public int getId() { return id; }
        public int getEmployee_id() { return employee_id; }
        public String getRequest_type() { return request_type; }
        public String getDescription() { return description; }
        public String getStart_date() { return start_date; }
        public String getEnd_date() { return end_date; }
        public String getLatitude() { return latitude; }
        public String getLongitude() { return longitude; }
        public String getStatus() { return status; }
        public String getCreated_at() { return created_at; }
        public String getUpdated_at() { return updated_at; }
    }

    public static class Pagination {
        private int total;
        private int limit;
        private int page;

        public int getTotal() { return total; }
        public int getLimit() { return limit; }
        public int getPage() { return page; }
    }
}
