package com.example.myapplication.data;

import java.io.Serializable;
import java.util.List;

public class HomePageInfo implements Serializable {
    private int moduleConfigId;
    private String moduleName;
    private int style;
    private List<MusicInfo> musicInfoList;

    public HomePageInfo() {
    }

    public HomePageInfo(int moduleConfigId, String moduleName, int style,
                        List<MusicInfo> musicInfoList) {
        this.moduleConfigId = moduleConfigId;
        this.moduleName = moduleName;
        this.style = style;
        this.musicInfoList = musicInfoList;
    }

    public int getModuleConfigId() {
        return moduleConfigId;
    }

    public void setModuleConfigId(int moduleConfigId) {
        this.moduleConfigId = moduleConfigId;
    }

    public String getModuleName() {
        return moduleName;
    }

    public void setModuleName(String moduleName) {
        this.moduleName = moduleName;
    }

    public int getStyle() {
        return style;
    }

    public void setStyle(int style) {
        this.style = style;
    }

    public List<MusicInfo> getMusicInfoList() {
        return musicInfoList;
    }

    public void setMusicInfoList(List<MusicInfo> musicInfoList) {
        this.musicInfoList = musicInfoList;
    }

    @Override
    public String toString() {
        return "HomePageInfo{" +
                "moduleConfigId=" + moduleConfigId +
                ", moduleName='" + moduleName + '\'' +
                ", style=" + style +
                ", musicInfoList=" + musicInfoList +
                '}';
    }
}