# Password Generator

A secure, cross-platform password generator built with Java Swing. This application allows users to generate strong passwords with customizable options for length and character types.

## Features

- Customizable password length (8-128 characters)
- Options to include:
  - Lowercase letters (a-z)
  - Uppercase letters (A-Z)
  - Numbers (0-9)
  - Special characters (!@#$%^&*()_+-=[]{}|;':,./<>?)
- Copy to clipboard functionality
- Modern and user-friendly interface
- Secure random number generation using Java's SecureRandom

## Requirements

- Java Runtime Environment (JRE) 21 or later

## How to Run

1. Compile the Java file:
   ```bash
   javac PasswordGenerator.java
   ```

2. Run the compiled program:
   ```bash
   java PasswordGenerator
   ```

## Security Features

- Uses `SecureRandom` for cryptographically strong random number generation
- Ensures at least one character from each selected character set
- Randomizes character placement to prevent predictable patterns