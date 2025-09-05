package com.example.myapplication.data;

import java.io.Serializable;
import java.util.List;

public class Page<T> implements Serializable {
    private List<T> records;
    private int total;
    private int size;
    private int current;
    private int pages;

    public Page() {
    }

    public Page(List<T> records, int total, int size, int current, int pages) {
        this.records = records;
        this.total = total;
        this.size = size;
        this.current = current;
        this.pages = pages;
    }

    public List<T> getRecords() {
        return records;
    }

    public void setRecords(List<T> records) {
        this.records = records;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public int getCurrent() {
        return current;
    }

    public void setCurrent(int current) {
        this.current = current;
    }

    public int getPages() {
        return pages;
    }

    public void setPages(int pages) {
        this.pages = pages;
    }

    @Override
    public String toString() {
        return "Page{" + "records=" + records + ", total=" + total + ", size=" + size + ", current=" + current + ", pages=" + pages + '}';
    }
}
