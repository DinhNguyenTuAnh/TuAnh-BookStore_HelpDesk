package com.bookstore.helpdesk.model;

public record Message(
    int message_id,
    int ticket_id,
    int sender_id,
    String message_content,
    String sent_at
) {}