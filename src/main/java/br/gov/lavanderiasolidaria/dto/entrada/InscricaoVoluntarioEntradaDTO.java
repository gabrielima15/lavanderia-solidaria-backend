package br.gov.lavanderiasolidaria.dto.entrada;

import br.gov.lavanderiasolidaria.model.enums.AreaInteresse;
import br.gov.lavanderiasolidaria.model.enums.Disponibilidade;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record InscricaoVoluntarioEntradaDTO(
    @NotBlank(message = "Informe um nome com até 120 caracteres.")
    @Size(max = 120, message = "Informe um nome com até 120 caracteres.")
    String nome,

    @NotBlank(message = "Informe um endereço de e-mail válido.")
    @Email(message = "Informe um endereço de e-mail válido.")
    @Size(max = 254, message = "Informe um endereço de e-mail válido.")
    String email,

    @NotBlank(message = "Informe um telefone válido com DDD.")
    @Pattern(
        regexp = "^(?:\\+55\\s?)?(?:\\(?[1-9][0-9]\\)?\\s?)?9?[0-9]{4}-?[0-9]{4}$",
        message = "Informe um telefone válido com DDD."
    )
    String telefone,

    @NotNull(message = "Selecione uma forma de contribuição válida.")
    AreaInteresse areaInteresse,

    @NotNull(message = "Selecione uma disponibilidade válida.")
    Disponibilidade disponibilidade
) {}
