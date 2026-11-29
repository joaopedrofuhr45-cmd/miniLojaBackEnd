-- Roda só na primeira criação do volume do Postgres: banco separado para os testes de integração.
create database miniloja_test owner miniloja;
