package com.innopolis.olang.parser.ast;

/**
 * Общий родительский класс всех конкретных узлов AST
 *
 * Например, Program, ClassDeclaration, IntegerLiteral,
 * MethodCall, IfStatement
 *
 * Объекты Node напрямую не создаются
 * Каждый конкретный узел представляет отдельную конструкцию языка O
 */
public abstract class Node {
}