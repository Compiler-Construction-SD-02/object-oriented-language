package com.innopolis.olang.codegen;

import com.innopolis.olang.parser.ast.Assignment;
import com.innopolis.olang.parser.ast.BodyElement;
import com.innopolis.olang.parser.ast.BooleanLiteral;
import com.innopolis.olang.parser.ast.ClassDeclaration;
import com.innopolis.olang.parser.ast.ConstructorDeclaration;
import com.innopolis.olang.parser.ast.ConstructorInvocation;
import com.innopolis.olang.parser.ast.Expression;
import com.innopolis.olang.parser.ast.ExpressionStatement;
import com.innopolis.olang.parser.ast.FieldAccess;
import com.innopolis.olang.parser.ast.IfStatement;
import com.innopolis.olang.parser.ast.IntegerLiteral;
import com.innopolis.olang.parser.ast.MemberDeclaration;
import com.innopolis.olang.parser.ast.MethodCall;
import com.innopolis.olang.parser.ast.MethodDeclaration;
import com.innopolis.olang.parser.ast.NameReference;
import com.innopolis.olang.parser.ast.ParameterDeclaration;
import com.innopolis.olang.parser.ast.Program;
import com.innopolis.olang.parser.ast.RealLiteral;
import com.innopolis.olang.parser.ast.ReturnStatement;
import com.innopolis.olang.parser.ast.ThisExpression;
import com.innopolis.olang.parser.ast.VariableDeclaration;
import com.innopolis.olang.parser.ast.WhileLoop;
import com.innopolis.olang.semantic.ClassSymbol;
import com.innopolis.olang.semantic.MethodSymbol;
import com.innopolis.olang.semantic.SemanticAnalyzer;
import com.innopolis.olang.semantic.SymbolTable;
import com.innopolis.olang.semantic.VariableSymbol;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Генератор кода: дерево программы на O превращается в текст для ассемблера Jasmin.
 *
 * Соответствия, по которым идёт перевод:
 *
 *   класс O -> класс JVM (встроенные - в классы olang.runtime)
 *   поле -> поле объекта
 *   метод -> метод, все параметры и результат - ссылки
 *   конструктор -> <init>, внутри super(), потом инициализаторы полей, потом тело
 *   выражение -> инструкции, кладущие ровно одно значение на стек
 *   присваивание -> вычислить значение, astore или putfield
 *   if / while -> метки, ifeq и goto
 *   точка входа Main -> статический main, который создаёт объект Main
 *
 * Значения в O - всегда объекты, примитивов в языке нет. Поэтому на стеке JVM
 * лежат только ссылки, и везде используются aload/astore/areturn.
 */
public final class JasminGenerator {

    private static final String BOOLEAN_CLASS = "olang/runtime/OBoolean";

    private final SemanticAnalyzer analyzer;

    private final SymbolTable symbols;

    private ClassSymbol currentClass;

    private ClassDeclaration currentDeclaration;

    /** Код текущего метода. Собирается отдельно, потому что .limit пишется перед кодом. */
    private StringBuilder code;

    /** Имя локальной переменной -> номер слота. Стек карт повторяет вложенность блоков. */
    private final Deque<Map<String, Integer>> slots = new ArrayDeque<>();

    private int nextSlot;

    private int labels;

    public JasminGenerator(SemanticAnalyzer analyzer) {
        this.analyzer = analyzer;
        this.symbols = analyzer.getSymbols();
    }

    /** Имя класса -> текст его файла .j. */
    public Map<String, String> generate(Program program) {
        Map<String, String> files = new LinkedHashMap<>();
        for (ClassDeclaration declaration : program.getClasses()) {
            files.put(declaration.getName(), generateClass(declaration));
        }
        return files;
    }

    // класс

    private String generateClass(ClassDeclaration declaration) {
        currentDeclaration = declaration;
        currentClass = symbols.find(declaration.getName());

        StringBuilder out = new StringBuilder();
        out.append(".source ").append(declaration.getName()).append(".o91\n");
        out.append(".class public ").append(jvm(currentClass)).append('\n');
        out.append(".super ").append(superName(currentClass)).append("\n\n");

        for (MemberDeclaration member : declaration.getMembers()) {
            if (member instanceof VariableDeclaration field) {
                out.append(".field public ").append(field.getName()).append(' ')
                        .append(descriptor(currentClass.findField(field.getName()).getType()))
                        .append('\n');
            }
        }
        out.append('\n');

        boolean hasParameterless = false;
        for (MemberDeclaration member : declaration.getMembers()) {
            if (member instanceof ConstructorDeclaration constructor) {
                hasParameterless |= constructor.getParameters().isEmpty();
                out.append(generateConstructor(constructor));
            }
        }
        if (!hasParameterless) {
            out.append(generateConstructor(null));
        }

        for (MemberDeclaration member : declaration.getMembers()) {
            if (member instanceof MethodDeclaration method && !method.isAbstract()) {
                out.append(generateMethod(method));
            }
        }

        if (declaration.getName().equals("Main")) {
            out.append(generateEntryPoint(declaration.getName()));
        }
        return out.toString();
    }

