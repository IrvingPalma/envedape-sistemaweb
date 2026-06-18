package org.inicio.sistemaweb.services;

public interface PasswordService {

    String encodePassword(String rawPassword);
    String generateRandomPassword();
    String generateRandomPassword2();

}
