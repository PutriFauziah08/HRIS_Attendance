package com.hris.attendance.model;

public class AttendanceStatusData {
    private String status;
    private String work_date;
    private String work_mode;
    private String last_action_time;
    private String message;
    private String next_action;

    public String getStatus() { return status; }
    public String getWork_date() { return work_date; }
    public String getWork_mode() { return work_mode; }
    public String getLast_action_time() { return last_action_time; }
    public String getMessage() { return message; }
    public String getNext_action() { return next_action; }
}