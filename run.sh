#!/bin/bash
# Compilar e executar o Sistema de Controle Financeiro

SRC="src"
BIN="bin"
MAIN="financeiro.FinanceApp"

echo "Compilando..."
mkdir -p $BIN
javac -d $BIN $(find $SRC -name "*.java")

if [ $? -eq 0 ]; then
    echo "Compilado com sucesso! Iniciando aplicação..."
    java -cp $BIN $MAIN
else
    echo "Erro na compilação."
fi
