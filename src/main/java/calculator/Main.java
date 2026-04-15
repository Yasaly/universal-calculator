package calculator;

import calculator.model.control.NumberMode;
import calculator.model.control.TClipboardCommand;
import calculator.model.control.TCtrl;
import calculator.model.control.TCtrlState;
import calculator.model.editor.TAEditor;
import calculator.model.editor.TComplexEditor;
import calculator.model.editor.TFractionEditor;
import calculator.model.editor.TPNumberEditor;
import calculator.model.memory.TMemory;
import calculator.model.memory.TMemoryCommand;
import calculator.model.memory.TMemoryState;
import calculator.model.number.TANumber;
import calculator.model.number.TComp;
import calculator.model.number.TFrac;
import calculator.model.number.TPNumber;
import calculator.model.processor.TFunction;
import calculator.model.processor.TOperation;
import calculator.model.processor.TProc;

public class Main {
    private static int total = 0;
    private static int passed = 0;

    private static void section(String title) {
        System.out.println();
        System.out.println("===== " + title + " =====");
    }

    private static void ok(String name, String details) {
        total++;
        passed++;
        System.out.println(name + ": OK | " + details);
    }

    private static void fail(String name, String details) {
        total++;
        System.out.println(name + ": FAIL | " + details);
    }

    private static void test(String name, String got, String expected) {
        if (expected.equals(got)) {
            ok(name, "got = " + got);
        } else {
            fail(name, "got = " + got + " | expected = " + expected);
        }
    }

    private static void test(String name, boolean got, boolean expected) {
        if (got == expected) {
            ok(name, "got = " + got);
        } else {
            fail(name, "got = " + got + " | expected = " + expected);
        }
    }

    private static void test(String name, int got, int expected) {
        if (got == expected) {
            ok(name, "got = " + got);
        } else {
            fail(name, "got = " + got + " | expected = " + expected);
        }
    }

    private static void test(String name, TMemoryState got, TMemoryState expected) {
        if (got == expected) {
            ok(name, "got = " + got);
        } else {
            fail(name, "got = " + got + " | expected = " + expected);
        }
    }

    private static void test(String name, TOperation got, TOperation expected) {
        if (got == expected) {
            ok(name, "got = " + got);
        } else {
            fail(name, "got = " + got + " | expected = " + expected);
        }
    }

    private static void test(String name, TCtrlState got, TCtrlState expected) {
        if (got == expected) {
            ok(name, "got = " + got);
        } else {
            fail(name, "got = " + got + " | expected = " + expected);
        }
    }

    private static void test(String name, NumberMode got, NumberMode expected) {
        if (got == expected) {
            ok(name, "got = " + got);
        } else {
            fail(name, "got = " + got + " | expected = " + expected);
        }
    }

    private static void testNumber(String name, TANumber got, TANumber expected) {
        if (got.sameValue(expected)) {
            ok(name, "got = " + got.getNumberString());
        } else {
            fail(name, "got = " + got.getNumberString() + " | expected = " + expected.getNumberString());
        }
    }

    private static void testThrows(String name, Runnable action) {
        try {
            action.run();
            fail(name, "exception expected");
        } catch (Exception e) {
            ok(name, e.getClass().getSimpleName() + " | " + e.getMessage());
        }
    }

    private static void digit(TCtrl ctrl, int digit) {
        if (digit == 0) {
            ctrl.executeEditorCommand(TAEditor.CMD_ADD_ZERO);
        } else {
            ctrl.executeEditorCommand(digit);
        }
    }

    private static void typePNumber(TCtrl ctrl, String value) {
        for (int i = 0; i < value.length(); i++) {
            char ch = Character.toUpperCase(value.charAt(i));
            if (Character.isWhitespace(ch)) {
                continue;
            }
            if (ch >= '1' && ch <= '9') {
                digit(ctrl, ch - '0');
            } else if (ch == '0') {
                digit(ctrl, 0);
            } else if (ch >= 'A' && ch <= 'F') {
                digit(ctrl, 10 + ch - 'A');
            } else if (ch == ',' || ch == '.') {
                ctrl.executeEditorCommand(TAEditor.CMD_ADD_PRIMARY_SEPARATOR);
            } else if (ch == '-') {
                ctrl.executeEditorCommand(TAEditor.CMD_TOGGLE_SIGN);
            } else {
                throw new IllegalArgumentException("Unsupported p-number char: " + ch);
            }
        }
    }

