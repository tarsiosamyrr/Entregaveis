package com.curso.lojavirtual.dto;

public record PageMeta(long totalItems, int itemsPerPage, int currentPage, int totalPages,
                       String first, String prev, String next, String last) {
}
