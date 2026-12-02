package com.innopolis.olang.parser.ast;

import com.innopolis.olang.lexer.Span;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Представляет объявление одного параметра метода или конструктора
 *
 * Пример:
 * method Add(a: Integer, b: Integer) : Integer
 *
 * Для каждого параметра создаётся отдельный узел:
 * ParameterDeclaration(name = "a", typeName = "Integer")
 * ParameterDeclaration(name = "b", typeName = "Integer")
 *
 * В отличие от VariableDeclaration, тип параметра
 * указывается явно, а инициализирующее выражение отсутствует
 *
 * Существование указанного типа проверяется на этапе семантического анализа
 */
@Getter
@RequiredArgsConstructor
public final class ParameterDeclaration extends Node {

    private final String name;

    /**
     * Имя класса-типа параметра
     */
    private final String typeName;

    /**
     * Координаты имени параметра
     */
    private final Span span;
}
