import java.time.LocalDate;

public class Main {

    public static void main(String[] args) {
        LocalDate hoje = LocalDate.now();

        Produto[] estoque = new Produto[5];
        estoque[0] = new ProdutoNaoPerecivel("Vassoura", 10.00); // margem padrao (20%)
        estoque[1] = new ProdutoNaoPerecivel("Panela", 80.00, 0.45); // margem informada
        estoque[2] = new ProdutoPerecivel("Leite", 4.00, 0.20, hoje.plusDays(30)); // longe de vencer
        estoque[3] = new ProdutoPerecivel("Iogurte", 3.00, 0.30, hoje.plusDays(3)); // vence em 3 dias -> desconto
        estoque[4] = new ProdutoPerecivel("Pao", 5.00, 0.10, hoje.plusDays(7)); // vence em 7 dias -> desconto

        // polimorfismo
        for (int i = 0; i < estoque.length; i++) {
            System.out.println(estoque[i]);
        }
    }
}

abstract class Produto {

    private static final double MARGEM_PADRAO = 0.2;

    private String descricao;
    protected double precoCusto;
    protected double margemLucro;

    protected Produto(String descricao, double precoCusto, double margemLucro) {
        init(descricao, precoCusto, margemLucro);
    }

    protected Produto(String descricao, double precoCusto) {
        init(descricao, precoCusto, MARGEM_PADRAO);
    }

    private void init(String descricao, double precoCusto, double margemLucro) {
        this.descricao = descricao;
        this.precoCusto = precoCusto;
        this.margemLucro = margemLucro;
    }

    public abstract double valorVenda();

    public String toString() {
        return descricao
                + " - custo: R$ " + String.format("%.2f", precoCusto)
                + " - venda: R$ " + String.format("%.2f", valorVenda());
    }
}

class ProdutoNaoPerecivel extends Produto {

    public ProdutoNaoPerecivel(String descricao, double precoCusto, double margemLucro) {
        super(descricao, precoCusto, margemLucro);
    }

    public ProdutoNaoPerecivel(String descricao, double precoCusto) {
        super(descricao, precoCusto);
    }

    public double valorVenda() {
        return precoCusto + (precoCusto * margemLucro);
    }
}

class ProdutoPerecivel extends Produto {

    private static final double DESCONTO = 0.25;
    private static final int PRAZO_DESCONTO = 7;

    private LocalDate dataDeValidade;

    public ProdutoPerecivel(String descricao, double precoCusto, double margemLucro, LocalDate dataDeValidade) {
        super(descricao, precoCusto, margemLucro);
        if (dataDeValidade.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Nao pode cadastrar produto ja vencido: " + descricao);
        }
        this.dataDeValidade = dataDeValidade;
    }

    public LocalDate getDataDeValidade() {
        return dataDeValidade;
    }

    public boolean estaVencido() {
        return dataDeValidade.isBefore(LocalDate.now());
    }

    public boolean venceEmBreve() {
        if (estaVencido()) {
            return false;
        }
        LocalDate limite = LocalDate.now().plusDays(PRAZO_DESCONTO);
        return !dataDeValidade.isAfter(limite);
    }

    public double valorVenda() {
        if (estaVencido()) {
            return 0;
        }
        double preco = precoCusto + (precoCusto * margemLucro);
        if (venceEmBreve()) {
            preco = preco - (preco * DESCONTO);
        }
        return preco;
    }

    public String toString() {
        String texto = super.toString() + " - validade: " + dataDeValidade;
        if (estaVencido()) {
            texto = texto + " (VENCIDO - nao pode ser vendido)";
        } else if (venceEmBreve()) {
            texto = texto + " (desconto de 25%)";
        }
        return texto;
    }
}
