import java.util.Comparator;
import java.util.NoSuchElementException;

/**
 * Árvore binária de busca balanceada AVL. Herda da ABB a pesquisa, o percurso e a medição;
 * a inserção e a remoção reaproveitam os métodos da ABB e rebalanceiam cada subárvore
 * no retorno da recursão.
 */
public class AVL<K, V> extends ABB<K, V> {

	/**
	 * Construtor da classe.
	 * Cria uma árvore AVL vazia que organiza os elementos pela ordem natural das chaves.
	 */
	public AVL() {
		super();
	}

	/**
	 * Construtor da classe.
	 * Cria uma árvore AVL vazia.
	 * @param comparador o comparador a ser utilizado para organizar os elementos da árvore.
	 */
	public AVL(Comparator<K> comparador) {
		super(comparador);
	}

	/**
	 * Método recursivo responsável por adicionar um item à árvore.
	 * @param raizArvore raiz da árvore ou subárvore em que o item será adicionado.
	 * @param chave chave do item que deverá ser adicionado à árvore.
	 * @param item item que deverá ser adicionado à árvore.
	 * @return a raiz atualizada da árvore ou subárvore balanceada AVL em que o item foi adicionado.
	 */
	@Override
	protected No<K, V> inserir(No<K, V> raizArvore, K chave, V item) {
		/*
		 * Por que balancear em todos os nós do caminho, e não só na raiz?
		 * A inserção (e a remoção) muda a altura de apenas uma subárvore em cada nível do
		 * caminho percorrido da raiz até o ponto de alteração. O desbalanceamento pode surgir
		 * em QUALQUER nó desse caminho (aquele cujas subárvores passaram a diferir em 2 níveis),
		 * e não necessariamente na raiz da árvore. Como a recursão desfaz o caminho de baixo para
		 * cima, balanceamos cada nó ao retornar: assim, quando um nó é verificado, suas
		 * subárvores já são AVL e a altura delas já está correta, de modo que uma única rotação
		 * (simples ou dupla) o corrige. Os nós fora do caminho não tiveram a altura alterada e
		 * não precisam ser verificados. Balancear só a raiz deixaria nós internos fora do
		 * limite |fator| <= 1, e a árvore perderia a garantia de altura O(log n).
		 */
		return balancear(super.inserir(raizArvore, chave, item));
	}

	/**
	 * Método recursivo responsável por localizar na árvore ou subárvore o antecessor do nó que deverá ser retirado.
	 * @param itemRetirar referência ao nó que armazena o item que deverá ser retirado da árvore.
	 * @param raizArvore raiz da árvore ou subárvore em que o antecessor do nó que deverá ser retirado deverá ser localizado.
	 * @return a raiz atualizada da árvore ou subárvore balanceada AVL após a remoção do antecessor do nó que foi retirado da árvore.
	 */
	@Override
	protected No<K, V> removerNoAntecessor(No<K, V> itemRetirar, No<K, V> raizArvore) {
		// a retirada do antecessor também altera a altura dos nós do caminho percorrido (ver explicação em inserir)
		return balancear(super.removerNoAntecessor(itemRetirar, raizArvore));
	}

	/**
	 * Método recursivo responsável por localizar um item na árvore e retirá-lo da árvore.
	 * @param raizArvore raiz da árvore ou subárvore da qual o item será retirado.
	 * @param chaveRemover chave do item que deverá ser localizado e removido da árvore.
	 * @return a raiz atualizada da árvore ou subárvore balanceada AVL da qual o item foi retirado.
	 */
	@Override
	protected No<K, V> remover(No<K, V> raizArvore, K chaveRemover) {
		// a remoção também altera a altura dos nós do caminho percorrido (ver explicação em inserir)
		return balancear(super.remover(raizArvore, chaveRemover));
	}

	/**
	 * Retorna uma lista com os itens cujas chaves estão no intervalo [deOnde, ateOnde],
	 * em ordem crescente de chave. Subárvores inteiramente fora do intervalo não são visitadas.
	 * @param deOnde início do intervalo (inclusive).
	 * @param ateOnde fim do intervalo (inclusive).
	 * @return lista com os itens do intervalo, em ordem crescente de chave (vazia, se não houver itens).
	 * @throws IllegalArgumentException caso deOnde seja maior do que ateOnde.
	 */
	public Lista<V> recortar(K deOnde, K ateOnde) {

		iniciarMedicao();
		try {
			if (comparar(deOnde, ateOnde) > 0) {
				throw new IllegalArgumentException("O início do intervalo não pode ser maior do que o fim.");
			}
			Lista<V> resultado = new Lista<>();
			recortar(raiz, deOnde, ateOnde, resultado);
			return resultado;
		} finally {
			finalizarMedicao();
		}
	}

