package com.curso.lojavirtual.dto;

import java.util.List;

public record PageResponse<T>(List<T> data, PageMeta meta) {
}
