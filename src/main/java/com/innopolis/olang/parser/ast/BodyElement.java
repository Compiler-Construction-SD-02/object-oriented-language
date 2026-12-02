package com.innopolis.olang.parser.ast;

/**
 * Обозначает узлы, которые могут находиться в теле метода,
 * конструктора, условного оператора или цикла
 *
 * Возможные реализации:
 * VariableDeclaration и все реализации Statement
 *
 * Объявление локальной переменной тоже является BodyElement,
 * но не является Statement
 */
public interface BodyElement {
}