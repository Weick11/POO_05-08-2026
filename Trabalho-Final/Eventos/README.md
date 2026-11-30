# Sistema de Gestão de Eventos e Ingressos

Projeto de Programação Orientada a Objetos (POO) para gerenciamento de eventos, cotas promocionais, vendas e emissão de ingressos em Java, com leitura de arquivos CSV, regras centralizadas no `GerenciadorEventos` e interface web com Spring Boot e Vaadin.

## Instruções de Execução

### Pré-requisitos
* Java 25 e Maven configurados no ambiente.
* Arquivos `.csv` separados por ponto e vírgula (`;`) na pasta `dados/` (a partir do diretório raiz do módulo, ex.: `Trabalho-Final/Eventos/dados/`):
  * `eventos.csv`
  * `modalidades_evento.csv`
  * `vendas.csv`
  * `ingressos.csv`

### Executar a aplicação web (Spring Boot + Vaadin)
Na pasta onde está o `pom.xml`:

```bash
mvn spring-boot:run -Dmaven.test.skip=true