    private static void typeFraction(TCtrl ctrl, String value) {
        for (int i = 0; i < value.length(); i++) {
            char ch = Character.toUpperCase(value.charAt(i));
            if (Character.isWhitespace(ch)) {
                continue;
            }
            if (ch >= '1' && ch <= '9') {
                digit(ctrl, ch - '0');
            } else if (ch == '0') {
                digit(ctrl, 0);
            } else if (ch >= 'A' && ch <= 'F') {
                digit(ctrl, 10 + ch - 'A');
            } else if (ch == '/') {
                ctrl.executeEditorCommand(TAEditor.CMD_ADD_PRIMARY_SEPARATOR);
            } else if (ch == '-') {
                ctrl.executeEditorCommand(TAEditor.CMD_TOGGLE_SIGN);
            } else {
                throw new IllegalArgumentException("Unsupported fraction char: " + ch);
            }
        }
    }

    private static void typeComplex(TCtrl ctrl, String real, String imag) {
        typePNumber(ctrl, real);
        ctrl.executeEditorCommand(TAEditor.CMD_ADD_SECONDARY_SEPARATOR);
        typePNumber(ctrl, imag);
    }

    private static void runTPNumberTests() {
        section("LAB 1A: TPNumber");

        TPNumber a = new TPNumber("10,1", 2, 3);
        TPNumber b = new TPNumber("1,1", 2, 3);
        test("Binary string a", a.getNumberString(), "10,100");
        test("Binary string b", b.getNumberString(), "1,100");
        test("Add", a.add(b).getNumberString(), "100,000");
        test("Sub", a.sub(b).getNumberString(), "1,000");
        test("Mul", a.mul(b).getNumberString(), "11,110");
        test("Div", a.div(b).getNumberString(), "1,101");

        TPNumber hex = new TPNumber("2A,4", 16, 2);
        test("Hex string", hex.getNumberString(), "2A,40");

        TPNumber decimal = new TPNumber(10.75, 10, 2);
        test("Decimal string", decimal.getNumberString(), "10,75");

        TPNumber five = new TPNumber("5", 10, 2);
        test("Sqr", five.sqr().getNumberString(), "25,00");
        test("Rev", five.rev().getNumberString(), "0,20");

        TPNumber changeBase = new TPNumber("15,5", 10, 1);
        test("withBase(2)", changeBase.withBase(2).getNumberString(), "1111,1");

        TPNumber precisionZero = new TPNumber("A", 16, 0);
        test("Precision zero", precisionZero.getNumberString(), "A");

        TPNumber setter = new TPNumber("0", 10, 2);
        setter.setNumberString("15,25");
        test("setNumberString", setter.getNumberString(), "15,25");

        test("sameValue true", new TPNumber("1,50", 10, 2).sameValue(new TPNumber("1,5", 10, 3)), true);
        test("sameValue false", new TPNumber("1,50", 10, 2).sameValue(new TPNumber("1,6", 10, 1)), false);
        test("isZero true", new TPNumber("0", 10, 2).isZero(), true);
        test("isZero false", new TPNumber("0,01", 10, 2).isZero(), false);
        test("getBase", new TPNumber("1", 16, 2).getBase(), 16);
        test("getPrecision", new TPNumber("1", 16, 2).getPrecision(), 2);

        testThrows("Division by zero", () -> new TPNumber("10", 10, 2).div(new TPNumber("0", 10, 2)));
        testThrows("Reverse zero", () -> new TPNumber("0", 10, 2).rev());
        testThrows("Invalid base low", () -> new TPNumber("10", 1, 2));
        testThrows("Invalid base high", () -> new TPNumber("10", 17, 2));
        testThrows("Invalid precision", () -> new TPNumber("10", 10, -1));
        testThrows("Invalid digit for base", () -> new TPNumber("2", 2, 2));
    }

