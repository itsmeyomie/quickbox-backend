package com.quickbox.repository;

import com.quickbox.model.Contact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {
    List<Contact> findByIsReadFalseOrderByCreatedAtDesc();
    List<Contact> findByEmailOrderByCreatedAtDesc(String email);
}



