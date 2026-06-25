package com.example.ahmetyasinertug_171422015_proje;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * PharmacyResponse - CollectAPI nöbetçi eczane API yanıt modeli.
 * API'den dönen JSON yapısını temsil eder.
 */
public class PharmacyResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("result")
    private List<PharmacyItem> result;

    public boolean isSuccess() {
        return success;
    }

    public List<PharmacyItem> getResult() {
        return result;
    }

    /**
     * Tek bir nöbetçi eczane kaydını temsil eder.
     */
    public static class PharmacyItem {

        @SerializedName("name")
        private String name;

        @SerializedName("dist")
        private String district;

        @SerializedName("address")
        private String address;

        @SerializedName("phone")
        private String phone;

        @SerializedName("loc")
        private String location;

        public PharmacyItem() {}

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDistrict() {
            return district;
        }

        public void setDistrict(String district) {
            this.district = district;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public String getLocation() {
            return location;
        }

        public void setLocation(String location) {
            this.location = location;
        }
    }
}
