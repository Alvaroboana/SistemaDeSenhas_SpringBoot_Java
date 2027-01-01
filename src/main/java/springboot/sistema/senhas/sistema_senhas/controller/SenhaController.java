package springboot.sistema.senhas.sistema_senhas.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import springboot.sistema.senhas.sistema_senhas.dto.PainelResponseDto;
import springboot.sistema.senhas.sistema_senhas.dto.SenhaDto;
import springboot.sistema.senhas.sistema_senhas.dto.TipoSehnhaDto;
import springboot.sistema.senhas.sistema_senhas.model.Senha;
import springboot.sistema.senhas.sistema_senhas.service.SenhaService;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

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

    @GetMapping("/{codigo}")
    public ResponseEntity<Senha> buscar(@PathVariable String codigo) {
        return senhaService.buscarPorCodigo(codigo).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());

    }

    @GetMapping("/fila")
    public List<Senha> listarFila() {
        return senhaService.listarFila();
    }

    @GetMapping("/painel")
    public PainelResponseDto painel() {
        return senhaService.obterPainel();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> tratarErroValidar(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("erro", ex.getMessage()));
    }

}
