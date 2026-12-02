package com.innopolis.olang.parser.ast;

import com.innopolis.olang.lexer.Span;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Имя, использованное как выражение: переменная, параметр или поле класса
 */
@Getter
@RequiredArgsConstructor
public final class NameReference extends Node implements Expression {

    private final String name;

    private final Span span;
}
