package com.bookstore.helpdesk.model;

public record Category(
    int category_id,
    String category_name,
    String description
) {}