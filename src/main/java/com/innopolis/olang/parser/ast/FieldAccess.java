package com.innopolis.olang.parser.ast;

import com.innopolis.olang.lexer.Span;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Представляет обращение к полю объекта через точку
 *
 * Пример: point.x
 *
 * receiver = NameReference("point")
 * name = "x"
 *
 * Слева от точки может находиться любое выражение
 *
 * Примеры receiver:
 * point.x           -> NameReference
 * this.x            -> ThisExpression
 * GetPoint().x      -> ConstructorInvocation
 * obj.GetPoint().x  -> MethodCall
 * container.point.x -> FieldAccess
 *
 * Существование поля и его доступность проверяются
 * на этапе семантического анализа
 */
@Getter
@RequiredArgsConstructor
public final class FieldAccess extends Node implements Expression {

    /**
     * Выражение, результатом которого является объект, к полю которого мы обращаемся
     */
    private final Expression receiver;

    private final String name;

    /**
     * Координаты имени после точки
     */
    private final Span span;
}
