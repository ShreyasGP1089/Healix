package com.example.Authentify.Service;

import com.example.Authentify.Model.ProfileRequest;
import com.example.Authentify.Model.ProfileResponse;
import com.example.Authentify.Model.User;
import org.springframework.stereotype.Service;

@Service
public interface ProfileService {

    ProfileResponse CreateProfile(ProfileRequest request);
    public User getprofile(String email);

    public void resetOTP(String email);

    void resetPassword(String email,String otp,String newPassword);

    void verifyOTP(String email);

    void verify(String email, String otp);

    String getName(String email);
    
    com.example.Authentify.Model.Role getRole(String email);

    ProfileResponse CreatePatientProfile(ProfileRequest request);
}
