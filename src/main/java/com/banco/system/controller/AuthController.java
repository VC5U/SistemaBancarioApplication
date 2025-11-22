package com.banco.system.controller;

import com.banco.system.dto.LoginRequestDTO;
import com.banco.system.dto.SecurityQuestionDTO;
import com.banco.system.dto.UserRegistrationDTO;
import com.banco.system.entity.SecurityQuestion;
import com.banco.system.entity.Usuario;
import com.banco.system.service.UserService;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Controller
@RequestMapping("/auth")
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    // CAMBIA ESTA LÍNEA:
    @GetMapping("/login")
    public String showLoginForm(Model model) {
        model.addAttribute("titulo", "Iniciar Sesión - Banco Seguro");
        return "banco/login";
    }
    
    @PostMapping("/login")
    public String login(@ModelAttribute LoginRequestDTO loginRequest, 
                       HttpSession session, 
                       Model model) {
        try {
            System.out.println("Intentando autenticar usuario: " + loginRequest.getUsername());
            
            Usuario user = userService.authenticate(loginRequest.getUsername(), loginRequest.getPassword());
            session.setAttribute("user", user);
            
            System.out.println("Usuario autenticado: " + user.getUsername());
            
            List<SecurityQuestion> questions = userService.getUserSecurityQuestions(user);
            
            // TEMPORAL: Saltar verificación si no hay preguntas
            if (questions == null || questions.isEmpty()) {
                System.out.println("No hay preguntas de seguridad, redirigiendo directamente al dashboard");
                return "redirect:/banco/dashboard";
            }
            
            if (!questions.isEmpty()) {
                Random random = new Random();
                SecurityQuestion randomQuestion = questions.get(random.nextInt(questions.size()));
                session.setAttribute("securityQuestion", randomQuestion);
                System.out.println("Redirigiendo a verificación de seguridad");
                return "redirect:/auth/security-verification";
            }
            
            System.out.println("Redirigiendo al dashboard");
            return "redirect:/banco/dashboard";
            
        } catch (RuntimeException e) {
            System.out.println("Error de autenticación: " + e.getMessage());
            model.addAttribute("error", "Credenciales incorrectas");
            model.addAttribute("loginRequest", new LoginRequestDTO());
            return "banco/login";
        }
    }
    
    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        UserRegistrationDTO userRegistration = new UserRegistrationDTO();
        
        // Inicializar lista de preguntas de seguridad
        List<SecurityQuestionDTO> securityQuestions = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            securityQuestions.add(new SecurityQuestionDTO());
        }
        userRegistration.setSecurityQuestions(securityQuestions);
        
        model.addAttribute("userRegistration", userRegistration);
        model.addAttribute("availableIcons", userService.getAvailableIcons());
        return "banco/register";
    }
    @PostMapping("/register")
    public String register(@ModelAttribute UserRegistrationDTO userRegistration, 
                          Model model, 
                          RedirectAttributes redirectAttributes) {
        try {
            userService.registerUser(userRegistration);
            redirectAttributes.addFlashAttribute("success", "Usuario registrado exitosamente");
            return "redirect:/auth/login";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("availableIcons", userService.getAvailableIcons());
            return "banco/register";
        }
    }
    
    @GetMapping("/security-verification")
    public String showSecurityVerification(HttpSession session, Model model) {
        Usuario user = (Usuario) session.getAttribute("user");
        SecurityQuestion question = (SecurityQuestion) session.getAttribute("securityQuestion");
        
        if (user == null || question == null) {
            return "redirect:/auth/login";
        }
        
        model.addAttribute("securityQuestion", question.getQuestion());
        return "banco/security-verification";
    }
    
    @PostMapping("/security-verification")
    public String verifySecurityAnswer(@RequestParam String answer, 
                                      HttpSession session, 
                                      Model model) {
        Usuario user = (Usuario) session.getAttribute("user");
        SecurityQuestion question = (SecurityQuestion) session.getAttribute("securityQuestion");
        
        if (user == null || question == null) {
            return "redirect:/auth/login";
        }
        
        boolean isCorrect = userService.verifySecurityAnswer(user, question.getQuestion(), answer);
        
        if (isCorrect) {
            session.removeAttribute("securityQuestion");
            return "redirect:/banco/dashboard";
        } else {
            model.addAttribute("error", "Respuesta incorrecta. Intente nuevamente.");
            model.addAttribute("securityQuestion", question.getQuestion());
            return "banco/security-verification";
        }
    }
    
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/auth/login";
    }
}