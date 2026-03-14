package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.example.demo.model.ContactMessage;
import com.example.demo.model.ContactRequest;
import com.example.demo.repository.ContactMessageRepository;

@Service
public class ContactService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private ContactMessageRepository repository;

    public void processContact(ContactRequest request) {
        // Save to DB
        ContactMessage msg = new ContactMessage();
        msg.setName(request.getName());
        msg.setEmail(request.getEmail());
        msg.setMessage(request.getMessage());
        repository.save(msg);

        // Send email to admin
        SimpleMailMessage adminMsg = new SimpleMailMessage();
        adminMsg.setTo("shaikhrukhsarsirtaj@gmail.com");
        adminMsg.setSubject("New Contact Form Submission");
        adminMsg.setText("Name: " + request.getName() + "\nEmail: " + request.getEmail() + "\nMessage:\n" + request.getMessage());
        mailSender.send(adminMsg);

        // Send confirmation to user
        SimpleMailMessage userMsg = new SimpleMailMessage();
        userMsg.setTo(request.getEmail());
        userMsg.setSubject("Thank you for contacting us");
        userMsg.setText("Hi " + request.getName() + ",\n\nThanks for reaching out! We’ve received your message and will respond soon.\n\nBest regards,\nYour Company Team");
        mailSender.send(userMsg);
    }
}