    private String superName(ClassSymbol symbol) {
        ClassSymbol base = symbol.getBase();
        return base == null ? "java/lang/Object" : jvm(base);
    }

    // конструктор

    /** constructor == null означает автоматический конструктор без параметров. */
    private String generateConstructor(ConstructorDeclaration constructor) {
        List<ParameterDeclaration> parameters =
                constructor == null ? List.of() : constructor.getParameters();
        MethodSymbol symbol = findConstructor(parameters);

        beginMethod(parameters);

        emit("aload_0");
        emit("invokespecial " + superName(currentClass) + "/<init>()V");
        int initializerDepth = emitFieldInitializers();

        if (constructor != null) {
            emitBody(constructor.getBody());
        }
        emit("return");

        return finishMethod("<init>" + parametersDescriptor(symbol) + "V",
                Math.max(initializerDepth, bodyDepth(constructor == null ? List.of() : constructor.getBody())));
    }

    /** Инициализаторы полей выполняются в каждом конструкторе, до его тела. */
    private int emitFieldInitializers() {
        int maxDepth = 0;
        for (MemberDeclaration member : currentDeclaration.getMembers()) {
            if (!(member instanceof VariableDeclaration field)) {
                continue;
            }
            emit("aload_0");
            maxDepth = Math.max(maxDepth, 1 + depth(field.getInitializer()));
            emitExpression(field.getInitializer());
            emit("putfield " + jvm(currentClass) + "/" + field.getName() + " "
                    + descriptor(currentClass.findField(field.getName()).getType()));
        }
        return maxDepth;
    }

    // метод

    private String generateMethod(MethodDeclaration method) {
        MethodSymbol symbol = findMethod(method);
        beginMethod(method.getParameters());
        emitBody(method.getBody());

        if (symbol.getReturnType() == null) {
            emit("return");
        } else {
            emit("aconst_null");
            emit("areturn");
        }

        return finishMethod(method.getName() + methodDescriptor(symbol), bodyDepth(method.getBody()));
    }

    private String generateEntryPoint(String className) {
        return ".method public static main([Ljava/lang/String;)V\n"
                + "    .limit stack 2\n"
                + "    .limit locals 1\n"
                + "    new " + className + "\n"
                + "    dup\n"
                + "    invokespecial " + className + "/<init>()V\n"
                + "    pop\n"
                + "    return\n"
                + ".end method\n\n";
    }

    private void beginMethod(List<ParameterDeclaration> parameters) {
        code = new StringBuilder();
        slots.clear();
        slots.push(new HashMap<>());
        nextSlot = 1;
        labels = 0;
        for (ParameterDeclaration parameter : parameters) {
            allocate(parameter.getName());
        }
    }

    private String finishMethod(String header, int maxDepth) {
        return ".method public " + header + '\n'
                + "    .limit stack " + Math.max(4, maxDepth + 2) + '\n'
                + "    .limit locals " + nextSlot + '\n'
                + code
                + ".end method\n\n";
    }

    // операторы

    private void emitBody(List<BodyElement> body) {
        slots.push(new HashMap<>());
        for (BodyElement element : body) {
            emitElement(element);
        }
        slots.pop();
    }

    private void emitElement(BodyElement element) {
        if (element instanceof VariableDeclaration declaration) {
            emitExpression(declaration.getInitializer());
            emit("astore " + allocate(declaration.getName()));
        } else if (element instanceof Assignment assignment) {
            emitAssignment(assignment);
        } else if (element instanceof ExpressionStatement statement) {
            emitExpression(statement.getExpression());
            if (analyzer.typeOfExpression(statement.getExpression()) != SymbolTable.VOID) {
                emit("pop");
            }
        } else if (element instanceof IfStatement statement) {
            emitIf(statement);
        } else if (element instanceof WhileLoop loop) {
            emitWhile(loop);
        } else if (element instanceof ReturnStatement statement) {
            if (statement.getValue() == null) {
                emit("return");
            } else {
                emitExpression(statement.getValue());
                emit("areturn");
            }
        }
    }

    private void emitAssignment(Assignment assignment) {
        Integer slot = findSlot(assignment.getTarget());
        if (slot != null) {
            emitExpression(assignment.getValue());
            emit("astore " + slot);
            return;
        }
        VariableSymbol field = currentClass.findField(assignment.getTarget());
        emit("aload_0");
        emitExpression(assignment.getValue());
        emit("putfield " + jvm(currentClass) + "/" + assignment.getTarget() + " "
                + descriptor(field.getType()));
    }

