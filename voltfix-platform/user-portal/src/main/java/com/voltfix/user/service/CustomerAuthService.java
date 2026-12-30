package com.voltfix.user.service;

import com.voltfix.user.entity.CustomerAccount;
import com.voltfix.user.repository.CustomerAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class CustomerAuthService {
    private final CustomerAccountRepository accounts;
    private final PasswordEncoder passwordEncoder;

    public CustomerAuthService(CustomerAccountRepository accounts, PasswordEncoder passwordEncoder) {
        this.accounts = accounts;
        this.passwordEncoder = passwordEncoder;
    }

    public String normalize(String input) {
        if (input == null || input.isBlank()) throw new IllegalArgumentException("Enter your email address or mobile number.");
        String value = input.trim();
        if (value.contains("@")) {
            String email = value.toLowerCase(Locale.ROOT);
            if (!email.matches("^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}$"))
                throw new IllegalArgumentException("Enter a valid email address.");
            return email;
        }
        String digits = value.replaceAll("\\D", "");
        if (digits.length() == 12 && digits.startsWith("91")) digits = digits.substring(2);
        if (!digits.matches("[6-9][0-9]{9}")) throw new IllegalArgumentException("Enter a valid 10 digit Indian mobile number.");
        return "+91" + digits;
    }

    @Transactional
    public CustomerAccount register(String rawContact, String fullName, String password) {
        String contact = normalize(rawContact);
        if (fullName == null || fullName.isBlank() || fullName.trim().length() > 100)
            throw new IllegalArgumentException("Enter your name (up to 100 characters).");
        validatePassword(password);
        if (accounts.existsByContactIgnoreCase(contact)) throw new IllegalArgumentException("An account already exists. Please log in.");
        return accounts.save(new CustomerAccount(fullName.trim(), contact, contactType(contact), passwordEncoder.encode(password)));
    }

    public CustomerAccount login(String rawContact, String password) {
        String contact = normalize(rawContact);
        CustomerAccount account = accounts.findByContactIgnoreCase(contact)
                .orElseThrow(() -> new IllegalArgumentException("Email/mobile or password is incorrect."));
        if (password == null || !passwordEncoder.matches(password, account.getPasswordHash()))
            throw new IllegalArgumentException("Email/mobile or password is incorrect.");
        return account;
    }

    public String contactType(String contact) { return contact.startsWith("+") ? "PHONE" : "EMAIL"; }

    private void validatePassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 72)
            throw new IllegalArgumentException("Choose a password between 8 and 72 characters.");
    }
}
