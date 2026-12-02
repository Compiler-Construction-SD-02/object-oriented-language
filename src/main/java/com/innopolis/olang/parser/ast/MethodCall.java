package com.innopolis.olang.parser.ast;

import com.innopolis.olang.lexer.Span;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

/**
 * Представляет вызов метода объекта через точку
 *
 * Пример: a.Plus(b)
 *
 * receiver = NameReference("a")
 * methodName = "Plus"
 * arguments = список с NameReference("b")
 *
 * Receiver и аргументы могут быть любыми выражениями.
 *
 * Цепочка вызовов a.Plus(b).Mult(c) представляется вложенными узлами MethodCall:
 *
 * MethodCall(Mult)
 * ├── receiver: MethodCall(Plus)
 * │   ├── receiver: NameReference(a)
 * │   └── arguments: NameReference(b)
 * └── arguments: NameReference(c)
 *
 * Результат предыдущего вызова используется как объект, у которого вызывается следующий метод
 * Поиск метода и проверка типов аргументов выполняются на этапе семантического анализа.
 */
@Getter
@RequiredArgsConstructor
public final class MethodCall extends Node implements Expression {

    /**
     * Объект, у которого зовём метод
     */
    private final Expression receiver;

    private final String methodName;

    /**
     * Список выражений, переданных в качестве аргументов
     *
     * Например, в a.Plus(b.Mult(2)) аргументом является другой узел MethodCall
     *
     * Список может быть пустым: a.Print()
     */
    private final List<Expression> arguments;

    /** Координаты имени метода. */
    private final Span span;
}
