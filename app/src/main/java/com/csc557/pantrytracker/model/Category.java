package com.csc557.pantrytracker.model;

/**
 * One row of the categories table.
 */
public class Category {

    private long id;
    private String name;

    public Category(long id, String name) {
        this.id = id;
        this.name = name;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // The category Spinner shows whatever toString() returns.
    @Override
    public String toString() {
        return name;
    }
}
