package com.innopolis.olang.parser.ast;

import com.innopolis.olang.lexer.Span;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

/**
 * Представляет объявление одного класса.
 *
 * Пример:
 * class Counter extends Base is
 *     var count : 0
 *     method Get : Integer => count
 * end
 *
 * name = "Counter"
 * baseName = "Base"
 *
 * Список members содержит:
 * VariableDeclaration(count),
 * MethodDeclaration(Get)
 *
 * Возможные элементы members:
 * VariableDeclaration, MethodDeclaration,
 * ConstructorDeclaration.
 *
 * Существование родительского класса проверяется на этапе семантического анализа
 */
@Getter
@RequiredArgsConstructor
public final class ClassDeclaration extends Node {

    private final String name;

    /**
     * Имя родителя
     * null, если extends не написан
     */
    private final String baseName;

    /**
     * Список объявлений полей, методов и конструкторов класса
     * Может быть пустым
     */
    private final List<MemberDeclaration> members;

    /**
     * Координаты имени класса
     */
    private final Span span;
}