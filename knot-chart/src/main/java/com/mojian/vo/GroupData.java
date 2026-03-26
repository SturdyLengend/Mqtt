package com.mojian.vo;

import java.util.List;

public class GroupData {
    private String value;       // 对应原数据的F1002_CODE
    private String label;       // 生成的组描述，如PCS123
    private List<ChildData> children; // 子项列表


    public GroupData(String value, String label, List<ChildData> children) {
        this.value = value;
        this.label = label;
        this.children = children;
    }


    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getLabel() {
        return label;
    }

    public List<ChildData> getChildren() {
        return children;
    }

    public void setChildren(List<ChildData> children) {
        this.children = children;
    }

    public void setLabel(String label) {
        this.label = label;
    }
}
