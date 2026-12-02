package com.innopolis.olang;

import com.innopolis.olang.cli.ArgumentParser;
import com.innopolis.olang.cli.CompilerOptions;
import com.innopolis.olang.codegen.JasminGenerator;
import com.innopolis.olang.lexer.LexicalException;
import com.innopolis.olang.lexer.Lexer;
import com.innopolis.olang.lexer.Token;
import com.innopolis.olang.parser.AstPrinter;
import com.innopolis.olang.parser.Parser;
import com.innopolis.olang.parser.SyntaxException;
import com.innopolis.olang.parser.ast.Program;
import com.innopolis.olang.semantic.Optimizer;
import com.innopolis.olang.semantic.SemanticAnalyzer;
import com.innopolis.olang.semantic.SemanticError;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public final class Main {

    private static final Path OUTPUT = Path.of("out");

    public static void main(String[] args) {
        try {
            CompilerOptions options = ArgumentParser.parse(args);

            if (options.help()) {
                ArgumentParser.printUsage();
                return;
            }

            compile(options);

        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            ArgumentParser.printUsage();
            System.exit(1);

        } catch (IOException e) {
            System.err.println("I/O error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void compile(CompilerOptions options)
            throws IOException {

        Path file = options.sourceFile();
        String source = Files.readString(file);
        String name = file.getFileName().toString();

        try {
            // 1. Lexical analysis
            List<Token> tokens = new Lexer(source).tokenize();

            if (options.printTokens()) {
                printTokens(tokens);
            }

            // 2. Syntax analysis
            Program program = new Parser(tokens).parseProgram();

            if (options.printAst() || options.printDiff()) {
                printAst("Original AST", program);
            }

            // 3. Semantic analysis
            SemanticAnalyzer analyzer = new SemanticAnalyzer();

            if (report(name, analyzer.analyze(program))) {
                System.exit(1);
                return;
            }

            // 4. Optimization
            if (options.optimize()) {
                Optimizer optimizer = new Optimizer();
                program = optimizer.optimize(program);

                if (options.printDiff()) {
                    printAst("Optimized AST", program);
                    printOptimizations(optimizer);
                }

                // 5. Semantic analysis of the optimized AST
                analyzer = new SemanticAnalyzer();

                if (report(name, analyzer.analyze(program))) {
                    System.exit(1);
                    return;
                }
            }

            // 6. Code generation
            if (!options.checkOnly()) {
                generate(program, analyzer);
            } else {
                System.out.println(
                        "Semantic checks passed successfully."
                );
            }

        } catch (LexicalException | SyntaxException e) {
            System.err.println(name + ":" + e.getMessage());
            System.exit(1);
        }
    }

    private static void printTokens(List<Token> tokens) {
        System.out.println("-- Tokens --");

        for (Token token : tokens) {
            System.out.println(token);
        }

        System.out.println("Total tokens: " + tokens.size());
        System.out.println();
    }

    private static void printAst(String title, Program program) {
        System.out.println("-- " + title + " --");
        System.out.print(new AstPrinter().print(program));
        System.out.println();
    }

    private static void printOptimizations(Optimizer optimizer) {
        if (optimizer.getApplied().isEmpty()) {
            System.out.println("No optimizations applied.");
            return;
        }

        System.out.println("-- Optimizations applied --");

        for (String message : optimizer.getApplied()) {
            System.out.println("   " + message);
        }

        System.out.println();
    }

    private static void generate(
            Program program,
            SemanticAnalyzer analyzer
    ) throws IOException {

        Map<String, String> files =
                new JasminGenerator(analyzer).generate(program);

        Files.createDirectories(OUTPUT);

        for (Map.Entry<String, String> entry : files.entrySet()) {
            Path target = OUTPUT.resolve(entry.getKey() + ".j");

            Files.writeString(target, entry.getValue());

            System.out.println("Written " + target);
        }
    }

    private static boolean report(
            String name,
            List<SemanticError> errors
    ) {
        if (errors.isEmpty()) {
            return false;
        }

        for (SemanticError error : errors) {
            System.err.println(name + ":" + error);
        }

        System.err.println(errors.size() + " semantic error(s)");

        return true;
    }
}