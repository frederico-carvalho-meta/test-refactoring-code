# language: pt

Funcionalidade: List Devolution
  Cenario: 01 - Lista devoluções com suscesso
    Dado que existam as Devoluções cadastradas no OMS
      | storeCode | source | code           |
      | 1         | OMS    | 211221694355-1 |
    E que existam as Devoluções cadastradas no Retire na Loja
      | storeCode |
      | 1         |
    E que existam as stores cadastradas
      | Company | Code | Name            |
      | 001     | 1    | LJ OTAVIO ROCHA |
    E que existam as orders cadastradas
      | Code           | Partial Id | Number         | Wave Code | Status                  | Target Store Id | Tag        | Priority | Group Priority | Allow Partial Billing | Shipping | Invoice Number | Nfe Exception Flow | Version |
      | 211221694355-1 |            | 211221694355-1 |           | PACK_INVOICE_CONFIRMED  | 1               | 11001023   | 0        |                | 1                     | 206      | A2212770       | true               | 0       |
		Quando listar devoluções
		  | collaboratorUid | storeCode | company | locale | page | size |
		  | 897645          | 001       | 001     | pt-BR  | 0    | 25   |
		Entao deve receber os itens