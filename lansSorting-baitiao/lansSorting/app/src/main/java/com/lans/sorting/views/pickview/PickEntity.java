package com.lans.sorting.views.pickview;

public class PickEntity {
    private String name;

    public PickEntity(String name) {
        this.name = name;
    }

    public PickEntity(int name) {
        this.name = String.valueOf(name);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setName(int name) {
        this.name = String.valueOf(name);
    }
}
