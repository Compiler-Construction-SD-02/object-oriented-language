package com.innopolis.olang.cli;

import java.nio.file.Path;

public record CompilerOptions(
        Path sourceFile,
        boolean printTokens,
        boolean printAst,
        boolean printDiff,
        boolean optimize,
        boolean checkOnly,
        boolean help
) {
}