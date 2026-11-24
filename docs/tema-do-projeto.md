# Tema do projeto

## Identificação

- Nome: `lojacameras2026`
- Tema: loja de câmeras fotográficas
- Objetivo: cadastrar câmeras e organizá-las por categoria comercial

## Entidade de classificação

- Nome no singular: `CategoriaCamera`
- Nome no plural: categorias de câmeras
- Descrição: classificação utilizada para organizar o estoque da loja
- Exemplos: DSLR, Mirrorless, Action Cam, Compacta e Cinema
- Status: ativo ou inativo

## Entidade principal

- Nome no singular: `Camera`
- Nome no plural: câmeras
- Código único: SKU da loja
- Descrição: modelo comercial da câmera
- Medida quantitativa: saldo em estoque
- Valor monetário: valor unitário de venda
- Valor calculado: saldo em estoque multiplicado pelo valor unitário
- Data relevante: data de cadastro
- Status: ativo ou inativo

## Entidade complementar

- Nome no singular: `Fornecedor`
- Identificação: CNPJ
- Relacionamento: uma câmera pode ter um fornecedor opcional

## Relacionamento

- Uma categoria de câmera pode classificar várias câmeras.
- Cada câmera pertence a uma categoria.

## Exemplos

| Categoria | SKU | Câmera | Saldo | Valor unitário |
|---|---|---|---:|---:|
| Mirrorless | `CAM-SONY-A7IV` | Sony Alpha A7 IV | 4 | 12990,00 |
| DSLR | `CAM-CANON-90D` | Canon EOS 90D | 6 | 7490,00 |
| Action Cam | `CAM-GOPRO-13` | GoPro HERO13 Black | 12 | 2899,00 |

## Correspondência com o projeto de referência

```text
GrupoProduto -> CategoriaCamera
Produto      -> Camera
código de barras -> SKU
```

A partir das aulas 11-17 o tema também replica concorrência de estoque, contas de acesso, JWT, refresh token, autorização por perfil, JaCoCo, auditoria e proteção de login — sem mudar o domínio comercial da loja.
