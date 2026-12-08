package com.zson.appnhom5_quancf.model;

public class ShiftRegistration {
    private int id;
    private int staffId;
    private String staffName;
    private String workDate; // yyyy-MM-dd
    private String shiftCode; // "CA_1", "CA_2", "CA_3"
    private String note;
    private String status; // "CHO_DUYET", "DA_XEP_CA", "TU_CHOI"
    private String createdAt;

    public ShiftRegistration() {
    }

    public ShiftRegistration(int id, int staffId, String staffName, String workDate, String shiftCode, String note, String status, String createdAt) {
        this.id = id;
        this.staffId = staffId;
        this.staffName = staffName;
        this.workDate = workDate;
        this.shiftCode = shiftCode;
        this.note = note;
        this.status = status;
        this.createdAt = createdAt;
    }

    public ShiftRegistration(int staffId, String workDate, String shiftCode, String note, String status, String createdAt) {
        this.staffId = staffId;
        this.workDate = workDate;
        this.shiftCode = shiftCode;
        this.note = note;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStaffId() {
        return staffId;
    }

    public void setStaffId(int staffId) {
        this.staffId = staffId;
    }

    public String getStaffName() {
        return staffName;
    }

    public void setStaffName(String staffName) {
        this.staffName = staffName;
    }

    public String getWorkDate() {
        return workDate;
    }

    public void setWorkDate(String workDate) {
        this.workDate = workDate;
    }

    public String getShiftCode() {
        return shiftCode;
    }

    public void setShiftCode(String shiftCode) {
        this.shiftCode = shiftCode;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
