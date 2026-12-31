package springboot.sistema.senhas.sistema_senhas.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import springboot.sistema.senhas.sistema_senhas.dto.SenhaDto;
import springboot.sistema.senhas.sistema_senhas.dto.TipoSehnhaDto;
import springboot.sistema.senhas.sistema_senhas.model.Senha;
import springboot.sistema.senhas.sistema_senhas.service.SenhaService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/senhas")
public class SenhaController {

    private final SenhaService senhaService;

    public SenhaController(SenhaService senhaService) {
        this.senhaService = senhaService;
    }

    @PostMapping
    public ResponseEntity<Senha> emitirSenha(@RequestBody TipoSehnhaDto request) {
        var senha = senhaService.emitirSenha(request.tipoSenha());
        return ResponseEntity.status(HttpStatus.CREATED).body(senha);

    }

    @PostMapping("/chamar")
    public ResponseEntity<Senha> chamarProxima(@RequestBody SenhaDto request) {

        return senhaService.chamarProximaSenhas(request.cabine()).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PostMapping("/{codigo}/finalizar")
    public ResponseEntity<Senha> finalizar(@PathVariable String codigo) {
        return senhaService.finalizar(codigo).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

}
