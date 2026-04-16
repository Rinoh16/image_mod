package com.example.demo.model;

public class ImageRecord {

    private String tag;
    private String imagePath;
    private String metadataJson;

    public ImageRecord() {
    }

    public ImageRecord(String tag, String imagePath, String metadataJson) {
        this.tag = tag;
        this.imagePath = imagePath;
        this.metadataJson = metadataJson;
    }

    public String getTag() {
        return tag;
    }

    public String getImagePath() {
        return imagePath;
    }

    public String getMetadataJson() {
        return metadataJson;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public void setMetadataJson(String metadataJson) {
        this.metadataJson = metadataJson;
    }
}