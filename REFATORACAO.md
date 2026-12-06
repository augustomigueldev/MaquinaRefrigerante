# Refatoração da Máquina de Refrigerante

O comportamento da aplicação continua o mesmo. O que mudou foi a organização do código.

## Problemas do código original (medidos no plugin Metrics)

| Problema | Onde | Métrica |
|---|---|---|
| Métodos enormes que montam a tela inteira | `Main.criarTelaCliente` (108 linhas) e `Main.criarTelaManutencao` (91) | Method Lines of Code, máximo 108 |
| Blocos muito aninhados (lambda dentro de lambda dentro de `for`) | `Main.criarTelaManutencao` | Nested Block Depth, máximo 7 |
| Muitas decisões num só método | `Compra.finalizarCompra` e `Caixa.fornecerTroco` | McCabe, máximo 5 |
| `Main` com tudo: telas, botões, regras de atualização | `Main` (381 linhas) | classe "faz-tudo" |
| Sucesso da compra descoberto olhando se o texto começa com "Compra realizada" | `Main` | frágil: mudar a mensagem quebra a tela |
| Vetores de 1 posição (`JButton[][] ref = { null }`) para passar botões entre telas | `Main` | gambiarra de estado compartilhado |
| Valores em reais formatados em 3 lugares diferentes | `Main`, `Produto`, `Compra` | duplicação |
| Troco guloso: R$ 6,00 com 1 nota de R$ 5 e 3 de R$ 2 falhava | `Caixa.fornecerTroco` | bug |
| Texto do estoque na tela de manutenção ficava desatualizado depois de uma venda | `Main` | bug |

## O que foi feito

1. **`Main` dividida em 3 classes:** `Main` (só abre a janela), `TelaCliente` e `TelaManutencao`. Cada ação de botão virou um método pequeno (`inserirDinheiro`, `finalizarCompra`, `adicionarEstoque`...).
2. **`Maquina` (nova):** guarda produtos e caixa e avisa as telas quando algo muda. Isso eliminou os vetores de 1 posição e corrigiu o estoque desatualizado.
3. **`ResultadoCompra` (nova):** `Compra.finalizarCompra` devolve sucesso/falha + mensagem, em vez de um texto que a tela precisava interpretar.
4. **`Compra.finalizarCompra`:** dividida em `validar`, `validarProduto`, `concluir` e `montarComprovante`.
5. **`Caixa.fornecerTroco`:** agora testa as combinações e volta atrás quando uma não fecha (`calcularTroco`, `tentarQuantidades`, `retirarDoCaixa`). Resolve o bug do troco.
6. **`Moeda` (nova):** formatação em reais num só lugar.

## Métricas (plugin Metrics 1.3.8, mesmas 3 métricas nos dois momentos)

| Métrica | Antes (média / máx.) | Depois (média / máx.) |
|---|---|---|
| McCabe Cyclomatic Complexity (por método) | 1,9 / 5 | _preencher_ |
| Nested Block Depth (por método) | 1,85 / 7 | _preencher_ |
| Method Lines of Code (por método) | 15,8 / 108 | _preencher_ |

Outros números do "antes": 405 linhas de código, 4 classes, 14 métodos.

## Testes

Veja a pasta `test/`. `CaixaTest`, `ProdutoTest`, `CompraTest`, `MaquinaTest` e `TelasTest` (26 testes JUnit 4).
O teste `fornecerTrocoCombinaNotasQuandoAMaiorNaoServe` **falhava no código original** e passa agora.
