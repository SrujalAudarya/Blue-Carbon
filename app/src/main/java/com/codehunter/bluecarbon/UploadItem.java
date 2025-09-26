package com.codehunter.bluecarbon;

public class UploadItem {

    private String url;
    private boolean isVideo;
    private double latitude;
    private double longitude;
    private String time;

    // ✅ Firebase needs an empty constructor
    public UploadItem() {
        // required empty constructor for Firebase
    }

    // ✅ Your own full constructor
    public UploadItem(String url, boolean isVideo, double latitude, double longitude, String time) {
        this.url = url;
        this.isVideo = isVideo;
        this.latitude = latitude;
        this.longitude = longitude;
        this.time = time;
    }

    // ✅ Getters and Setters (Firebase uses these)
    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public boolean isVideo() {
        return isVideo;
    }

    public void setVideo(boolean video) {
        isVideo = video;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }
}
