package com.innopolis.olang.parser.ast;

import com.innopolis.olang.lexer.Span;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

/**
 * Представляет объявление конструктора класса
 *
 * Пример:
 * this(start: Integer) is
 *     count := start
 * end
 *
 * parameters содержит ParameterDeclaration(start)
 * body содержит Assignment(count)
 *
 * Конструктор не имеет отдельного имени и возвращаемого типа
 * Для его объявления используется ключевое слово this
 *
 * Тело может содержать объявления локальных переменных
 * и любые реализации Statement
 */
@Getter
@RequiredArgsConstructor
public final class ConstructorDeclaration extends Node implements MemberDeclaration {

    /**
     * Список параметров конструктора
     * Пустой список означает отсутствие параметров
     */
    private final List<ParameterDeclaration> parameters;

    private final List<BodyElement> body;

    /**
     * Координаты ключевого слова this
     */
    private final Span span;
}
