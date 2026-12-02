package com.innopolis.olang.parser.ast;

/**
 * Обозначает операторы языка
 *
 * Возможные реализации:
 * Assignment, IfStatement, WhileLoop,
 * ReturnStatement, ExpressionStatement
 *
 * Любой оператор может находиться в теле метода
 * или конструктора, поэтому Statement расширяет BodyElement
 */
public interface Statement extends BodyElement {
}