    private static void runTFracTests() {
        section("LAB 1B: TFrac");

        TFrac a = new TFrac("1/2", 10);
        TFrac b = new TFrac("1/3", 10);
        test("Reduce on create", new TFrac("2/4", 10).getNumberString(), "1/2");
        test("Sign normalization", new TFrac("1/-2", 10).getNumberString(), "-1/2");
        test("Double negative normalization", new TFrac("-1/-2", 10).getNumberString(), "1/2");
        test("Add", a.add(b).getNumberString(), "5/6");
        test("Sub", new TFrac("3/4", 10).sub(new TFrac("1/4", 10)).getNumberString(), "1/2");
        test("Mul", new TFrac("2/3", 10).mul(new TFrac("3/5", 10)).getNumberString(), "2/5");
        test("Div", new TFrac("1/2", 10).div(new TFrac("3/4", 10)).getNumberString(), "2/3");
        test("Rev", new TFrac("2/3", 10).rev().getNumberString(), "3/2");
        test("Sqr", new TFrac("2/3", 10).sqr().getNumberString(), "4/9");
        test("Hex fraction parse", new TFrac("A/10", 16).getNumberString(), "5/8");
        test("withBase(2)", new TFrac("15/16", 10).withBase(2).getNumberString(), "1111/10000");
        test("sameValue true", new TFrac("2/4", 10).sameValue(new TFrac("1/2", 10)), true);
        test("sameValue false", new TFrac("1/2", 10).sameValue(new TFrac("2/3", 10)), false);
        test("isZero true", new TFrac("0/7", 10).isZero(), true);
        test("isZero false", new TFrac("1/7", 10).isZero(), false);
        test("createZeroLike", a.createZeroLike().getNumberString(), "0/1");

        TFrac setter = new TFrac("1/2", 10);
        setter.setNumberString("6/8");
        test("setNumberString", setter.getNumberString(), "3/4");

        testThrows("Zero denominator on create", () -> new TFrac("1/0", 10));
        testThrows("Division by zero fraction", () -> new TFrac("1/2", 10).div(new TFrac("0/1", 10)));
        testThrows("Reverse zero fraction", () -> new TFrac("0/1", 10).rev());
        testThrows("Invalid digit in fraction", () -> new TFrac("2/1", 2));
    }

    private static void runTCompTests() {
        section("LAB 1C: TComp");

        TComp a = new TComp("1 i* 2", 10, 2);
        TComp b = new TComp("3 i* 4", 10, 2);
        test("Complex parse from plain real", new TComp("5", 10, 2).getNumberString(), "5,00 i* 0,00");
        test("Complex parse with explicit minus", new TComp("2 - i* 3", 10, 2).getNumberString(), "2,00 i* -3,00");
        testNumber("Complex add", a.add(b), new TComp("4 i* 6", 10, 2));
        testNumber("Complex sub", a.sub(b), new TComp("-2 i* -2", 10, 2));
        testNumber("Complex mul", a.mul(b), new TComp("-5 i* 10", 10, 2));
        testNumber("Complex div", new TComp("1 i* 2", 10, 2).div(new TComp("3 i* 4", 10, 2)), new TComp("0,44 i* 0,08", 10, 2));
        test("Complex rev", new TComp("2 i* 3", 10, 2).rev().getNumberString(), "0,15 i* -0,23");
        testNumber("Complex sqr", new TComp("1 i* 1", 10, 2).sqr(), new TComp("0 i* 2", 10, 2));
        test("Complex isZero true", new TComp("0 i* 0", 10, 2).isZero(), true);
        test("Complex isZero false", new TComp("0 i* 1", 10, 2).isZero(), false);
        test("Complex sameValue true", new TComp("2 i* 3", 10, 2).sameValue(new TComp("2,00 i* 3,00", 10, 2)), true);
        test("Complex sameValue false", new TComp("2 i* 3", 10, 2).sameValue(new TComp("2 i* 4", 10, 2)), false);
        test("Complex getBase", new TComp("2 i* 3", 16, 4).getBase(), 16);
        test("Complex getPrecision", new TComp("2 i* 3", 16, 4).getPrecision(), 4);
        test("Complex withBase(2)", new TComp("A i* 5", 16, 0).withBase(2).getNumberString(), "1010 i* 101");

        TComp setter = new TComp("0 i* 0", 10, 2);
        setter.setNumberString("7 i* 8");
        test("Complex setNumberString", setter.getNumberString(), "7,00 i* 8,00");
        test("Complex createZeroLike", setter.createZeroLike().getNumberString(), "0,00 i* 0,00");

        testThrows("Complex div zero", () -> new TComp("1 i* 1", 10, 2).div(new TComp("0 i* 0", 10, 2)));
        testThrows("Complex rev zero", () -> new TComp("0 i* 0", 10, 2).rev());
        testThrows("Complex wrong type", () -> new TComp("1 i* 1", 10, 2).add(new TPNumber("1", 10, 2)));
    }

