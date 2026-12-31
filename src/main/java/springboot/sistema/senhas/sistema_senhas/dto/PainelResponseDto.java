package springboot.sistema.senhas.sistema_senhas.dto;

import java.util.List;

import springboot.sistema.senhas.sistema_senhas.model.Senha;

public record PainelResponseDto(Senha ultimaSenha,
    List<Senha>proximasNaFila,
    long totalAguardando,
    long totalPrioritariosAguardando,
    long totalFinalizadas) {
}
