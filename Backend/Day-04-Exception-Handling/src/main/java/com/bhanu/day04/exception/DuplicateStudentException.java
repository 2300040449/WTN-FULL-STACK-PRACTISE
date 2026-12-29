package com.bhanu.day04.exception;

public class DuplicateStudentException extends RuntimeException {
    public DuplicateStudentException(String email) { super("Duplicate student email: " + email); }
}
