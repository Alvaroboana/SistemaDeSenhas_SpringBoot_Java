package springboot.sistema.senhas.sistema_senhas.model;

public enum TipoSenha {

    PRIORITARIO("P", 1),
    NORMAL("N", 2);

    private final String prefixo;
    private final int pesoPrioridade;

    TipoSenha(String prefixo, int pesoPrioridade) {

        this.prefixo = prefixo;
        this.pesoPrioridade = pesoPrioridade;
    }

    public int getPesoPrioridade() {
        return pesoPrioridade;
    }

    public String getPrefixo() {
        return prefixo;
    }

}