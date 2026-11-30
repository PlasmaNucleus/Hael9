package dev.clientnicks;

import dev.clientnicks.AddonOptions;
import java.util.Locale;

public final class InventoryMatcher {
    private InventoryMatcher() {
    }

    public static boolean matches(String string, String string2, String string3) {
        if (string == null || string.isBlank()) {
            return true;
        }
        String string4 = string.toLowerCase(Locale.ROOT).strip();
        return string2 != null && string2.toLowerCase(Locale.ROOT).contains(string4) || AddonOptions.yes("invLore") && string3 != null && string3.toLowerCase(Locale.ROOT).contains(string4);
    }

    public static Double calculate(String string) {
        if (!AddonOptions.yes("invMath") || string == null || !string.matches("[0-9+xX*/(). -]{1,60}")) {
            return null;
        }
        try {
            Parser parser = new Parser(string);
            double d = parser.expression();
            parser.spaces();
            return parser.i == parser.s.length() && Double.isFinite(d) ? Double.valueOf(d) : null;
        }
        catch (Exception exception) {
            return null;
        }
    }

    private static final class Parser {
        final String s;
        int i;

        Parser(String string) {
            this.s = string;
        }

        void spaces() {
            while (this.i < this.s.length() && this.s.charAt(this.i) == ' ') {
                ++this.i;
            }
        }

        boolean accept(char c) {
            this.spaces();
            if (this.i < this.s.length() && this.s.charAt(this.i) == c) {
                ++this.i;
                return true;
            }
            return false;
        }

        double expression() {
            double d = this.term();
            while (true) {
                if (this.accept('+')) {
                    d += this.term();
                    continue;
                }
                if (!this.accept('-')) break;
                d -= this.term();
            }
            return d;
        }

        double term() {
            double d = this.value();
            while (true) {
                if (this.accept('*') || this.accept('x') || this.accept('X')) {
                    d *= this.value();
                    continue;
                }
                if (!this.accept('/')) break;
                d /= this.value();
            }
            return d;
        }

        double value() {
            this.spaces();
            if (this.accept('-')) {
                return -this.value();
            }
            if (this.accept('(')) {
                double d = this.expression();
                if (!this.accept(')')) {
                    throw new IllegalArgumentException();
                }
                return d;
            }
            int n = this.i;
            while (this.i < this.s.length() && (Character.isDigit(this.s.charAt(this.i)) || this.s.charAt(this.i) == '.')) {
                ++this.i;
            }
            if (n == this.i) {
                throw new IllegalArgumentException();
            }
            return Double.parseDouble(this.s.substring(n, this.i));
        }
    }
}

