
package com.ck.ecommerce.dto;

public class SellerImageCallbackRequest {

    private String mobile;
    private String seller_name;
    private String personal_photo_url;
    private String aadhar_front_image_url;
    private String aadhar_back_image_url;

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public String getSeller_name() { return seller_name; }
    public void setSeller_name(String seller_name) {
        this.seller_name = seller_name;
    }

    public String getPersonal_photo_url() { return personal_photo_url; }
    public void setPersonal_photo_url(String url) {
        this.personal_photo_url = url;
    }

    public String getAadhar_front_image_url() {
        return aadhar_front_image_url;
    }
    public void setAadhar_front_image_url(String url) {
        this.aadhar_front_image_url = url;
    }

    public String getAadhar_back_image_url() {
        return aadhar_back_image_url;
    }
    public void setAadhar_back_image_url(String url) {
        this.aadhar_back_image_url = url;
    }
}
