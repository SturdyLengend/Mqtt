package com.mojian.vo;

public class ChartData {
    private String F1006_DESC;
    private String F1006_YCNO;
    private String F1002_CODE;
    private String F1006_CODE;
    public static String API_KEY = "your-api-key";
    public String getF1006_DESC() {
        return F1006_DESC;
    }

    public void setF1006_DESC(String f1006_DESC) {
        F1006_DESC = f1006_DESC;
    }

    public String getF1006_YCNO() {
        return F1006_YCNO;
    }

    public void setF1006_YCNO(String f1006_YCNO) {
        F1006_YCNO = f1006_YCNO;
    }

    public String getF1002_CODE() {
        return F1002_CODE;
    }

    public void setF1002_CODE(String f1002_CODE) {
        F1002_CODE = f1002_CODE;
    }

    public String getF1006_CODE() {
        return F1006_CODE;
    }

    public void setF1006_CODE(String f1006_CODE) {
        F1006_CODE = f1006_CODE;
    }

    @Override
    public String toString() {
        return "ChartData{" +
                "F1006_DESC='" + F1006_DESC + '\'' +
                ", F1006_YCNO='" + F1006_YCNO + '\'' +
                ", F1002_CODE='" + F1002_CODE + '\'' +
                ", F1006_CODE='" + F1006_CODE + '\'' +
                '}';
    }
}
