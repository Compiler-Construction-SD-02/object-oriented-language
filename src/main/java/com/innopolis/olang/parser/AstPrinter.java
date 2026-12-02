package com.innopolis.olang.parser;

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

import java.util.List;
import java.util.stream.Collectors;

/**
 * Формирует текстовое представление AST с помощью отступов
 *
 * Получает уже построенное дерево и рекурсивно обходит его
 * в глубину (Depth-First Search)
 *
 * Каждый узел печатается в соответствии с его типом
 * Дочерние узлы обычно печатаются с увеличенным отступом,
 * благодаря чему видна вложенность конструкций.
 *
 * Используется при запуске компилятора с флагами --ast и --diff
 *
 * Не изменяет AST и не выполняет семантических проверок
 */
public final class AstPrinter {

    /**
     * Буфер, в котором постепенно формируется
     * текстовое представление дерева
     */
    private final StringBuilder out = new StringBuilder();

    /**
     * Точка входа для печати AST
     *
     * Получает корневой узел Program, перебирает все объявления классов и запускает рекурсивный обход каждого из них
     *
     * Сам узел Program не печатается
     * Каждый ClassDeclaration печатается с глубиной 0
     *
     * @param program корневой узел AST
     * @return текстовое представление программы
     */
    public String print(Program program) {
        out.setLength(0);

        for (ClassDeclaration declaration : program.getClasses()) {
            printNode(declaration, 0);
        }
        return out.toString();
    }

    /**
     * Рекурсивно печатает узел AST и его дочерние узлы
     *
     * Использует pattern matching for switch, чтобы определить конкретный тип узла и выбрать способ его печати
     *
     * Например:
     * VariableDeclaration печатает имя переменной, а затем её инициализирующее выражение
     *
     * MethodCall печатает имя метода, receiver и аргументы
     *
     * IntegerLiteral печатает числовое значение и не требует дальнейшего рекурсивного обхода
     *
     * Дочерние узлы обычно передаются в printNode с глубиной depth + 1
     *
     * Параметр имеет тип Object, поскольку интерфейсы Expression,
     * Statement, BodyElement и MemberDeclaration не наследуются
     * от Node напрямую, хотя все их конкретные реализации являются наследниками Node
     *
     * @param node текущий узел AST
     * @param depth уровень вложенности при печати
     */
    private void printNode(Object node, int depth) {
        switch (node) {
            case ClassDeclaration declaration -> {
                write(depth, "class " + declaration.getName()
                        + (declaration.getBaseName() == null ? "" : " extends " + declaration.getBaseName()));
                for (MemberDeclaration member : declaration.getMembers()) {
                    printNode(member, depth + 1);
                }
            }
            case VariableDeclaration declaration -> {
                write(depth, "var " + declaration.getName());
                printNode(declaration.getInitializer(), depth + 1);
            }
            case MethodDeclaration declaration -> {
                write(depth, "method " + declaration.getName()
                        + parameters(declaration.getParameters())
                        + (declaration.getReturnTypeName() == null ? "" : " : " + declaration.getReturnTypeName())
                        + (declaration.isAbstract() ? "   (no body)" : ""));
                if (!declaration.isAbstract()) {
                    printBody(declaration.getBody(), depth + 1);
                }
            }
            case ConstructorDeclaration declaration -> {
                write(depth, "this" + parameters(declaration.getParameters()));
                printBody(declaration.getBody(), depth + 1);
            }
            case Assignment assignment -> {
                write(depth, assignment.getTarget() + " :=");
                printNode(assignment.getValue(), depth + 1);
            }
            case WhileLoop loop -> {
                write(depth, "while");
                printNode(loop.getCondition(), depth + 1);
                write(depth, "loop");
                printBody(loop.getBody(), depth + 1);
            }
            case IfStatement statement -> {
                write(depth, "if");
                printNode(statement.getCondition(), depth + 1);
                write(depth, "then");
                printBody(statement.getThenBody(), depth + 1);
                if (statement.getElseBody() != null) {
                    write(depth, "else");
                    printBody(statement.getElseBody(), depth + 1);
                }
            }
            case ReturnStatement statement -> {
                write(depth, "return");
                if (statement.getValue() != null) {
                    printNode(statement.getValue(), depth + 1);
                }
            }
            case ExpressionStatement statement -> printNode(statement.getExpression(), depth);
            case IntegerLiteral literal -> write(depth, "int " + literal.getValue());
            case RealLiteral literal -> write(depth, "real " + literal.getValue());
            case BooleanLiteral literal -> write(depth, "bool " + literal.isValue());
            case ThisExpression ignored -> write(depth, "this");
            case NameReference reference -> write(depth, "name " + reference.getName());
            case ConstructorInvocation invocation -> {
                write(depth, "new " + invocation.getClassName());
                for (Expression argument : invocation.getArguments()) {
                    printNode(argument, depth + 1);
                }
            }
            case MethodCall call -> {
                write(depth, "call " + call.getMethodName());
                printNode(call.getReceiver(), depth + 1);
                for (Expression argument : call.getArguments()) {
                    printNode(argument, depth + 1);
                }
            }
            case FieldAccess access -> {
                write(depth, "field " + access.getName());
                printNode(access.getReceiver(), depth + 1);
            }
            default -> write(depth, "? " + node.getClass().getSimpleName());
        }
    }

    /**
     * Печатает последовательность элементов тела метода,
     * конструктора, условного оператора или цикла
     *
     * BodyElement может быть представлен следующими узлами:
     * VariableDeclaration, Assignment, IfStatement,
     * WhileLoop, ReturnStatement, ExpressionStatement
     *
     * Все элементы одного тела печатаются на одинаковой глубине
     * Необходимый отступ уже определяется вызывающим методом
     *
     * @param body список элементов тела
     * @param depth уровень вложенности при печати
     */
    private void printBody(List<BodyElement> body, int depth) {
        for (BodyElement element : body) {
            printNode(element, depth);
        }
    }

    /**
     * Преобразует список параметров метода или конструктора
     * в строку для отображения в AST
     *
     * Каждый ParameterDeclaration преобразуется в строку,
     * содержащую имя и тип параметра
     *
     * Полученные строки объединяются через запятую
     * и заключаются в круглые скобки
     *
     * Примеры результата:
     * (a: Integer, b: Real)
     * (start: Integer)
     * ()
     *
     * Если список параметров пустой, возвращается "()"
     *
     * @param parameters список объявлений параметров
     * @return отформатированная строка параметров
     */
    private String parameters(List<ParameterDeclaration> parameters) {
        return parameters.stream()
                .map(parameter -> parameter.getName() + ": " + parameter.getTypeName())
                .collect(Collectors.joining(", ", "(", ")"));
    }

    /**
     * Добавляет одну строку в текстовое представление AST
     * Перед текстом добавляются отступы: два пробела на каждый уровень вложенности
     * После текста добавляется символ перевода строки
     *
     * Например, последовательность вызовов:
     * write(0, "class A");
     * write(1, "var x");
     * write(2, "int 42");
     *
     * Формирует следующий результат:
     * class A
     *   var x
     *     int 42
     *
     * @param depth уровень вложенности (количество пар пробелов)
     * @param text текст, который необходимо добавить
     */
    private void write(int depth, String text) {
        out.append("  ".repeat(depth)).append(text).append('\n');
    }
}
