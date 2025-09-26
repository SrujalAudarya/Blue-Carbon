package com.codehunter.bluecarbon;
public class UploadItem {
    public String url;
    public boolean isVideo;
    public double lat;
    public double lng;
    public String time;

    public UploadItem(String url, boolean isVideo, double lat, double lng, String time) {
        this.url = url; this.isVideo = isVideo; this.lat = lat; this.lng = lng; this.time = time;
    }
}

