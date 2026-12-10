package com.addon.eventplatform.serivce;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;

@Service
public class platformservice {

    @Autowired(required = false)
    private JavaMailSender mailSender;

    public String hashPassword(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            return raw;
        }
    }

    public String saveFile(MultipartFile file) {
        if (file == null || file.isEmpty()) return null;
        try {
            Path uploadDir = Paths.get("uploads");
            if (!Files.exists(uploadDir)) Files.createDirectories(uploadDir);
            String filename = UUID.randomUUID() + "_" + file.getOriginalFilename().replaceAll("[^a-zA-Z0-9._-]", "_");
            Files.copy(file.getInputStream(), uploadDir.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + filename;
        } catch (Exception e) {
            return null;
        }
    }

    public String generateSlug(String title) {
        String base = title.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        return base + "-" + (1000 + new Random().nextInt(9000));
    }

    public void sendConfirmationEmail(String to, String participantName, String eventName, String regCode, String ticketName) {
        try {
            if (mailSender == null || to == null || to.isBlank()) return;
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(to);
            msg.setSubject("Registration Confirmed: " + eventName);
            msg.setText("Hi " + participantName + ",\n\nYour registration for " + eventName + " is confirmed!\n"
                    + "Registration ID: " + regCode + "\nTicket Category: " + ticketName + "\n\nThank you!");
            mailSender.send(msg);
        } catch (Exception e) {
            System.out.println("Email skipped: " + e.getMessage());
        }
    }
}

