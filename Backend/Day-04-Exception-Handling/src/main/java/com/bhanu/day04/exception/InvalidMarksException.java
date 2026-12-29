package com.bhanu.day04.exception;

public class InvalidMarksException extends RuntimeException {
    public InvalidMarksException(Double marks) { super("Marks must be between 0 and 100, got: " + marks); }
}
