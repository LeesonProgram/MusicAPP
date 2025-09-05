package com.example.myapplication.data;

import java.io.Serializable;

public class MusicHomePageResponse implements Serializable {
    private int code;
    private String msg;
    private Page<HomePageInfo> data;

    public MusicHomePageResponse() {
    }

    public MusicHomePageResponse(int code, String msg, Page<HomePageInfo> data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Page<HomePageInfo> getData() {
        return data;
    }

    public void setData(Page<HomePageInfo> data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "MusicHomePageResponse{" +
                "code=" + code +
                ", msg='" + msg + '\'' +
                ", data=" + data +
                '}';
    }
}
