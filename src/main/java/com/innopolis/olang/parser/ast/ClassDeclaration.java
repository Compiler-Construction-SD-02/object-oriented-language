package com.innopolis.olang.parser.ast;

import com.innopolis.olang.lexer.Span;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

/**
 * Представляет объявление одного класса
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

    private final List<MemberDeclaration> members;

    /** Координаты имени класса */
    private final Span span;
}