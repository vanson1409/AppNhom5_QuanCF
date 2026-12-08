package com.zson.appnhom5_quancf.model;

public class WorkSchedule {
    private int id;
    private int staffId;
    private String staffName;
    private String workDate; // yyyy-MM-dd
    private String shiftCode; // "CA_1", "CA_2", "CA_3"
    private String positionNote; // "Pha chế", "Thu ngân", "Phục vụ & Kho"

    public WorkSchedule() {
    }

    public WorkSchedule(int id, int staffId, String staffName, String workDate, String shiftCode, String positionNote) {
        this.id = id;
        this.staffId = staffId;
        this.staffName = staffName;
        this.workDate = workDate;
        this.shiftCode = shiftCode;
        this.positionNote = positionNote;
    }

    public WorkSchedule(int staffId, String workDate, String shiftCode, String positionNote) {
        this.staffId = staffId;
        this.workDate = workDate;
        this.shiftCode = shiftCode;
        this.positionNote = positionNote;
    }

    public static String getShiftLabel(String shiftCode) {
        if (shiftCode == null) return "";
        switch (shiftCode.trim().toUpperCase()) {
            case "CA_1":
                return "Ca 1 - Sáng (06:30 - 12:00)";
            case "CA_2":
                return "Ca 2 - Chiều (12:00 - 17:30)";
            case "CA_3":
                return "Ca 3 - Tối (17:30 - 22:30)";
            default:
                return shiftCode;
        }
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

    public String getPositionNote() {
        return positionNote;
    }

    public void setPositionNote(String positionNote) {
        this.positionNote = positionNote;
    }
}
