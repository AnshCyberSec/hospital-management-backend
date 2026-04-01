package com.hospital.hospital.service.impl;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class OtpStorageService {

    private final Map<String, OtpData> otpStorage = new ConcurrentHashMap<>();

    public void storeOtp(String email, String otp) {
        otpStorage.put(email, new OtpData(otp, System.currentTimeMillis()));
    }

    public boolean validateOtp(String email, String otp) {
        OtpData otpData = otpStorage.get(email);
        if (otpData == null) {
            return false;
        }
        return otpData.getOtp().equals(otp);
    }

    public void removeOtp(String email) {
        otpStorage.remove(email);
    }

    public boolean isOtpExpired(String email) {
        OtpData otpData = otpStorage.get(email);
        if (otpData == null) {
            return true;
        }
        long currentTime = System.currentTimeMillis();
        long expiryTime = otpData.getTimestamp() + (5 * 60 * 1000); // 5 minutes
        return currentTime > expiryTime;
    }

    private static class OtpData {
        private final String otp;
        private final long timestamp;

        public OtpData(String otp, long timestamp) {
            this.otp = otp;
            this.timestamp = timestamp;
        }

        public String getOtp() { return otp; }
        public long getTimestamp() { return timestamp; }
    }
}