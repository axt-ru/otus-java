package ru.otus.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("message")
public record Message(@Id Long id, String roomId, String msgText) {}
