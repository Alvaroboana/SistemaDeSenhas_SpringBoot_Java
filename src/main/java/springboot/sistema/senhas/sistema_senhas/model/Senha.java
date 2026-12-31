package springboot.sistema.senhas.sistema_senhas.model;

import java.time.LocalDateTime;

public record Senha(String codigo,
        TipoSenha tipo,
        long ordemChegada,
        StatusSenha status,
        String cabine,
        LocalDateTime emitidaEm,
        LocalDateTime chamadaEm) {

    public Senha chamarSenha(String cabine) {
        return new Senha(codigo, tipo, ordemChegada, status.CHAMADA, cabine, emitidaEm, chamadaEm.now());
    }

    public Senha finalizarSenha() {
        return new Senha(codigo, tipo, ordemChegada, status.FINALIZADA, cabine, emitidaEm, chamadaEm);
    }

}