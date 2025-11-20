package com.hris.attendance.model;

import java.util.List;

public class AttendanceHistoryData {
    private List<AttendanceItem> data;
    private Pagination pagination;

    public List<AttendanceItem> getData() { return data; }
    public Pagination getPagination() { return pagination; }

    public static class AttendanceItem {
        private int id;
        private int employee_id;
        private String work_date;
        private String start_time;
        private String end_time;
        private String work_mode;
        private int office_id;
        private String office_name;
        private String ci_latitude;
        private String ci_longitude;
        private String ci_photo_url;
        private String co_latitude;
        private String co_longitude;
        private String co_photo_url;
        private String created_at;
        private String updated_at;

        // Getter semua field
        public int getId() { return id; }
        public int getEmployee_id() { return employee_id; }
        public String getWork_date() { return work_date; }
        public String getStart_time() { return start_time; }
        public String getEnd_time() { return end_time; }
        public String getWork_mode() { return work_mode; }
        public int getOffice_id() { return office_id; }
        public String getOffice_name() { return office_name; }
        public String getCi_latitude() { return ci_latitude; }
        public String getCi_longitude() { return ci_longitude; }
        public String getCi_photo_url() { return ci_photo_url; }
        public String getCo_latitude() { return co_latitude; }
        public String getCo_longitude() { return co_longitude; }
        public String getCo_photo_url() { return co_photo_url; }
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