    private void emitIf(IfStatement statement) {
        String otherwise = nextLabel();
        String end = nextLabel();

        emitCondition(statement.getCondition());
        emit("ifeq " + otherwise);
        emitBody(statement.getThenBody());
        emit("goto " + end);
        label(otherwise);
        if (statement.getElseBody() != null) {
            emitBody(statement.getElseBody());
        }
        label(end);
    }

    private void emitWhile(WhileLoop loop) {
        String start = nextLabel();
        String end = nextLabel();

        label(start);
        emitCondition(loop.getCondition());
        emit("ifeq " + end);
        emitBody(loop.getBody());
        emit("goto " + start);
        label(end);
    }

    /** Условие в O - объект Boolean, а ifeq хочет обычный int, поэтому зовём value(). */
    private void emitCondition(Expression condition) {
        emitExpression(condition);
        emit("invokevirtual " + BOOLEAN_CLASS + "/value()Z");
    }

    // выражения

    /** Каждое выражение оставляет на стеке ровно одно значение. */
    private void emitExpression(Expression expression) {
        if (expression instanceof IntegerLiteral literal) {
            construct("olang/runtime/OInteger", "(I)V", () -> emit("ldc " + literal.getValue()));
        } else if (expression instanceof RealLiteral literal) {
            construct("olang/runtime/OReal", "(D)V", () -> emit("ldc2_w " + literal.getValue()));
        } else if (expression instanceof BooleanLiteral literal) {
            construct(BOOLEAN_CLASS, "(Z)V",
                    () -> emit(literal.isValue() ? "iconst_1" : "iconst_0"));
        } else if (expression instanceof ThisExpression) {
            emit("aload_0");
        } else if (expression instanceof NameReference reference) {
            emitName(reference.getName());
        } else if (expression instanceof FieldAccess access) {
            emitFieldAccess(access);
        } else if (expression instanceof ConstructorInvocation invocation) {
            emitConstructorInvocation(invocation);
        } else if (expression instanceof MethodCall call) {
            emitMethodCall(call);
        } else {
            throw new IllegalStateException("cannot generate code for " + expression);
        }
    }

    /** new X; dup; аргумент; invokespecial - шаблон создания объекта. */
    private void construct(String owner, String descriptor, Runnable argument) {
        emit("new " + owner);
        emit("dup");
        argument.run();
        emit("invokespecial " + owner + "/<init>" + descriptor);
    }

    private void emitName(String name) {
        Integer slot = findSlot(name);
        if (slot != null) {
            emit("aload " + slot);
            return;
        }
        VariableSymbol field = currentClass.findField(name);
        emit("aload_0");
        emit("getfield " + jvm(currentClass) + "/" + name + " " + descriptor(field.getType()));
    }

    private void emitFieldAccess(FieldAccess access) {
        ClassSymbol receiverType = analyzer.typeOfExpression(access.getReceiver());
        emitExpression(access.getReceiver());
        VariableSymbol field = receiverType.findField(access.getName());
        emit("getfield " + jvm(receiverType) + "/" + access.getName() + " "
                + descriptor(field.getType()));
    }

    private void emitConstructorInvocation(ConstructorInvocation invocation) {
        MethodSymbol resolved = analyzer.resolvedConstruction(invocation);
        if (resolved == null) {
            throw new IllegalStateException("unresolved: " + invocation.getClassName());
        }
        ClassSymbol target = symbols.find(invocation.getClassName());

        if (target != null) {
            String owner = jvm(target);
            emit("new " + owner);
            emit("dup");
            invocation.getArguments().forEach(this::emitExpression);
            emit("invokespecial " + owner + "/<init>" + parametersDescriptor(resolved) + "V");
            return;
        }

        emit("aload_0");
        invocation.getArguments().forEach(this::emitExpression);
        emit("invokevirtual " + jvm(resolved.getOwner()) + "/" + resolved.getName()
                + methodDescriptor(resolved));
    }

    private void emitMethodCall(MethodCall call) {
        MethodSymbol resolved = analyzer.resolvedCall(call);
        if (resolved == null) {
            throw new IllegalStateException("unresolved call: " + call.getMethodName());
        }
        emitExpression(call.getReceiver());
        call.getArguments().forEach(this::emitExpression);
        emit("invokevirtual " + jvm(resolved.getOwner()) + "/" + resolved.getName()
                + methodDescriptor(resolved));
    }

    // имена и дескрипторы

