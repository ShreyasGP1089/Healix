package com.example.Authentify.Controller;

import com.example.Authentify.Model.AuthRequest;
import com.example.Authentify.Model.AuthResponse;
import com.example.Authentify.Model.ResetPasswordRequest;
import com.example.Authentify.Model.VerifyAccount;
import com.example.Authentify.Service.AppUserDetailService;
import com.example.Authentify.Service.ProfileServiceImpl;
import com.example.Authentify.Util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.CurrentSecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/healix/v1.0")
@AllArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final AppUserDetailService appUserDetailService;
    private final JwtUtil jwtUtil;
    private final ProfileServiceImpl service;

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request, HttpServletResponse response) {
        // This endpoint invalidates the user's session on the server side.
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            new SecurityContextLogoutHandler().logout(request, response, auth);
        }

        Map<String, Object> body = new HashMap<>();
        body.put("message", "Logout successful");

        // It returns a 200 OK response to confirm the logout was processed.
        return ResponseEntity.ok(body);
    }


    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request){
        try{
            System.out.println("=== LOGIN DEBUG START ===");
            System.out.println("LOGIN ATTEMPT - Email: " + request.getEmail());
            System.out.println("LOGIN ATTEMPT - Password provided: " + (request.getPassword() != null && !request.getPassword().isEmpty()));
            System.out.println("LOGIN ATTEMPT - Password length: " + (request.getPassword() != null ? request.getPassword().length() : "null"));

            // Check if user exists first
            try {
                UserDetails testUserDetails = appUserDetailService.loadUserByUsername(request.getEmail());
                System.out.println("USER EXISTS - Username: " + testUserDetails.getUsername());
                System.out.println("USER EXISTS - Authorities: " + testUserDetails.getAuthorities());
                System.out.println("USER EXISTS - Password hash starts with: " + testUserDetails.getPassword().substring(0, 10) + "...");
                System.out.println("USER EXISTS - Enabled: " + testUserDetails.isEnabled());
                System.out.println("USER EXISTS - Account non-expired: " + testUserDetails.isAccountNonExpired());
                System.out.println("USER EXISTS - Account non-locked: " + testUserDetails.isAccountNonLocked());
                System.out.println("USER EXISTS - Credentials non-expired: " + testUserDetails.isCredentialsNonExpired());
            } catch (Exception e) {
                System.out.println("USER NOT FOUND: " + e.getMessage());
                Map<String,Object> error=new HashMap<>();
                error.put("error",true);
                error.put("message","User not found: " + e.getMessage());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            System.out.println("ATTEMPTING AUTHENTICATION...");
            authenticate(request.getEmail(),request.getPassword());
            System.out.println("AUTHENTICATION SUCCESSFUL!");

            final UserDetails userDetails= appUserDetailService.loadUserByUsername(request.getEmail());
            final String jwtToken = jwtUtil.generateToken(userDetails);
            final String name=service.getName(request.getEmail());
            final com.example.Authentify.Model.Role role=service.getRole(request.getEmail());

            System.out.println("JWT TOKEN GENERATED: " + jwtToken.substring(0, 20) + "...");
            System.out.println("USER ROLE: " + role);
            System.out.println("=== LOGIN DEBUG END ===");

            ResponseCookie cookie=ResponseCookie.from("jwt",jwtToken)
                    .httpOnly(true)
                    .path("/")
                    .maxAge(Duration.ofDays(1))
                    .sameSite("Strict")
                    .build();
            return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,cookie.toString()).body(new AuthResponse(request.getEmail(),jwtToken,name,role));
        }
        catch (BadCredentialsException ex){
            System.out.println("BAD CREDENTIALS EXCEPTION: " + ex.getMessage());
            ex.printStackTrace();
            Map<String,Object> error=new HashMap<>();
            error.put("error",true);
            error.put("message","Email or password is incorrect");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
        catch (DisabledException ex){
            System.out.println("DISABLED EXCEPTION: " + ex.getMessage());
            Map<String,Object> error=new HashMap<>();
            error.put("error",true);
            error.put("message","Account is disabled");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
        catch (Exception ex){
            System.out.println("GENERAL EXCEPTION: " + ex.getMessage());
            ex.printStackTrace();
            Map<String,Object> error=new HashMap<>();
            error.put("error",true);
            error.put("message","Authentication failed: " + ex.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
    }

    @PostMapping("/patient/login")
    public ResponseEntity<?> patientLogin(@RequestBody AuthRequest request){
        return loginWithRole(request, com.example.Authentify.Model.Role.PATIENT);
    }

    @PostMapping("/doctor/login")
    public ResponseEntity<?> doctorLogin(@RequestBody AuthRequest request){
        return loginWithRole(request, com.example.Authentify.Model.Role.DOCTOR);
    }

    @PostMapping("/admin/login")
    public ResponseEntity<?> adminLogin(@RequestBody AuthRequest request){
        return loginWithRole(request, com.example.Authentify.Model.Role.ADMIN);
    }

    private ResponseEntity<?> loginWithRole(AuthRequest request, com.example.Authentify.Model.Role expectedRole){
        try{
            authenticate(request.getEmail(),request.getPassword());
            final UserDetails userDetails= appUserDetailService.loadUserByUsername(request.getEmail());
            final String jwtToken = jwtUtil.generateToken(userDetails);
            final String name=service.getName(request.getEmail());
            final com.example.Authentify.Model.Role userRole=service.getRole(request.getEmail());
            
            // Check if user has the correct role
            if(!userRole.equals(expectedRole)){
                Map<String,Object> error=new HashMap<>();
                error.put("error",true);
                error.put("message","Invalid role. Expected: " + expectedRole + ", but user has: " + userRole);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
            }
            
            ResponseCookie cookie=ResponseCookie.from("jwt",jwtToken)
                    .httpOnly(true)
                    .path("/")
                    .maxAge(Duration.ofDays(1))
                    .sameSite("Strict")
                    .build();
            return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,cookie.toString()).body(new AuthResponse(request.getEmail(),jwtToken,name,userRole));
        }
        catch (BadCredentialsException ex){
           Map<String,Object> error=new HashMap<>();
           error.put("error",true);
           error.put("message","Email or password is incorrect");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
        catch (DisabledException ex){
            Map<String,Object> error=new HashMap<>();
            error.put("error",true);
            error.put("message","Account is disabled");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
        catch (Exception ex){
            Map<String,Object> error=new HashMap<>();
            error.put("error",true);
            error.put("message","Authentication failed");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
    }

    private void authenticate(String email, String password) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email,password));
    }

    @GetMapping("/is-authenticated")
    public ResponseEntity<Boolean> isAuthenticated(@CurrentSecurityContext(expression = "authentication?.name") String email){
           return ResponseEntity.ok(email!=null);
    }

    @PostMapping("/send-reset-otp")
    public ResponseEntity<?> resetOTP(@RequestParam String email){
        try{
            service.resetOTP(email);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "OTP sent successfully to " + email);
            return ResponseEntity.ok(response);
        }
        catch (Exception e){
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }


    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequest request){
        try{
            service.resetPassword(request.getEmail(),request.getOtp(), request.getNewPassword());
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Password reset successfully");
            return ResponseEntity.ok(response);
        }
        catch (Exception e){
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @PostMapping("/send-verify-OTP")
    public ResponseEntity<?> verifyOTP(@RequestParam String email){
        try{
            service.verifyOTP(email);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "OTP sent successfully to " + email);
            return ResponseEntity.ok(response);
        }
        catch (Exception e){
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping("/verify-OTP")
    public ResponseEntity<?> verify(@RequestBody VerifyAccount verifyAccount){
        try{
            service.verify(verifyAccount.getEmail(),verifyAccount.getOtp());
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Account Verified");
            return ResponseEntity.ok(response);
        }
        catch (Exception e){
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

}
