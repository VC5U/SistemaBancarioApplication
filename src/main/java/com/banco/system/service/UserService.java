package com.banco.system.service;

import com.banco.system.dto.SecurityQuestionDTO;
import com.banco.system.dto.UserRegistrationDTO;
import com.banco.system.entity.SecurityQuestion;
import com.banco.system.entity.Usuario;
import com.banco.system.repository.SecurityQuestionRepository;
import com.banco.system.repository.UserRepository;

import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private SecurityQuestionRepository securityQuestionRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    private final List<String> AVAILABLE_ICONS = Arrays.asList(
        "🐶", "🐱", "🐭", "🐹", "🐰", "🦊", "🐻", "🐼", "🐨", "🐯",
        "🦁", "🐮", "🐷", "🐸", "🐵", "🐔", "🐧", "🐦", "🐤", "🦄"
    );
    
    public List<String> getAvailableIcons() {
        return Arrays.asList(
            "👤", "👨", "👩", "🧑", "👦", "👧", "🧒", "👶", "👨‍💼", "👩‍💼",
            "👨‍🔬", "👩‍🔬", "👨‍⚕️", "👩‍⚕️", "👨‍🌾", "👩‍🌾", "👨‍🍳", "👩‍🍳",
            "👨‍🎓", "👩‍🎓", "👨‍🎤", "👩‍🎤", "👨‍🏫", "👩‍🏫", "👨‍🚀", "👩‍🚀",
            "🦸", "🦸‍♂️", "🦸‍♀️", "🧙", "🧙‍♂️", "🧙‍♀️", "🧚", "🧚‍♂️", "🧚‍♀️",
            "🐶", "🐱", "🐭", "🐹", "🐰", "🦊", "🐻", "🐼", "🐨", "🐯",
            "🦁", "🐮", "🐷", "🐸", "🐵", "🐔", "🐧", "🐦", "🐤", "🦄",
            "🌟", "⭐", "🔥", "💧", "🌊", "🍎", "🍕", "⚽", "🎮", "🎸",
            "🚗", "✈️", "🏠", "🏖️", "🎨", "📚", "💻", "📱", "💰", "💎"
        );
    }
    
    @Transactional
    
    public void registerUser(UserRegistrationDTO userRegistration) {
        // Validar que las contraseñas coincidan
        if (!userRegistration.getPassword().equals(userRegistration.getConfirmPassword())) {
            throw new RuntimeException("Las contraseñas no coinciden");
        }
        
        // Verificar si el usuario ya existe
        if (userRepository.findByUsername(userRegistration.getUsername()).isPresent()) {
            throw new RuntimeException("El nombre de usuario ya está en uso");
        }
        
        // Verificar si el email ya existe
        if (userRepository.findByEmail(userRegistration.getEmail()).isPresent()) {
            throw new RuntimeException("El email ya está registrado");
        }
        
        try {
            // Crear usuario
            Usuario usuario = new Usuario();
            usuario.setUsername(userRegistration.getUsername());
            usuario.setEmail(userRegistration.getEmail());
            usuario.setPassword(passwordEncoder.encode(userRegistration.getPassword()));
            usuario.setSelectedIcon(userRegistration.getSelectedIcon());
            usuario.setEnabled(true);
            usuario.setRole("USER");
            usuario.setCreatedAt(java.time.LocalDateTime.now());
            
            usuario = userRepository.save(usuario);
            
            // Guardar preguntas de seguridad
            if (userRegistration.getSecurityQuestions() != null) {
                int order = 1;
                for (SecurityQuestionDTO questionDTO : userRegistration.getSecurityQuestions()) {
                    if (questionDTO.getQuestion() != null && !questionDTO.getQuestion().trim().isEmpty() &&
                        questionDTO.getAnswer() != null && !questionDTO.getAnswer().trim().isEmpty()) {
                        
                        SecurityQuestion securityQuestion = new SecurityQuestion();
                        securityQuestion.setQuestion(questionDTO.getQuestion());
                        securityQuestion.setAnswer(questionDTO.getAnswer().toLowerCase().trim());
                        securityQuestion.setQuestionOrder(order++);
                        securityQuestion.setUser(usuario);
                        securityQuestionRepository.save(securityQuestion);
                    }
                }
            }
            
            System.out.println("Usuario registrado exitosamente: " + usuario.getUsername());
            
        } catch (Exception e) {
            throw new RuntimeException("Error al registrar usuario: " + e.getMessage());
        }
    }
    public Usuario authenticate(String username, String password) {
        Usuario user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Contraseña incorrecta");
        }
        
        if (!user.isEnabled()) {
            throw new RuntimeException("Usuario deshabilitado");
        }
        
        return user;
    }
    
    public boolean verifySecurityAnswer(Usuario user, String question, String answer) {
        return securityQuestionRepository.findByUser(user).stream()
            .filter(q -> q.getQuestion().equals(question))
            .findFirst()
            .map(q -> passwordEncoder.matches(answer.toLowerCase().trim(), q.getAnswer()))
            .orElse(false);
    }
    
    public List<SecurityQuestion> getUserSecurityQuestions(Usuario user) {
        return securityQuestionRepository.findByUser(user);
    }
}