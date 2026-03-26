package com.mojian.vo;

public class ChildData {
    private String value;       // 对应原数据的F1006_CODE
    private String label;       // 处理后的子项描述
    private String nYcNo;       // 关联编号

    public String getValue() {
        return value;
    }

    public ChildData(String value, String label, String nYcNo) {
        this.value = value;
        this.label = label;
        this.nYcNo = nYcNo;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getnYcNo() {
        return nYcNo;
    }

    public void setnYcNo(String nYcNo) {
        this.nYcNo = nYcNo;
    }
}