    private static void runPNumberEditorTests() {
        section("LAB 2A: TPNumberEditor");

        TPNumberEditor ed = new TPNumberEditor();
        test("Initial zero", ed.getText(), "0");
        test("Initial isZero", ed.isZero(), true);

        ed.addDigit(5);
        test("Add digit 5", ed.getText(), "5");
        ed.addZero();
        test("Add zero", ed.getText(), "50");
        ed.addPrimarySeparator();
        test("Add separator", ed.getText(), "50,");
        ed.addDigit(10);
        test("Add digit A", ed.getText(), "50,A");
        ed.addSign();
        test("Toggle sign", ed.getText(), "-50,A");
        ed.addSign();
        test("Toggle sign back", ed.getText(), "50,A");
        ed.backspace();
        test("Backspace A", ed.getText(), "50,");
        ed.backspace();
        test("Backspace separator", ed.getText(), "50");
        ed.clear();
        test("Clear", ed.getText(), "0");
        test("isZero after clear", ed.isZero(), true);

        TPNumberEditor ed2 = new TPNumberEditor();
        ed2.edit(1);
        ed2.edit(2);
        ed2.edit(TAEditor.CMD_ADD_PRIMARY_SEPARATOR);
        ed2.edit(15);
        test("edit sequence 12,F", ed2.getText(), "12,F");

        TPNumberEditor ed3 = new TPNumberEditor();
        ed3.setText("000A");
        test("Normalize leading zeros", ed3.getText(), "A");

        TPNumberEditor ed4 = new TPNumberEditor();
        ed4.setText(",5");
        test("Normalize leading separator", ed4.getText(), "0,5");

        TPNumberEditor ed5 = new TPNumberEditor();
        ed5.setText("-0");
        test("Normalize -0", ed5.getText(), "0");

        TPNumberEditor ed6 = new TPNumberEditor();
        ed6.addDigit(1);
        ed6.addPrimarySeparator();
        ed6.addPrimarySeparator();
        test("Only one separator", ed6.getText(), "1,");

        TPNumberEditor ed7 = new TPNumberEditor();
        ed7.addSign();
        test("Sign ignored for zero", ed7.getText(), "0");

        TPNumberEditor ed8 = new TPNumberEditor();
        ed8.addDigit(15);
        test("Hex digit F", ed8.getText(), "F");
        test("Primary separator label", ed8.getPrimarySeparatorLabel(), ",");
        test("Secondary separator label", ed8.getSecondarySeparatorLabel(), "");

        testThrows("Unknown editor command", () -> ed8.edit(-100));
        testThrows("Invalid digit", () -> ed8.addDigit(16));
    }

    private static void runFractionEditorTests() {
        section("LAB 2B: TFractionEditor");

        TFractionEditor ed = new TFractionEditor();
        test("Initial zero", ed.getText(), "0");
        test("Initial isZero", ed.isZero(), true);

        ed.addDigit(1);
        ed.addPrimarySeparator();
        ed.addDigit(2);
        test("Input 1/2", ed.getText(), "1/2");
        ed.addSign();
        test("Toggle sign", ed.getText(), "-1/2");
        ed.addSign();
        test("Toggle sign back", ed.getText(), "1/2");
        ed.backspace();
        test("Backspace denominator", ed.getText(), "1/");
        ed.backspace();
        test("Backspace separator", ed.getText(), "1");
        ed.clear();
        test("Clear", ed.getText(), "0");

        TFractionEditor ed2 = new TFractionEditor();
        ed2.setText("000A/000F");
        test("Normalize leading zeros", ed2.getText(), "A/F");

        TFractionEditor ed3 = new TFractionEditor();
        ed3.setText("-0/15");
        test("Normalize negative zero fraction", ed3.getText(), "-0/15");
        test("isZero on zero numerator", ed3.isZero(), true);

        TFractionEditor ed4 = new TFractionEditor();
        ed4.addDigit(1);
        ed4.addPrimarySeparator();
        ed4.addPrimarySeparator();
        test("Only one slash", ed4.getText(), "1/");

        TFractionEditor ed5 = new TFractionEditor();
        ed5.edit(10);
        ed5.edit(TAEditor.CMD_ADD_PRIMARY_SEPARATOR);
        ed5.edit(15);
        test("Edit sequence A/F", ed5.getText(), "A/F");
        test("Primary separator label", ed5.getPrimarySeparatorLabel(), "/");
        test("Secondary separator label", ed5.getSecondarySeparatorLabel(), "");

        testThrows("Unknown fraction editor command", () -> ed5.edit(-100));
        testThrows("Invalid digit fraction editor", () -> ed5.addDigit(16));
    }

