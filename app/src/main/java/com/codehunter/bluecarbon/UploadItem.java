package com.codehunter.bluecarbon;

import java.util.List; // Import List

public class UploadItem {
    private List<String> mediaUrls; // Change to List<String>
    private boolean isVideo; // This might become less relevant if mixed media is allowed
    // You might remove it or use a different flag if each item in list can be different type
    private double latitude;
    private double longitude;
    private String timestamp;
    private String projectTitle;
    private String locationAddress;
    private String speciesQuantity;
    private String status; // Default to "Pending"

    public UploadItem() {
        // Default constructor required for Firebase
    }

    // Updated constructor
    public UploadItem(List<String> mediaUrls, double latitude, double longitude,
                      String timestamp, String projectTitle, String locationAddress,
                      String speciesQuantity) {
        this.mediaUrls = mediaUrls;
        this.latitude = latitude;
        this.longitude = longitude;
        this.timestamp = timestamp;
        this.projectTitle = projectTitle;
        this.locationAddress = locationAddress;
        this.speciesQuantity = speciesQuantity;
        this.status = "Pending"; // Default status
    }

    // Getters
    public List<String> getMediaUrls() { // Updated getter
        return mediaUrls;
    }

    // You might need to decide if isVideo is still relevant or if you'll determine media type from URL
    // public boolean getIsVideo() { return isVideo; }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public String getLocationAddress() {
        return locationAddress;
    }

    public String getSpeciesQuantity() {
        return speciesQuantity;
    }

    public String getStatus() {
        return status;
    }

    // Setters (if needed for Firebase deserialization or updates)
    public void setMediaUrls(List<String> mediaUrls) {
        this.mediaUrls = mediaUrls;
    }

    // public void setIsVideo(boolean isVideo) { this.isVideo = isVideo; }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public void setLocationAddress(String locationAddress) {
        this.locationAddress = locationAddress;
    }

    public void setSpeciesQuantity(String speciesQuantity) {
        this.speciesQuantity = speciesQuantity;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}