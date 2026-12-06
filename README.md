# Máquina de Refrigerante

Aplicação Java Swing: lado do cliente (compra e cálculo de troco) e área de manutenção
(adicionar dinheiro ao caixa de troco, repor estoque, relatório de renda).
O caixa de troco é separado do total das vendas.

- Cédulas: R$ 2, 5 e 10 | Moedas: R$ 0,50 e 1,00
- 5 produtos com preços distintos
- Classe principal: `src.Main`

## Estrutura

| Classe | Papel |
|---|---|
| `Produto`, `Caixa`, `Compra`, `ResultadoCompra`, `Moeda` | regras de negócio |
| `Maquina` | estado compartilhado (produtos e caixa) |
| `Main`, `TelaCliente`, `TelaManutencao` | interface gráfica |

`test/` tem os testes JUnit 4. `REFATORACAO.md` explica o que foi refatorado e por quê.

## Abrir no IntelliJ
File > Open > selecione a pasta (ou o `pom.xml`) > "Open as Project". Os testes rodam
com o botão direito em `test` > Run.

## Abrir no Eclipse (para o plugin Metrics)
File > Import > Existing Projects into Workspace. O Eclipse mede só a pasta `src`.

## Enviar ao GitHub
    git add .
    git commit -m "Versão refatorada com testes"
    git push