    private static void runComplexEditorTests() {
        section("LAB 2C: TComplexEditor");

        TComplexEditor ed = new TComplexEditor();
        test("Initial zero", ed.getText(), "0");
        test("Initial isZero", ed.isZero(), true);

        ed.addDigit(2);
        ed.addSecondarySeparator();
        ed.addDigit(3);
        test("Input 2 i* 3", ed.getText(), "2 i* 3");

        ed.addSign();
        test("Toggle imag sign", ed.getText(), "2 i* -3");

        ed.backspace();
        test("Backspace imaginary digit", ed.getText(), "2 i* 0");
        ed.backspace();
        test("Backspace removes separator", ed.getText(), "2");

        ed.addPrimarySeparator();
        ed.addDigit(5);
        test("Decimal real part", ed.getText(), "2,5");

        ed.addSecondarySeparator();
        ed.addPrimarySeparator();
        ed.addDigit(7);
        test("Decimal imaginary part", ed.getText(), "2,5 i* 0,7");

        ed.clear();
        test("Clear", ed.getText(), "0");
        test("isZero after clear", ed.isZero(), true);

        ed.setText("2 - i* 3");
        test("setText with minus format", ed.getText(), "2 i* -3");
        test("Primary separator label", ed.getPrimarySeparatorLabel(), ",");
        test("Secondary separator label", ed.getSecondarySeparatorLabel(), "i*");

        testThrows("Unknown complex editor command", () -> ed.edit(-100));
    }

    private static void runMemoryTests() {
        section("LAB 3: TMemory");

        TMemory memP = new TMemory(new TPNumber("0", 10, 2));
        test("Initial state p-number", memP.getState(), TMemoryState.OFF);
        test("Initial state string p-number", memP.getStateString(), "Off");
        test("Initial value p-number", memP.get().getNumberString(), "0,00");

        memP.store(new TPNumber("5", 10, 2));
        test("State after store", memP.getState(), TMemoryState.ON);
        test("Value after store", memP.get().getNumberString(), "5,00");

        TANumber fromMemory = memP.get();
        fromMemory.setNumberString("7");
        test("Copy from memory changed independently", fromMemory.getNumberString(), "7,00");
        test("Memory unchanged after external change", memP.get().getNumberString(), "5,00");

        memP.add(new TPNumber("2,5", 10, 2));
        test("Value after add", memP.get().getNumberString(), "7,50");
        memP.clear();
        test("State after clear", memP.getState(), TMemoryState.OFF);
        test("Value after clear", memP.get().getNumberString(), "0,00");

        TMemory memF = new TMemory(new TFrac("0/1", 10));
        memF.store(new TFrac("1/2", 10));
        memF.add(new TFrac("1/3", 10));
        test("Fraction memory add", memF.get().getNumberString(), "5/6");

        TMemory memC = new TMemory(new TComp("0 i* 0", 10, 2));
        memC.store(new TComp("1 i* 2", 10, 2));
        memC.add(new TComp("3 i* 4", 10, 2));
        test("Complex memory add", memC.get().getNumberString(), "4,00 i* 6,00");

        testThrows("Store null", () -> memP.store(null));
        testThrows("Add null", () -> memP.add(null));
        testThrows("Construct memory with null", () -> new TMemory(null));
    }

