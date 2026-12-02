package com.innopolis.olang.parser.ast;

import com.innopolis.olang.lexer.Span;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Представляет объявление переменной с начальным значением
 *
 * Тип переменной явно не указывается, а определяется
 * из инициализирующего выражения при семантическом анализе
 *
 * Примеры:
 * var x : 42
 * var y : Integer(5)
 * var z : x.Plus(y)
 *
 * Переменную можно объявить непосредственно внутри класса
 * или внутри тела метода, конструктора, условия или цикла
 *
 * Поэтому узел реализует одновременно
 * MemberDeclaration и BodyElement
 */
@Getter
@RequiredArgsConstructor
public final class VariableDeclaration extends Node implements MemberDeclaration, BodyElement {

    private final String name;

    /**
     * Инициализирующее выражение справа от двоеточия.
     *
     * Примеры возможных узлов:
     * var x : 42         -> IntegerLiteral
     * var x : 3.14       -> RealLiteral
     * var x : true       -> BooleanLiteral
     * var x : y          -> NameReference
     * var x : Integer(5) -> ConstructorInvocation
     * var x : a.Plus(b)  -> MethodCall
     * var x : point.x    -> FieldAccess
     * var x : this       -> ThisExpression
     */
    private final Expression initializer;

    /**
     * Координаты имени переменной
     */
    private final Span span;
}
