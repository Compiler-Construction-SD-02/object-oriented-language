package com.innopolis.olang.parser.ast;

import com.innopolis.olang.lexer.Span;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Представляет ссылку на текущий объект
 *
 * Примеры:
 * var x : this
 * this.count
 * this.Get()
 *
 * Может использоваться как самостоятельное выражение или как receiver в FieldAccess и MethodCall
 *
 * Хранит только координаты, поскольку текущий объект
 * определяется контекстом использования
 *
 * Не следует путать с ConstructorDeclaration,
 * который представляет объявление конструктора через this
 */
@Getter
@RequiredArgsConstructor
public final class ThisExpression extends Node implements Expression {

    private final Span span;
}