    private static void runProcessorTests() {
        section("LAB 4: TProc");

        TProc proc = new TProc(new TPNumber("0", 10, 2));
        test("Initial left operand", proc.readLeftOperand().getNumberString(), "0,00");
        test("Initial right operand", proc.readRightOperand().getNumberString(), "0,00");
        test("Initial operation", proc.readOperation(), TOperation.NONE);

        proc.writeLeftOperand(new TPNumber("5", 10, 2));
        proc.writeRightOperand(new TPNumber("2", 10, 2));
        proc.writeOperation(TOperation.ADD);
        proc.executeOperation();
        test("Add operation", proc.readLeftOperand().getNumberString(), "7,00");

        proc.writeLeftOperand(new TPNumber("5", 10, 2));
        proc.writeRightOperand(new TPNumber("2", 10, 2));
        proc.writeOperation(TOperation.SUB);
        proc.executeOperation();
        test("Sub operation", proc.readLeftOperand().getNumberString(), "3,00");

        proc.writeLeftOperand(new TPNumber("5", 10, 2));
        proc.writeRightOperand(new TPNumber("2", 10, 2));
        proc.writeOperation(TOperation.MUL);
        proc.executeOperation();
        test("Mul operation", proc.readLeftOperand().getNumberString(), "10,00");

        proc.writeLeftOperand(new TPNumber("5", 10, 2));
        proc.writeRightOperand(new TPNumber("2", 10, 2));
        proc.writeOperation(TOperation.DIV);
        proc.executeOperation();
        test("Div operation", proc.readLeftOperand().getNumberString(), "2,50");

        proc.writeLeftOperand(new TPNumber("9", 10, 2));
        proc.writeRightOperand(new TPNumber("4", 10, 2));
        proc.writeOperation(TOperation.NONE);
        proc.executeOperation();
        test("None operation does nothing", proc.readLeftOperand().getNumberString(), "9,00");

        proc.writeRightOperand(new TPNumber("5", 10, 2));
        proc.executeFunction(TFunction.SQR);
        test("Sqr function", proc.readRightOperand().getNumberString(), "25,00");

        proc.writeRightOperand(new TPNumber("5", 10, 2));
        proc.executeFunction(TFunction.REV);
        test("Rev function", proc.readRightOperand().getNumberString(), "0,20");

        proc.resetOperation();
        test("Reset operation", proc.readOperation(), TOperation.NONE);

        proc.writeLeftOperand(new TPNumber("8", 10, 2));
        proc.writeRightOperand(new TPNumber("3", 10, 2));
        proc.writeOperation(TOperation.ADD);
        proc.resetProcessor();
        test("Reset processor left", proc.readLeftOperand().getNumberString(), "0,00");
        test("Reset processor right", proc.readRightOperand().getNumberString(), "0,00");
        test("Reset processor operation", proc.readOperation(), TOperation.NONE);

        TANumber leftCopy = proc.readLeftOperand();
        leftCopy.setNumberString("9");
        test("Read left returns copy", leftCopy.getNumberString(), "9,00");
        test("Stored left unchanged", proc.readLeftOperand().getNumberString(), "0,00");

        TProc fracProc = new TProc(new TFrac("0/1", 10));
        fracProc.writeLeftOperand(new TFrac("1/2", 10));
        fracProc.writeRightOperand(new TFrac("1/3", 10));
        fracProc.writeOperation(TOperation.ADD);
        fracProc.executeOperation();
        test("Fraction processor add", fracProc.readLeftOperand().getNumberString(), "5/6");

        TProc compProc = new TProc(new TComp("0 i* 0", 10, 2));
        compProc.writeLeftOperand(new TComp("1 i* 2", 10, 2));
        compProc.writeRightOperand(new TComp("3 i* 4", 10, 2));
        compProc.writeOperation(TOperation.MUL);
        compProc.executeOperation();
        test("Complex processor mul", compProc.readLeftOperand().getNumberString(), "-5,00 i* 10,00");

        testThrows("Write null left operand", () -> proc.writeLeftOperand(null));
        testThrows("Write null right operand", () -> proc.writeRightOperand(null));
        testThrows("Write null operation", () -> proc.writeOperation(null));
        testThrows("Execute null function", () -> proc.executeFunction(null));

        proc.writeLeftOperand(new TPNumber("10", 10, 2));
        proc.writeRightOperand(new TPNumber("0", 10, 2));
        proc.writeOperation(TOperation.DIV);
        testThrows("Division by zero in processor", proc::executeOperation);

        proc.writeRightOperand(new TPNumber("0", 10, 2));
        testThrows("Reverse zero in processor", () -> proc.executeFunction(TFunction.REV));
    }

