Grupo 26
Filipe Corrêa nº 56962 

Testado localmente usando PostgreSQL com o DBeaver

1º - run schema.sql

2º - run data.sql

3º -run procedures.sql

4º run queries.sql
---Testar procedures---

1º take_inventory_item(staff_id,inventory_id,quantity)---------------------------------------------------------------------------------

    A) PARA VER OS ULTIMOS ACESSOS AO INVENTARIO

        SELECT * 
        FROM view_recent_inventario_acessos
        ORDER BY Data_Acesso DESC


    B) PARA VER QUANTIDADE ACTUAL DO INVENTARIO TESTE

        SELECT Inventario.ID,
            Inventario.Nome,
            Inventario.Quantidade
        FROM Inventario
        WHERE Inventario.ID = 10;


    C) O FUNCIONARIO DE ID 14 RETIROU 2 QUANTIDADES DO INVENTARIO ID 10

        SELECT take_inventory_item(14, 10,2);

    D) A QUANTIDADE DO ITEM FOI REDUZIDA 

        SELECT Inventario.ID,
            Inventario.Nome,
            Inventario.Quantidade
        FROM Inventario
        WHERE Inventario.ID = 10;

    E) NOVO REGISTO DE ACESSO

        SELECT * 
        FROM view_recent_inventario_acessos
        ORDER BY Data_Acesso DESC

2º - get_my_info(email,password)------------------------------------------------------------------------------------------------------

    A) FUNÇAO PARA SIMULAR LOGIN SIMPLES. SE ERRAR NO EMAIL OU PASSWORD ELE AVISA.

        SELECT * FROM get_my_info('vcunha@example.com', '#xHu1Z*nkB');

3º - make_appointment_auto_staff(id_utente,data,hora,tipo de consulta)--------------------------------------------------------------

NOTA : O STAFF É ESCOLHIDO AUTOMATICAMENTE. NÃO CONSEGUI AINDA IMPLEMENTAR HORARIOS FUNCIONAIS AO STAFF :(


    A) VARA VISUALIZAR MARCAÇÕES DO UTILIZADOR 1. VIEW ESPECIFICO PARA O ID 1

        SELECT * FROM view_marcacoes_utente1; 

    B) O UTILIZADOR 1 MARCOU UMA CONSULTA 

        SELECT make_appointment_auto_staff(1, '2025-11-10', '10:00', 'Consulta Geral');
    
    C) DEVE APARECER A UMA NOVA CONSULTA POR REALIZAR Consulta Geral

        SELECT * FROM view_marcacoes_utente1; 

4º add_or_update_inventory_item(nome do item, quantidade,fornecedor)----------------------------------------------------------------------
    
    NOTA: NO CASO DE DE O ITEM JA EXISTIR NO INVENTARIO ELE ADICIONA A QUANTIDADE SEM ACTUALIZAR O FORNECEDOR

    A) VISUALIZAR UM ITEM QUE CHAMA Seringa NO INVENTARIO. AINDA NAO EXISTE
    
        SELECT ID AS item_id,
            Nome AS item_nome,
            Quantidade AS item_quantidade,
            Fornecedor_ID,
            Medicamento_ID,
            Data_Entrega
        FROM Inventario
        WHERE Nome = 'Seringa'; 
    
    B) INVOCAÇÃO DA FUNÇÃO PARA CRIAR O ITEM Seringa 100 QUANTIDADES COM O fornecedor id 1

        SELECT * FROM add_or_update_inventory_item('Seringa', 100, 1);  

    C) ITEM NO INVENTARIO Seringa FOI CRIADO     

        SELECT ID AS item_id,
            Nome AS item_nome,
            Quantidade AS item_quantidade,
            Fornecedor_ID,
            Medicamento_ID,
            Data_Entrega
        FROM Inventario
        WHERE Nome = 'Seringa'; 

    D) NO CASO DE UM ITEM JA EXISTIR ELE ATUALIZA. VISUALIZAR O MEDICAMENTO Insulina Glargina

        SELECT ID AS item_id,
            Nome AS item_nome,
            Quantidade AS item_quantidade,
            Fornecedor_ID,
            Medicamento_ID,
            Data_Entrega
        FROM Inventario
        WHERE Nome = 'Insulina Glargina'; 

    E)INVOCAÇÃO DA FUNÇAO. VAI ATUALIZAR O ITEM E ADICIONAR 10

        SELECT * FROM add_or_update_inventory_item('Insulina Glargina', 10, 1); 

    F) ITEM FOI ATUALIZADO

        SELECT ID AS item_id,
            Nome AS item_nome,
            Quantidade AS item_quantidade,
            Fornecedor_ID,
            Medicamento_ID,
            Data_Entrega
        FROM Inventario
        WHERE Nome = 'Insulina Glargina'; 

    G) DA ERRO SE O VALOR FOR NEGATIVO

        SELECT * FROM add_or_update_inventory_item('Seringa', -5, 1);

5º change_internamento_staff(id internamento, id staff)---------------------------------------------------------------------------------

    A) VISUALIZA AS INFORMAÇOES DE INTERNAMENTO ID 1. VIEW ESPECIFICO PARA INTERNAMENTO 1  

        SELECT * FROM view_internamento_1;
    
    B) CHAMA A FUNCAO PARA MUDAR PARA O STAFF ID 13 NO INTERNAMENTO 1

        SELECT * FROM change_internamento_staff(1,13);

    C) AGORA O STAFF É DIFERENTE

        SELECT * FROM view_internamento_1;
