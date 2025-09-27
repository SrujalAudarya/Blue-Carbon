package com.codehunter.bluecarbon;
public class UploadItem {

    private String url;
    private boolean isVideo;
    private double latitude;
    private double longitude;
    private String time;

    // 🔹 New fields
    private String address;
    private String description;

    // ✅ Firebase empty constructor
    public UploadItem() {
        // required empty constructor for Firebase
    }

    // ✅ Full constructor with new fields
    public UploadItem(String url, boolean isVideo, double latitude, double longitude,
                      String time, String address, String description) {
        this.url = url;
        this.isVideo = isVideo;
        this.latitude = latitude;
        this.longitude = longitude;
        this.time = time;
        this.address = address;
        this.description = description;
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

    // 🔹 New getters/setters
    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