    private static void runControllerPNumberTests() {
        section("LAB 5A: TCtrl PNumber mode");

        TCtrl ctrl = new TCtrl(10, 2, NumberMode.PNUMBER);
        test("Initial mode", ctrl.getMode(), NumberMode.PNUMBER);
        test("Initial state", ctrl.getState(), TCtrlState.START);
        test("Initial display", ctrl.getDisplay(), "0");
        test("Initial memory state", ctrl.getMemoryState(), "Off");
        test("Initial clipboard", ctrl.getClipboardValue(), "");
        test("Primary separator label", ctrl.getPrimarySeparatorLabel(), ",");
        test("Secondary separator label", ctrl.getSecondarySeparatorLabel(), "");
        test("Digit allowed 9", ctrl.isDigitAllowed(9), true);
        test("Digit allowed A for base10", ctrl.isDigitAllowed(10), false);
        test("Help contains mode text", ctrl.getHelpText().contains("p-ичных"), true);

        digit(ctrl, 5);
        test("After digit 5", ctrl.getDisplay(), "5");
        test("State after edit", ctrl.getState(), TCtrlState.EDITING);

        ctrl.executeFunction(TFunction.SQR);
        test("Function sqr", ctrl.getDisplay(), "25,00");
        test("State after function", ctrl.getState(), TCtrlState.FUN_DONE);
        test("Status after function", ctrl.getStatusText(), "OK");

        ctrl.executeOperation(TOperation.ADD);
        test("Display after operation", ctrl.getDisplay(), "0");
        test("State after operation", ctrl.getState(), TCtrlState.OP_CHANGE);

        digit(ctrl, 2);
        digit(ctrl, 0);
        test("Second operand", ctrl.getDisplay(), "20");
        test("Expression result", ctrl.calculateExpression(), "45,00");
        test("State after expression", ctrl.getState(), TCtrlState.EXP_DONE);

        ctrl.executeMemoryCommand(TMemoryCommand.STORE);
        test("Memory state after store", ctrl.getMemoryState(), "On");

        ctrl.resetAll();
        test("After reset display", ctrl.getDisplay(), "0");
        test("After reset state", ctrl.getState(), TCtrlState.START);
        test("After reset clipboard", ctrl.getClipboardValue(), "");

        digit(ctrl, 7);
        ctrl.executeClipboardCommand(TClipboardCommand.COPY);
        test("Clipboard after copy", ctrl.getClipboardValue(), "7");

        ctrl.executeEditorCommand(TAEditor.CMD_CLEAR);
        test("After clear editor", ctrl.getDisplay(), "0");

        ctrl.executeClipboardCommand(TClipboardCommand.PASTE);
        test("After paste", ctrl.getDisplay(), "7");
        test("State after paste", ctrl.getState(), TCtrlState.VAL_DONE);

        ctrl.executeMemoryCommand(TMemoryCommand.STORE);
        digit(ctrl, 3);
        ctrl.executeMemoryCommand(TMemoryCommand.ADD);
        test("Memory after M+", ctrl.getMemoryState(), "On");
        ctrl.executeEditorCommand(TAEditor.CMD_CLEAR);
        ctrl.executeMemoryCommand(TMemoryCommand.LOAD);
        test("Load from memory", ctrl.getDisplay(), "10,00");
        test("State after memory load", ctrl.getState(), TCtrlState.VAL_DONE);
        ctrl.executeMemoryCommand(TMemoryCommand.CLEAR);
        test("Memory state after clear", ctrl.getMemoryState(), "Off");

        ctrl.resetAll();
        digit(ctrl, 8);
        ctrl.executeOperation(TOperation.MUL);
        ctrl.executeOperation(TOperation.ADD);
        test("Operation change keeps state", ctrl.getState(), TCtrlState.OP_CHANGE);

        ctrl.resetAll();
        digit(ctrl, 1);
        ctrl.executeEditorCommand(TAEditor.CMD_ADD_PRIMARY_SEPARATOR);
        digit(ctrl, 5);
        test("Fractional input", ctrl.getDisplay(), "1,5");

        ctrl.resetAll();
        digit(ctrl, 5);
        ctrl.executeOperation(TOperation.DIV);
        ctrl.executeEditorCommand(TAEditor.CMD_CLEAR);
        test("Division by zero result", ctrl.calculateExpression(), "Error");
        test("State after error", ctrl.getState(), TCtrlState.ERROR);
        test("Status after error", ctrl.getStatusText().contains("ноль"), true);

        ctrl.resetAll();
        digit(ctrl, 5);
        ctrl.executeOperation(TOperation.MUL);
        test("Single operand operation 5 *=", ctrl.calculateExpression(), "25,00");

        ctrl.resetAll();
        digit(ctrl, 5);
        ctrl.executeOperation(TOperation.ADD);
        digit(ctrl, 4);
        ctrl.calculateExpression();
        test("First repeated equal", ctrl.getDisplay(), "9,00");
        ctrl.calculateExpression();
        test("Second repeated equal", ctrl.getDisplay(), "13,00");
        ctrl.calculateExpression();
        test("Third repeated equal", ctrl.getDisplay(), "17,00");

        ctrl.resetAll();
        digit(ctrl, 2);
        ctrl.executeOperation(TOperation.ADD);
        digit(ctrl, 3);
        ctrl.calculateExpression();
        ctrl.executeOperation(TOperation.ADD);
        ctrl.calculateExpression();
        test("Displayed value as both operands", ctrl.getDisplay(), "10,00");

        ctrl.resetAll();
        digit(ctrl, 7);
        ctrl.executeOperation(TOperation.ADD);
        digit(ctrl, 3);
        ctrl.calculateExpression();
        digit(ctrl, 5);
        test("New input after expression", ctrl.getDisplay(), "5");

        ctrl.resetAll();
        typePNumber(ctrl, "15");
        ctrl.setBase(16);
        test("Base changed", ctrl.getBase(), 16);
        test("Digit allowed F for base16", ctrl.isDigitAllowed(15), true);
        test("Display converted after base change", ctrl.getDisplay(), "F,00");
        test("State after base change", ctrl.getState(), TCtrlState.VAL_DONE);

        ctrl.switchMode(NumberMode.FRACTION);
        test("Mode after switch", ctrl.getMode(), NumberMode.FRACTION);
        test("Display after switch mode", ctrl.getDisplay(), "0");
        test("State after switch mode", ctrl.getState(), TCtrlState.START);

        testThrows("Invalid base via controller", () -> ctrl.setBase(1));
        testThrows("Invalid precision via controller", () -> ctrl.setPrecision(-1));
    }

