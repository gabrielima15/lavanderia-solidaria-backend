package br.gov.lavanderiasolidaria.model.enums;

public enum TipoUsuario {
    VOLUNTARIO,
    RESPONSAVEL;

    public String getAuthority() {
        return "ROLE_" + name();
    }
}
