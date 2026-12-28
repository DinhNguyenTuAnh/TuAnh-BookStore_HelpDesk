package com.bookstore.helpdesk.model;

public record Ticket(
    int ticket_id,
    int customer_id,
    Integer staff_id,
    int category_id,
    String title,
    String description,
    String priority,
    String status,
    String created_at,
    String updated_at,
    String resolved_at
) {}