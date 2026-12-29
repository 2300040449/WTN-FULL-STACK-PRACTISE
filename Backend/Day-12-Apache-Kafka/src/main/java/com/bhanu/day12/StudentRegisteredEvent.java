package com.bhanu.day12;

public record StudentRegisteredEvent(String eventId, Long studentId, String studentName, String department, String email) {}