    private static void runControllerFractionTests() {
        section("LAB 5B: TCtrl Fraction mode");

        TCtrl ctrl = new TCtrl(10, 2, NumberMode.FRACTION);
        test("Initial mode", ctrl.getMode(), NumberMode.FRACTION);
        test("Primary separator label", ctrl.getPrimarySeparatorLabel(), "/");
        test("Help contains fraction text", ctrl.getHelpText().contains("дроб"), true);

        typeFraction(ctrl, "1/2");
        ctrl.executeOperation(TOperation.ADD);
        typeFraction(ctrl, "1/3");
        test("1/2 + 1/3", ctrl.calculateExpression(), "5/6");
        test("State after fraction expression", ctrl.getState(), TCtrlState.EXP_DONE);

        ctrl.executeFunction(TFunction.SQR);
        test("(5/6)^2", ctrl.getDisplay(), "25/36");
        ctrl.executeFunction(TFunction.REV);
        test("Rev(25/36)", ctrl.getDisplay(), "36/25");

        ctrl.executeMemoryCommand(TMemoryCommand.STORE);
        test("Fraction memory store", ctrl.getMemoryState(), "On");
        ctrl.resetAll();
        ctrl.executeMemoryCommand(TMemoryCommand.LOAD);
        test("Fraction memory load", ctrl.getDisplay(), "36/25");

        ctrl.resetAll();
        typeFraction(ctrl, "1/2");
        ctrl.executeClipboardCommand(TClipboardCommand.COPY);
        ctrl.executeEditorCommand(TAEditor.CMD_CLEAR);
        ctrl.executeClipboardCommand(TClipboardCommand.PASTE);
        test("Fraction paste", ctrl.getDisplay(), "1/2");

        ctrl.resetAll();
        typeFraction(ctrl, "1/2");
        ctrl.executeOperation(TOperation.DIV);
        typeFraction(ctrl, "0/1");
        test("Fraction division by zero", ctrl.calculateExpression(), "Error");
        test("Fraction controller error state", ctrl.getState(), TCtrlState.ERROR);
    }

    private static void runControllerComplexTests() {
        section("LAB 5C: TCtrl Complex mode");

        TCtrl ctrl = new TCtrl(10, 2, NumberMode.COMPLEX);
        test("Initial mode", ctrl.getMode(), NumberMode.COMPLEX);
        test("Primary separator label", ctrl.getPrimarySeparatorLabel(), ",");
        test("Secondary separator label", ctrl.getSecondarySeparatorLabel(), "i*");
        test("Help contains complex text", ctrl.getHelpText().contains("комплекс"), true);

        typeComplex(ctrl, "1", "2");
        ctrl.executeOperation(TOperation.ADD);
        typeComplex(ctrl, "3", "4");
        test("(1+2i)+(3+4i)", ctrl.calculateExpression(), "4,00 i* 6,00");
        test("Complex state after expression", ctrl.getState(), TCtrlState.EXP_DONE);

        ctrl.executeFunction(TFunction.SQR);
        test("Square complex result", ctrl.getDisplay(), "-20,00 i* 48,00");

        ctrl.resetAll();
        typeComplex(ctrl, "2", "3");
        ctrl.executeFunction(TFunction.REV);
        test("Rev(2+3i)", ctrl.getDisplay(), "0,15 i* -0,23");

        ctrl.executeMemoryCommand(TMemoryCommand.STORE);
        test("Complex memory store", ctrl.getMemoryState(), "On");

        ctrl.resetAll();
        typeComplex(ctrl, "2", "3");
        ctrl.executeClipboardCommand(TClipboardCommand.COPY);
        ctrl.executeEditorCommand(TAEditor.CMD_CLEAR);
        ctrl.executeClipboardCommand(TClipboardCommand.PASTE);
        test("Complex paste", ctrl.getDisplay(), "2 i* 3");
        test("Complex state after paste", ctrl.getState(), TCtrlState.VAL_DONE);

        ctrl.resetAll();
        typeComplex(ctrl, "1", "1");
        ctrl.executeOperation(TOperation.DIV);
        typeComplex(ctrl, "0", "0");
        test("Complex division by zero", ctrl.calculateExpression(), "Error");
        test("Complex controller error state", ctrl.getState(), TCtrlState.ERROR);
    }

    public static void main(String[] args) {
        runTPNumberTests();
        runTFracTests();
        runTCompTests();
        runPNumberEditorTests();
        runFractionEditorTests();
        runComplexEditorTests();
        runMemoryTests();
        runProcessorTests();
        runControllerPNumberTests();
        runControllerFractionTests();
        runControllerComplexTests();

        System.out.println();
        System.out.println("TOTAL: " + passed + "/" + total + " passed");
    }
}