	/** Percurso em ordem restrito ao intervalo: só desce para subárvores que podem conter chaves dele. */
	private void recortar(No<K, V> raizArvore, K deOnde, K ateOnde, Lista<V> resultado) {

		if (raizArvore == null) {
			return;
		}
		int comparaInicio = comparar(deOnde, raizArvore.getChave());  // < 0: chave do nó está acima do início
		int comparaFim = comparar(ateOnde, raizArvore.getChave());    // > 0: chave do nó está abaixo do fim

		if (comparaInicio < 0) {
			recortar(raizArvore.getEsquerda(), deOnde, ateOnde, resultado);
		}
		if (comparaInicio <= 0 && comparaFim >= 0) {
			resultado.inserirFinal(raizArvore.getItem());
		}
		if (comparaFim > 0) {
			recortar(raizArvore.getDireita(), deOnde, ateOnde, resultado);
		}
	}

	/**
	 * Retorna o item de menor chave maior ou igual à chave informada (função teto),
	 * percorrendo um único caminho a partir da raiz.
	 * @param chave chave de referência.
	 * @return o item de menor chave maior ou igual a chave.
	 * @throws java.util.NoSuchElementException caso todas as chaves da árvore sejam menores do que chave.
	 */
	public V teto(K chave) {

		iniciarMedicao();
		try {
			No<K, V> atual = raiz;
			No<K, V> candidato = null;
			while (atual != null) {
				int resultado = comparar(chave, atual.getChave());
				if (resultado == 0) {
					return atual.getItem();
				} else if (resultado < 0) {
					candidato = atual;   // chave do nó é maior: pode ser o teto; procura algo menor à esquerda
					atual = atual.getEsquerda();
				} else {
					atual = atual.getDireita();
				}
			}
			if (candidato == null) {
				throw new NoSuchElementException("Não há chave maior ou igual à informada.");
			}
			return candidato.getItem();
		} finally {
			finalizarMedicao();
		}
	}

	/**
	 * Verifica o fator de balanceamento da raiz da subárvore e, se for 2 ou -2,
	 * aplica a rotação simples ou dupla adequada. Caso contrário, apenas atualiza a altura da raiz.
	 * @param raizArvore raiz da subárvore a ser balanceada.
	 * @return a raiz da subárvore balanceada.
	 */
	private No<K, V> balancear(No<K, V> raizArvore) {

		if (raizArvore == null) {
			return null;
		}
		int fator = raizArvore.getFatorBalanceamento();
		if (fator == 2) {
			if (raizArvore.getEsquerda().getFatorBalanceamento() == -1) {
				raizArvore.setEsquerda(rotacionarEsquerda(raizArvore.getEsquerda()));
			}
			return rotacionarDireita(raizArvore);
		} else if (fator == -2) {
			if (raizArvore.getDireita().getFatorBalanceamento() == 1) {
				raizArvore.setDireita(rotacionarDireita(raizArvore.getDireita()));
			}
			return rotacionarEsquerda(raizArvore);
		}
		raizArvore.setAltura();
		return raizArvore;
	}

	/**
	 * Rotação simples à direita em torno do nó p.
	 * @param p raiz da subárvore desbalanceada à esquerda.
	 * @return a nova raiz da subárvore (o antigo filho à esquerda de p).
	 */
	private No<K, V> rotacionarDireita(No<K, V> p) {

		No<K, V> u = p.getEsquerda();
		p.setEsquerda(u.getDireita());
		u.setDireita(p);
		p.setAltura();
		u.setAltura();
		return u;
	}

	/**
	 * Rotação simples à esquerda em torno do nó p.
	 * @param p raiz da subárvore desbalanceada à direita.
	 * @return a nova raiz da subárvore (o antigo filho à direita de p).
	 */
	private No<K, V> rotacionarEsquerda(No<K, V> p) {

		No<K, V> u = p.getDireita();
		p.setDireita(u.getEsquerda());
		u.setEsquerda(p);
		p.setAltura();
		u.setAltura();
		return u;
	}
}