    /** Имя класса O в терминах JVM. Встроенные уезжают в пакет olang.runtime. */
    private String jvm(ClassSymbol symbol) {
        if (!symbol.isBuiltin()) {
            return symbol.getName();
        }
        String name = symbol.getName();
        if (name.equals("Class") || name.equals("AnyValue") || name.equals("AnyRef")) {
            return "java/lang/Object";
        }
        return "olang/runtime/O" + name;
    }

    /** Тип результата null означает "ничего", в дескрипторе это V. */
    private String descriptor(ClassSymbol symbol) {
        return symbol == null ? "V" : "L" + jvm(symbol) + ";";
    }

    private String parametersDescriptor(MethodSymbol method) {
        StringBuilder result = new StringBuilder("(");
        for (VariableSymbol parameter : method.getParameters()) {
            result.append(descriptor(parameter.getType()));
        }
        return result.append(')').toString();
    }

    private String methodDescriptor(MethodSymbol method) {
        return parametersDescriptor(method) + descriptor(method.getReturnType());
    }

    private MethodSymbol findMethod(MethodDeclaration declaration) {
        for (MethodSymbol candidate : currentClass.getMethods()) {
            if (candidate.getName().equals(declaration.getName())
                    && sameParameters(candidate, declaration.getParameters())) {
                return candidate;
            }
        }
        throw new IllegalStateException("no symbol for method " + declaration.getName());
    }

    private MethodSymbol findConstructor(List<ParameterDeclaration> parameters) {
        for (MethodSymbol candidate : currentClass.getConstructors()) {
            if (sameParameters(candidate, parameters)) {
                return candidate;
            }
        }
        throw new IllegalStateException("no symbol for a constructor of " + currentClass.getName());
    }

    private boolean sameParameters(MethodSymbol symbol, List<ParameterDeclaration> parameters) {
        if (symbol.getParameters().size() != parameters.size()) {
            return false;
        }
        for (int i = 0; i < parameters.size(); i++) {
            String declared = parameters.get(i).getTypeName();
            if (!symbol.getParameters().get(i).getType().getName().equals(declared)) {
                return false;
            }
        }
        return true;
    }

    // слоты, метки, печать

    private int allocate(String name) {
        int slot = nextSlot++;
        slots.peek().put(name, slot);
        return slot;
    }

    private Integer findSlot(String name) {
        for (Map<String, Integer> scope : slots) {
            Integer slot = scope.get(name);
            if (slot != null) {
                return slot;
            }
        }
        return null;
    }

    private String nextLabel() {
        return "L" + labels++;
    }

    private void label(String name) {
        code.append("  ").append(name).append(":\n");
    }

    private void emit(String instruction) {
        code.append("    ").append(instruction).append('\n');
    }

    private int bodyDepth(List<BodyElement> body) {
        int max = 0;
        for (BodyElement element : body) {
            max = Math.max(max, elementDepth(element));
        }
        return max;
    }

    private int elementDepth(BodyElement element) {
        if (element instanceof VariableDeclaration declaration) {
            return depth(declaration.getInitializer());
        }
        if (element instanceof Assignment assignment) {
            return depth(assignment.getValue()) + 1;
        }
        if (element instanceof ExpressionStatement statement) {
            return depth(statement.getExpression());
        }
        if (element instanceof ReturnStatement statement) {
            return statement.getValue() == null ? 0 : depth(statement.getValue());
        }
        if (element instanceof IfStatement statement) {
            int max = Math.max(depth(statement.getCondition()), bodyDepth(statement.getThenBody()));
            return statement.getElseBody() == null
                    ? max
                    : Math.max(max, bodyDepth(statement.getElseBody()));
        }
        if (element instanceof WhileLoop loop) {
            return Math.max(depth(loop.getCondition()), bodyDepth(loop.getBody()));
        }
        return 0;
    }

    private int depth(Expression expression) {
        if (expression instanceof IntegerLiteral || expression instanceof RealLiteral
                || expression instanceof BooleanLiteral) {
            return 3;
        }
        if (expression instanceof ThisExpression || expression instanceof NameReference) {
            return 2;
        }
        if (expression instanceof FieldAccess access) {
            return Math.max(2, depth(access.getReceiver()));
        }
        if (expression instanceof ConstructorInvocation invocation) {
            return 2 + argumentsDepth(invocation.getArguments());
        }
        if (expression instanceof MethodCall call) {
            return Math.max(depth(call.getReceiver()), 1 + argumentsDepth(call.getArguments()));
        }
        return 2;
    }

    private int argumentsDepth(List<Expression> arguments) {
        int max = 1;
        List<Expression> list = new ArrayList<>(arguments);
        for (int i = 0; i < list.size(); i++) {
            max = Math.max(max, i + depth(list.get(i)));
        }
        return max;
    }
}
