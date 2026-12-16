
package com.ck.ecommerce.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "seller_details")
public class SellerDetails {

    @Id
    @Column(length = 15)
    private String mobile;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    private String email;

    @Column(name = "address_line1")
    private String addressLine1;

    @Column(name = "address_line2")
    private String addressLine2;

    private String city;
    private String state;
    private String country;
    private String pincode;

    @Column(name = "personal_photo_url", columnDefinition = "TEXT")
    private String personalPhotoUrl;

    @Column(name = "aadhar_front_image_url", columnDefinition = "TEXT")
    private String aadharFrontImageUrl;

    @Column(name = "aadhar_back_image_url", columnDefinition = "TEXT")
    private String aadharBackImageUrl;

    @Column(name = "profile_status")
    private String profileStatus = "PENDING";

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    public void updateTimestamp() {
        this.updatedAt = LocalDateTime.now();
    }

    // Getters and setters

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddressLine1() { return addressLine1; }
    public void setAddressLine1(String addressLine1) { this.addressLine1 = addressLine1; }

    public String getAddressLine2() { return addressLine2; }
    public void setAddressLine2(String addressLine2) { this.addressLine2 = addressLine2; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }

    public String getPersonalPhotoUrl() { return personalPhotoUrl; }
    public void setPersonalPhotoUrl(String url) { this.personalPhotoUrl = url; }

    public String getAadharFrontImageUrl() { return aadharFrontImageUrl; }
    public void setAadharFrontImageUrl(String url) { this.aadharFrontImageUrl = url; }

    public String getAadharBackImageUrl() { return aadharBackImageUrl; }
    public void setAadharBackImageUrl(String url) { this.aadharBackImageUrl = url; }

    public String getProfileStatus() { return profileStatus; }
    public void setProfileStatus(String status) { this.profileStatus = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
