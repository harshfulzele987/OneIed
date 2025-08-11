package com.oneIed.Entity;

import java.util.List;

public class Method {

    private String methodSigniture;
    private Integer id;
    private List<Integer> connectionList;

    public  Method()
    {
        methodSigniture = "";
        id = null;
        connectionList = null;
    }

    public String getMethodSigniture() {
        return methodSigniture;
    }

    public void setMethodSigniture(String methodSigniture) {
        this.methodSigniture = methodSigniture;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public List<Integer> getConnectionList() {
        return connectionList;
    }

    public void setConnectionList(List<Integer> connectionList) {
        this.connectionList = connectionList;
    }

    @Override
    public String toString() {
        return "Method{" +
                "methodSigniture='" + methodSigniture + '\'' +
                ", id=" + id +
                ", connectionList=" + connectionList +
                '}';
    }
}
