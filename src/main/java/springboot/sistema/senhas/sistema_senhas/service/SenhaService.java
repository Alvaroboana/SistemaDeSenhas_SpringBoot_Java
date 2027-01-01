package springboot.sistema.senhas.sistema_senhas.service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import springboot.sistema.senhas.sistema_senhas.dto.PainelResponseDto;
import springboot.sistema.senhas.sistema_senhas.model.Senha;
import springboot.sistema.senhas.sistema_senhas.model.StatusSenha;
import springboot.sistema.senhas.sistema_senhas.model.TipoSenha;

@Service
public class SenhaService {

    // Esse comparator é para Ordenar a fila tendo em conta a prioridade da senha e a ordem de chegada
    private static final Comparator<Senha> ORDEM_NA_FILA = Comparator
            .comparingInt((Senha s) -> s.tipo().getPesoPrioridade())
            .thenComparingLong(Senha::ordemChegada);

    // Essa fila ai é para quem esta a aguardar para ser atendido
    private final Queue<Senha> fila = new PriorityQueue<>(ORDEM_NA_FILA);

    // Esse fica com o historico/dicinario tonto os que estão a a guardar para seratendido, os que ja foram atendidos e os chamados, Permitindo "Fazer consulta usando chave-valor"
    private Map<String, Senha> historico = new HashMap<>();

    // Gera valores não repetidos/ unicos para cada cidadão tendo em conta a ordem
    // de chegada/emissão
    private final AtomicLong sequeciaGeral = new AtomicLong(0);

    // Esse Map gera Ordeda os codigos das senhas Tanto Prioritarias quanto as Normais ao inves de gerar desta forma(P001, N002)
    // Ela separa da seguinte forma, para Senhas Normais(N001, N002, N003) e para Prioritario(P001, P002, P003)
    // É por isso que é um map de TipoSenha e AtomicLong, Chave -> Valor
    private final Map<TipoSenha, AtomicLong> contadoresPorTipo = Map.of(
            TipoSenha.PRIORITARIO, new AtomicLong(0), TipoSenha.NORMAL, new AtomicLong(0));

            private Senha ultimaChamada;

            public synchronized Senha emitirSenha(TipoSenha tipoSenha){

                if (tipoSenha == null) {
                    throw new IllegalArgumentException("O tipo de senha é Obrigatorio.");
                }

                // Aque nos declaramos essa variavel e atribuimos a ela a soma da squecia geral que declaramos como AtomicLong para evitar senhas duplicadas e gerar valores unicos
                var ordem = sequeciaGeral.incrementAndGet();

                // Esse dai busca no Map o AtomicLong do Tipo Ex(se for um Priorioario vai buscar o numero do Prioritario e se for um Normal vai buscar a do normal) isso é para evitar isso P001, N002, P003 e assim sucessivamente.
                var numero = contadoresPorTipo.get(tipoSenha).incrementAndGet();

                // Essa é só a formatação da Senha Ela seguira esse modelo P-001, N-001, e assim por diante
                var codigo = "%s-%03d".formatted(tipoSenha.getPrefixo(), numero);

                var novaSenha = new Senha(codigo, tipoSenha, ordem, StatusSenha.AGUARDANDO, null, LocalDateTime.now(), null);

                // Adiciona a Senha na fila
                fila.add(novaSenha);

                //Regista a nova Senha no Map que é o nosso historico/dicionario
                historico.put(codigo, novaSenha);

                return novaSenha;
            }

            public synchronized Optional<Senha> chamarProximaSenhas(String caixa){
                if (caixa == null || caixa.isBlank()) {
                        throw new IllegalArgumentException("Informe o caixa.");
                }


                //fila.poll() tenta tirar da fila a senha mais prioritária (se existir).
                // Isso dai -> Optional.ofNullable(valor) é só uma forma de fazer if e else para testar e tratar caso isso devolva um null 
                return Optional.ofNullable(fila.poll()).map(senha -> {
                    var chamada = senha.chamarSenha(caixa.trim());
                    historico.put(chamada.codigo(), chamada);
                    ultimaChamada = chamada;
                    return chamada;
                });

            }


            public synchronized Optional<Senha> finalizar(String codigo){
                return Optional.ofNullable(historico.get(codigo.toUpperCase())).filter(s -> s.status() == StatusSenha.CHAMADA).map(s -> {
                   var finalizada = s.finalizarSenha();
                   historico.put(finalizada.codigo(), finalizada);
                   return finalizada;

                });
            }

            public synchronized Optional<Senha> buscarPorCodigo(String codigo){
                return Optional.ofNullable(historico.get(codigo.toUpperCase()));
            }

            public synchronized List<Senha> listarFila(){
                return fila.stream().sorted(ORDEM_NA_FILA).toList();

            }

            public synchronized PainelResponseDto obterPainel(){
                var filaOrdenada =listarFila();
                var prioritarios = filaOrdenada.stream().filter(s -> s.tipo() == TipoSenha.PRIORITARIO).count();
                var finalizadas =historico.values().stream().filter(s -> s.status() == StatusSenha.FINALIZADA).count();
                return new PainelResponseDto(ultimaChamada, filaOrdenada.stream().limit(5).toList(), filaOrdenada.size(), prioritarios, finalizadas);
            }

}
