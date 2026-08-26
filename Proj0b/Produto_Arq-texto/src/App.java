import java.nio.charset.Charset;
import java.util.Scanner;
import java.io.File;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class App {

    /** Quantidade máxima de produtos que podem ser armazenados no vetor */
    static final int MAX_NOVOS_PRODUTOS = 10;

    /** Nome do arquivo de dados. O arquivo deve estar localizado na raiz do projeto */
    static String nomeArquivoDados;
    
    /** Scanner para leitura de dados do teclado */
    static Scanner teclado;

    /** Vetor de produtos cadastrados */
    static Produto[] produtosCadastrados;

    /** Quantidade de produtos cadastrados atualmente no vetor */
    static int quantosProdutos = 0;

    /** Gera um efeito de pausa na CLI. Espera por um enter para continuar */
    static void pausa() {
        System.out.println("Digite enter para continuar...");
        teclado.nextLine();
    }

    /** Cabeçalho principal da CLI do sistema */
    static void cabecalho() {
        System.out.println("AEDs II COMÉRCIO DE COISINHAS");
        System.out.println("=============================");
    }
    
    /** Imprime o menu principal, lê a opção do usuário e a retorna (int).
     * @return Um inteiro com a opção do usuário.
    */
    static int menu() {
        cabecalho();
        System.out.println("1 - Listar todos os produtos");
        System.out.println("2 - Procurar e imprimir os dados de um produto");
        System.out.println("3 - Cadastrar novo produto");
        System.out.println("0 - Sair");
        System.out.print("Digite sua opção: ");
        return Integer.parseInt(teclado.nextLine());
    }
    
    /**
     * Lê os dados de um arquivo-texto e retorna um vetor de produtos. Arquivo-texto no formato
     * N (quantidade de produtos) <br/>
     * tipo;descrição;preçoDeCusto;margemDeLucro;[dataDeValidade] <br/>
     * Deve haver uma linha para cada um dos produtos. Retorna um vetor vazio em caso de problemas com o arquivo.
     * @param nomeArquivoDados Nome do arquivo de dados a ser aberto.
     * @return Um vetor com os produtos carregados, ou vazio em caso de problemas de leitura.
     */
    static Produto[] lerProdutos(String nomeArquivoDados) {

        Produto[] produtos;

        try (Scanner arquivo = new Scanner(new File(nomeArquivoDados), Charset.forName("UTF-8"))) {

            int quantos = Integer.parseInt(arquivo.nextLine().trim());
            produtos = new Produto[quantos + MAX_NOVOS_PRODUTOS];
            quantosProdutos = 0;

            for (int i = 0; i < quantos && arquivo.hasNextLine(); i++) {
                String linha = arquivo.nextLine().trim();
                if (linha.isEmpty()) continue;
                try {
                    produtos[quantosProdutos] = Produto.criarDoTexto(linha);
                    quantosProdutos++;
                } catch (Exception e) {
                    System.out.println("Linha ignorada (" + linha + "): " + e.getMessage());
                }
            }

        } catch (Exception e) {
            System.out.println("Problema na leitura do arquivo: " + e.getMessage());
            produtos = new Produto[MAX_NOVOS_PRODUTOS];
            quantosProdutos = 0;
        }

        return produtos;
    }
    
    /** Localiza um produto no vetor de produtos cadastrados, a partir do nome de produto informado pelo usuário, e imprime seus dados. 
     *  A busca não é sensível ao caso. Em caso de não encontrar o produto, imprime uma mensagem padrão */
    static void localizarProdutos() {
        cabecalho();
        System.out.print("Digite o nome do produto: ");
        String nome = teclado.nextLine().trim();

        for (int i = 0; i < quantosProdutos; i++) {
            if (produtosCadastrados[i].descricao.equalsIgnoreCase(nome)) {
                System.out.println(produtosCadastrados[i]);
                return;
            }
        }

        System.out.println("Produto não encontrado.");
    }
    
    /**
     * Salva os dados dos produtos cadastrados no arquivo csv informado. Sobrescreve todo o conteúdo do arquivo.
     * @param nomeArquivo Nome do arquivo a ser gravado.
     */
    public static void salvarProdutos(String nomeArquivo) {
        try (PrintWriter saida = new PrintWriter(nomeArquivo, Charset.forName("UTF-8"))) {
            saida.println(quantosProdutos);
            for (int i = 0; i < quantosProdutos; i++) {
                saida.println(produtosCadastrados[i].gerarDadosTexto());
            }
        } catch (Exception e) {
            System.out.println("Problema ao salvar o arquivo: " + e.getMessage());
        }
    }
    
    /** Lista todos os produtos cadastrados, numerados, um por linha */
    static void listarTodosOsProdutos() {
        cabecalho();
        System.out.println("PRODUTOS CADASTRADOS");

        if (quantosProdutos == 0) {
            System.out.println("Nenhum produto cadastrado.");
            return;
        }

        for (int i = 0; i < quantosProdutos; i++) {
            try {
                System.out.println((i + 1) + " - " + produtosCadastrados[i]);
            } catch (Exception e) {
                System.out.println((i + 1) + " - " + produtosCadastrados[i].descricao
                        + " (dado inválido: " + e.getMessage() + ")");
            }
        }
    }
    
    /**
     * Rotina para cadastro de um novo produto: pergunta ao usuário o tipo do produto, lê os dados correspondentes,
     * cria o objeto adequado de acordo com o tipo, inclui o produto no vetor.
     */
    static void cadastrarProduto() {
        cabecalho();
        System.out.println("CADASTRO DE NOVO PRODUTO");

        if (quantosProdutos >= produtosCadastrados.length) {
            System.out.println("Não há espaço para novos produtos.");
            return;
        }

        try {
            System.out.print("Tipo (1 - não perecível / 2 - perecível): ");
            int tipo = Integer.parseInt(teclado.nextLine().trim());

            System.out.print("Descrição: ");
            String desc = teclado.nextLine().trim();

            System.out.print("Preço de custo: ");
            double custo = Double.parseDouble(teclado.nextLine().trim().replace(",", "."));

            System.out.print("Margem de lucro (ex.: 0.30): ");
            double margem = Double.parseDouble(teclado.nextLine().trim().replace(",", "."));

            Produto novo;

            if (tipo == 2) {
                System.out.print("Data de validade (dd/mm/aaaa): ");
                DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                LocalDate validade = LocalDate.parse(teclado.nextLine().trim(), formato);
                novo = new ProdutoPerecivel(desc, custo, margem, validade);
            } else {
                novo = new ProdutoNaoPerecivel(desc, custo, margem);
            }

            produtosCadastrados[quantosProdutos] = novo;
            quantosProdutos++;
            System.out.println("Produto cadastrado com sucesso.");

        } catch (Exception e) {
            System.out.println("Não foi possível cadastrar: " + e.getMessage());
        }
    }
    
	public static void main(String[] args) {
		teclado = new Scanner(System.in, Charset.forName("UTF-8"));
        nomeArquivoDados = "dadosProdutos.csv";
        produtosCadastrados = lerProdutos(nomeArquivoDados);
        
        int opcao = -1;
      
        do{
            opcao = menu();
            switch (opcao) {
                case 1 -> listarTodosOsProdutos();
                case 2 -> localizarProdutos();
                case 3 -> cadastrarProduto();
            }
            pausa();
        }while(opcao != 0);       

        salvarProdutos(nomeArquivoDados);
        teclado.close();    
    }
}
