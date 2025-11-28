# Chat P2P com Voz

Este projeto implementa um chat cliente-servidor em Java com suporte a chamadas de voz P2P.

## Estrutura do Projeto

*   `src/`: Código fonte (.java)
*   `bin/`: Arquivos compilados (.class)
*   `dist/`: Executáveis (.jar) e configuração

## Como Compilar

Para compilar o projeto, execute o seguinte comando na raiz:

```bash
javac -d bin -sourcepath src src/servidor/*.java src/cliente/*.java
```

## Como Criar os JARs

```bash
jar cfe dist/servidor.jar servidor.Servidor -C bin servidor
jar cfe dist/cliente.jar cliente.App -C bin cliente
```

## Como Executar

### Servidor
1.  Vá para a pasta `dist`:
    ```bash
    cd dist
    ```
2.  Execute o servidor:
    ```bash
    java -jar servidor.jar
    ```

### Cliente
1.  Vá para a pasta `dist`:
    ```bash
    cd dist
    ```
2.  Edite o arquivo `server_ip.txt` com o IP do servidor (ou deixe 127.0.0.1 para local).
3.  Execute o cliente:
    ```bash
    java -jar cliente.jar
    ```

## Funcionalidades
*   Chat de texto em tempo real.
*   Chamadas de voz P2P (UDP).
*   Detecção automática de IP local.
*   Configuração de IP do servidor via arquivo.
