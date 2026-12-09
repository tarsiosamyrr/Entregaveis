package com.curso.lojavirtual.dto;

import jakarta.validation.constraints.*;

public record UsuarioRequest(

        @NotBlank(message = "O nome é obrigatório.")
        @Size(min = 3, max = 100, message = "O nome deve ter entre 3 e 100 caracteres.")
        String nome,

        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(regexp = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$",
               message = "O formato do e-mail está incorreto.")
        @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres.")
        String email,

        @NotNull(message = "A idade é obrigatória.")
        @Positive(message = "A idade deve ser maior que 0.")
        @Max(value = 130, message = "A idade deve ser no máximo 130.")
        Integer idade
) {
}
