package com.innopolis.olang.parser.ast;

import com.innopolis.olang.lexer.Span;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Представляет ключевое слово this в роли выражения, то есть ссылку на текущий объект
 *
 * например, var x : this
 */
@Getter
@RequiredArgsConstructor
public final class ThisExpression extends Node implements Expression {

    private final Span span;
}
