package com.curso.lojavirtual.controller;

import com.curso.lojavirtual.dto.PageMeta;
import com.curso.lojavirtual.dto.PageResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

public final class PaginacaoLinks {

    private PaginacaoLinks() {
    }

    public static <T> PageResponse<T> montar(Page<T> pagina, int paginaAtual, int limite, HttpServletRequest request) {
        int totalPages = pagina.getTotalPages();
        int ultima = Math.max(totalPages, 1);

        String first = link(request, 1, limite);
        String last = link(request, ultima, limite);
        String prev = paginaAtual > 1 ? link(request, Math.min(paginaAtual - 1, ultima), limite) : null;
        String next = paginaAtual < totalPages ? link(request, paginaAtual + 1, limite) : null;

        PageMeta meta = new PageMeta(pagina.getTotalElements(), limite, paginaAtual, totalPages,
                first, prev, next, last);
        return new PageResponse<>(pagina.getContent(), meta);
    }

    private static String link(HttpServletRequest request, int page, int limit) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromPath(request.getRequestURI());
        for (Map.Entry<String, String[]> param : request.getParameterMap().entrySet()) {
            String nome = param.getKey();
            if (!nome.equals("page") && !nome.equals("limit")) {
                for (String valor : param.getValue()) {
                    builder.queryParam(nome, valor);
                }
            }
        }
        builder.queryParam("page", page);
        builder.queryParam("limit", limit);
        return builder.encode().build().toUriString();
    }
}
