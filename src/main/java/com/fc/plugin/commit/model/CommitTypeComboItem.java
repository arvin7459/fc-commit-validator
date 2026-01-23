package com.fc.plugin.commit.model;

import java.util.Objects;

public class CommitTypeComboItem {

    private String key;

    private String remark;


    public CommitTypeComboItem() {}

    public CommitTypeComboItem(String key, String remark) {
        this.key = key;
        this.remark = remark;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    @Override
    public String toString() {
        if (key == null || key.isBlank()) {
            return " ";
        } else {
            return key + " - " + remark;
        }
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        CommitTypeComboItem that = (CommitTypeComboItem) o;
        return Objects.equals(key, that.key);
    }

    @Override
    public int hashCode() {
        return Objects.hash(key);
    }
}
