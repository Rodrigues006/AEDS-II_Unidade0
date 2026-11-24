import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.function.Function;

public class ABB<K, V> implements IMapeamento<K, V>{

	// atributos
	private long comparacoes;
	private long inicio;
	private long termino;

	private No<K, V> raiz;
	private Comparator<K> comparador;
	private int tamanho;
	
	/**
	 * Construtor da classe.
	 * @param comparador o comparador a ser utilizado para organizar os elementos da árvore.  
	 */
	public ABB(Comparator<K> comparador) {
		this.raiz = null;
		this.comparador = comparador;
		this.tamanho = 0;
		this.comparacoes = 0;
		this.inicio = 0;
		this.termino = 0;
	}
	
	// metodo arvore vazia
	public boolean vazia() {
		return raiz == null;
	}

	// metodos get
	@Override
	public long getComparacoes() {
		return comparacoes;
	}

	@Override
	public double getTempo() {
		return (termino - inicio) / 1_000_000;
	}

	// metodos pesquisar
	public V pesquisar(K chave) {
		return pesquisar (raiz, chave);
	}

	private V pesquisar(No<K, V> no, K chave) {
		if(no == null) {
			throw new NoSuchElementException("Chave nao encontrada: " + chave);
		}

		int comparacao = comparador.compare(chave, no.getChave());

		if(comparacao == 0) 
			return no.getItem();
		else if(comparacao < 0) 
			return pesquisar(no.getEsquerda(), chave);
		else
			return pesquisar(no.getDireita(), chave);
	}

	//metodos inserir
	public int inserir(K chave, V item) {
		raiz = inserir(raiz, chave, item);
		tamanho++;
		return tamanho;
	}

	protected No<K, V> inserir(No<K, V> no, K chave, V item) {
		if(no == null)
			return new No<> (chave, item);

		int comparacao = comparador.compare(chave, no.getChave());

		if(comparacao == 0) 
			throw new IllegalArgumentException("Chave duplicada: " + chave);
		else if(comparacao < 0) {
			no.setEsquerda(inserir(no.getEsquerda(), chave, item));
		}
		else
			no.setDireita(inserir(no.getDireita(), chave, item));

		return no;
	}

	// metodos remover
	public V remover(K chave) {
		
	}

	private No<K, V> remover(No<K, V> no, K chave) {

	}

	private No<K, V> removeAncestral(No<K, V> noRemover, No<K, V> raiz) {

	}

	// metodos caminhamento
	// caminhamento em ordem
	// caminhamento pre-ordem
	// caminhamento pos-ordem
}
