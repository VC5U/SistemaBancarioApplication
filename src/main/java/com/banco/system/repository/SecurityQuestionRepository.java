package com.banco.system.repository;

import com.banco.system.entity.SecurityQuestion;
import com.banco.system.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SecurityQuestionRepository extends JpaRepository<SecurityQuestion, Long> {
    List<SecurityQuestion> findByUser(Usuario user);
    List<SecurityQuestion> findByUserId(Long userId);
}