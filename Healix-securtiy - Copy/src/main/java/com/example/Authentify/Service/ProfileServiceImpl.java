package com.example.Authentify.Service;

import com.example.Authentify.Model.ProfileRequest;
import com.example.Authentify.Model.ProfileResponse;
import com.example.Authentify.Model.Role;
import com.example.Authentify.Model.User;
import com.example.Authentify.Repo.Repo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;


@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService{

    private final EmailService emailService;
    private final Repo userRepository;

 @Override
 public ProfileResponse CreateProfile(ProfileRequest request){
  User newProfile = convertToUserEntity(request);
  if(!userRepository.existsByEmail(request.getEmail())){
      newProfile=userRepository.save(newProfile);
      return convertToProfileResponse(newProfile);
  }
  throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
 }

 static User convertToUserEntity(ProfileRequest request){
        return  User.builder()
          .email(request.getEmail())
          .userId(UUID.randomUUID().toString())
          .name(request.getName())
                .password(new BCryptPasswordEncoder(12).encode(request.getPassword()))
                  .isAccountVerified(false)
                  .resetOtpExpiredAt(0L)
                  .verifyOtp(null)
                  .verifyOtpExpired(0L)
                  .resetOtp(null)
                  .role(Role.PATIENT)
                  .build();
 }

 static ProfileResponse convertToProfileResponse(User user){
     return ProfileResponse.builder()
             .userId(user.getUserId())
             .name(user.getName())
             .isAccountVerified(user.getIsAccountVerified())
             .email(user.getEmail())
             .role(user.getRole())
             .build();
 }


    public User getprofile(String email) {
        User user=userRepository.findByEmail(email).orElseThrow(()-> new UsernameNotFoundException("User not found"));
        return user;
    }

    @Override
    public void resetOTP(String email) {
         User user=userRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("User not found "+email));

            //Generate otp
            String otp=String.valueOf(ThreadLocalRandom.current().nextInt(100000,1000000));

            //calculate expiry time
            long expiryTime=System.currentTimeMillis()+(10 * 60 * 1000);

            //Update profile
            user.setResetOtp(otp);
            user.setResetOtpExpiredAt(expiryTime);

            userRepository.save(user);

            try{
                   emailService.sendResetOtpEmail(user.getEmail(),otp);
            }
            catch (Exception e){
                throw new RuntimeException("Unable to send email");
            }
    }

    @Override
    public void resetPassword(String email, String otp, String newPassword) {
        User user=userRepository.findByEmail(email).orElseThrow(()-> new UsernameNotFoundException("User not found"));

        if(user.getResetOtp()==null || !user.getResetOtp().equals(otp)){
            throw new RuntimeException("Invalid OTP");
        }

        if(user.getResetOtpExpiredAt()<System.currentTimeMillis()){
            throw new RuntimeException("OTP expired");
        }

        user.setPassword(new BCryptPasswordEncoder(12).encode(newPassword));
        user.setResetOtp(null);
        user.setResetOtpExpiredAt(0L);
        userRepository.save(user);
    }

    @Override
    public void verifyOTP(String email) {
        User user=userRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("User not found "+email));

        //Generate otp
        String otp=String.valueOf(ThreadLocalRandom.current().nextInt(100000,1000000));

        //calculate expiry time
        long expiryTime=System.currentTimeMillis()+(10 * 60 * 1000);

        //Update profile
        user.setVerifyOtp(otp);
        user.setVerifyOtpExpired(expiryTime);

        userRepository.save(user);

        try{
            emailService.sendverifyOTP(user.getEmail(),otp);
        }
        catch (Exception e){
            throw new RuntimeException("Unable to send email");
        }

    }

    @Override
    public void verify(String email, String otp) {
        User user=userRepository.findByEmail(email).orElseThrow(()-> new UsernameNotFoundException("User not found"));

        if(user.getVerifyOtp()==null || !user.getVerifyOtp().equals(otp)){
            throw new RuntimeException("Invalid OTP");
        }

        if(user.getVerifyOtpExpired()<System.currentTimeMillis()){
            throw new RuntimeException("OTP expired");
        }

        user.setIsAccountVerified(true);
        user.setVerifyOtp(null);
        user.setVerifyOtpExpired(0L);
        userRepository.save(user);
    }

    public String getName(String email) {
     return userRepository.findNameByEmail(email);
    }
    
    public com.example.Authentify.Model.Role getRole(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return user.getRole();
    }

    @Override
    public ProfileResponse CreatePatientProfile(ProfileRequest request) {
        User newProfile = convertToUserEntity(request);
        if(!userRepository.existsByEmail(request.getEmail())){
            newProfile=userRepository.save(newProfile);
            return convertToProfileResponse(newProfile);
        }
        throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
    }

}
