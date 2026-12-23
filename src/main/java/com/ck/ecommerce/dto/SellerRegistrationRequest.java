
package com.ck.ecommerce.dto;

import org.springframework.web.multipart.MultipartFile;

public class SellerRegistrationRequest {

    private String mobile;
    private String full_name;
    private String email;
    private String shop_name;

	private String address_line1;
    private String address_line2;

    private String city;
    private String state;
    private String country;
    private String pincode;

    private MultipartFile personal_photo;
    private MultipartFile aadhar_front_image;
    private MultipartFile aadhar_back_image;

    // Generate getters and setters
    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public String getFull_name() { return full_name; }
    public void setFull_name(String full_name) { this.full_name = full_name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    

    public String getShop_name() {
		return shop_name;
	}
	public void setShop_name(String shop_name) {
		this.shop_name = shop_name;
	}

    public String getAddress_line1() { return address_line1; }
    public void setAddress_line1(String address_line1) { this.address_line1 = address_line1; }

    public String getAddress_line2() { return address_line2; }
    public void setAddress_line2(String address_line2) { this.address_line2 = address_line2; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }

    public MultipartFile getPersonal_photo() { return personal_photo; }
    public void setPersonal_photo(MultipartFile personal_photo) {
        this.personal_photo = personal_photo;
    }

    public MultipartFile getAadhar_front_image() { return aadhar_front_image; }
    public void setAadhar_front_image(MultipartFile aadhar_front_image) {
        this.aadhar_front_image = aadhar_front_image;
    }

    public MultipartFile getAadhar_back_image() { return aadhar_back_image; }
    public void setAadhar_back_image(MultipartFile aadhar_back_image) {
        this.aadhar_back_image = aadhar_back_image;
    }
}
