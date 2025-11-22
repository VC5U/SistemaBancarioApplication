package com.banco.system.dto;

import java.util.List;

public class UserRegistrationDTO {
    private String username;
    private String email;
    private String password;
    private String confirmPassword;
    private String selectedIcon;
    private List<SecurityQuestionDTO> securityQuestions;
    
    // Constructores
    public UserRegistrationDTO() {}
    
    public UserRegistrationDTO(String username, String email, String password, String confirmPassword, 
                             String selectedIcon, List<SecurityQuestionDTO> securityQuestions) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.confirmPassword = confirmPassword;
        this.selectedIcon = selectedIcon;
        this.securityQuestions = securityQuestions;
    }
    
    // Getters y Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
    
    public String getSelectedIcon() { return selectedIcon; }
    public void setSelectedIcon(String selectedIcon) { this.selectedIcon = selectedIcon; }
    
    public List<SecurityQuestionDTO> getSecurityQuestions() { return securityQuestions; }
    public void setSecurityQuestions(List<SecurityQuestionDTO> securityQuestions) { 
        this.securityQuestions = securityQuestions; 
    }
}