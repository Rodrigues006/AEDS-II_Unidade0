import java.util.Random;

/** 
 * MIT License
 *
 * Copyright(c) 2024-255 João Caram <caram@pucminas.br>
 *                       Eveline Alonso Veloso
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

public class App {
    static final int[] TAMANHOS_TESTE_GRANDE =  { 31_250_000, 62_500_000, 125_000_000, 250_000_000, 500_000_000 };
    static final int[] TAMANHOS_TESTE_MEDIO =   {     12_500,     25_000,      50_000,     100_000,     200_000 };
    static final int[] TAMANHOS_TESTE_PEQUENO = {          3,          6,          12,          24,          48 };
    static final double NANO_TO_MILLI = 1.0/1_000_000;
    static Random aleatorio = new Random(42);
    static long operacoes;
    
    /**
     * Código de teste 1. Este método percorre as posições pares do 
     * vetor somando o resto da divisão por 2 de cada elemento visitado.
     * @param vetor Vetor com dados para teste.
     * @return Quantidade de valores ímpares nas posições pares do vetor.
     */
    static int codigo1(int[] vetor) {
        int resposta = 0;
        for (int i = 0; i < vetor.length; i += 2) {
            resposta += vetor[i] % 2;
            operacoes++;
        }
        return resposta;
    }

    /**
     * Código de teste 2. Este método conta iterações em um laço interno 
     * cujo limite é reduzido pela metade a cada passo do laço externo.
     * @param vetor Vetor com dados para teste.
     * @return Quantidade de iterações realizadas no laço interno.
     */
    static int codigo2(int[] vetor) {
        int contador = 0;
        for (int k = (vetor.length - 1); k > 0; k /= 2) {
            for (int i = 0; i <= k; i++) {
                contador++;
                operacoes++;
            }
        }
        return contador;
    }

    /**
     * Código de teste 3. Ordenação por seleção (selection sort).
     * @param vetor Vetor com dados para teste.
     */
    static void codigo3(int[] vetor) {
        for (int i = 0; i < vetor.length - 1; i++) {
            int menor = i;
            for (int j = i + 1; j < vetor.length; j++) {
                operacoes++;
                if (vetor[j] < vetor[menor])
                    menor = j;
            }
            int temp = vetor[i];
            vetor[i] = vetor[menor];
            vetor[menor] = temp;
        }
    }

    /**
     * Código de teste 4 (recursivo). Este método calcula o n-ésimo
     * termo da sequência de Fibonacci usando recursividade.
     * @param n Ponto inicial do algoritmo
     * @return n-ésimo termo da sequência de Fibonacci.
     */
    static int codigo4(int n) {
        operacoes++;
        if (n <= 2)
            return 1;
        else
            return codigo4(n - 1) + codigo4(n - 2);
    }

    /**
     * Gerador de vetores aleatórios de tamanho pré-definido. 
     * @param tamanho Tamanho do vetor a ser criado.
     * @return Vetor com dados aleatórios, com valores entre 1 e (tamanho/2), desordenado.
     */
    static int[] gerarVetor(int tamanho) {
        int[] vetor = new int[tamanho];
        for (int i = 0; i < tamanho; i++) {
            vetor[i] = aleatorio.nextInt(1, tamanho/2);
        }
        return vetor;      
    }
    
    /**
     * Imprime uma linha da tabela de resultados.
     * @param algoritmo Número do algoritmo testado.
     * @param n Tamanho da entrada usada no teste.
     * @param tempoMs Tempo de execução, em milissegundos.
     */
    static void imprimirResultado(int algoritmo, int n, double tempoMs) {
        System.out.printf("%9d ; %12d ; %15d ; %12.3f%n", algoritmo, n, operacoes, tempoMs);
    }

    public static void main(String[] args) {
        System.out.println("Algoritmo ;            n ;      Operacoes ;   Tempo (ms)");

        // Algoritmos 1 e 2: teste grande.
        for (int tamanho : TAMANHOS_TESTE_GRANDE) {
            int[] vetor = gerarVetor(tamanho);

            operacoes = 0;
            long inicio = System.nanoTime();
            codigo1(vetor);
            long fim = System.nanoTime();
            imprimirResultado(1, tamanho, (fim - inicio) * NANO_TO_MILLI);

            operacoes = 0;
            inicio = System.nanoTime();
            codigo2(vetor);
            fim = System.nanoTime();
            imprimirResultado(2, tamanho, (fim - inicio) * NANO_TO_MILLI);

            vetor = null;
            System.gc();
        }

        // Algoritmo 3: teste médio.
        for (int tamanho : TAMANHOS_TESTE_MEDIO) {
            int[] vetor = gerarVetor(tamanho);

            operacoes = 0;
            long inicio = System.nanoTime();
            codigo3(vetor);
            long fim = System.nanoTime();
            imprimirResultado(3, tamanho, (fim - inicio) * NANO_TO_MILLI);

            vetor = null;
            System.gc();
        }

        // Algoritmo 4: teste pequeno. O algoritmo recebe o próprio 'n', não um vetor.
        for (int n : TAMANHOS_TESTE_PEQUENO) {
            operacoes = 0;
            long inicio = System.nanoTime();
            codigo4(n);
            long fim = System.nanoTime();
            imprimirResultado(4, n, (fim - inicio) * NANO_TO_MILLI);
        }
    }
}