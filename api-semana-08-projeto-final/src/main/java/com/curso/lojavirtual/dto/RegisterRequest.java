package com.curso.lojavirtual.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(

        @NotBlank(message = "O nome é obrigatório.")
        @Size(min = 3, max = 100, message = "O nome deve ter entre 3 e 100 caracteres.")
        String nome,

        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(regexp = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$",
               message = "O formato do e-mail está incorreto.")
        @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres.")
        String email,

        @NotBlank(message = "A senha é obrigatória.")
        @Size(min = 8, max = 72, message = "A senha deve ter entre 8 e 72 caracteres.")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$",
                 message = "A senha deve conter pelo menos uma letra e um número.")
        String senha,

        @NotNull(message = "A idade é obrigatória.")
        @Positive(message = "A idade deve ser maior que 0.")
        @Max(value = 130, message = "A idade deve ser no máximo 130.")
        Integer idade
) {
}
