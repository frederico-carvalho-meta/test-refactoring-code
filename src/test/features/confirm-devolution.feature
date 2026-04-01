# language: pt

#Funcionalidade: Confirm Devolution
#  Cenario: 01 - Confirmar devoluções com suscesso
#    Dado que existam as Devoluções cadastradas no OMS
#      | storeCode | source | code           |
#      | 1         | OMS    | 211221694355-1 |
#    E que existam as Devoluções cadastradas no Retire na Loja
#      | storeCode |
#      | 1         |
#		Quando confirmar devoluções
#		  | collaboratorUid | storeCode | company | locale | page | size |
#		  | 897645          | 001       | 001     | pt-BR  | 0    | 25   |
#		Entao deve receber os itens