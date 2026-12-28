package dev.clientnicks.menu;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

/** One control shown under a feature after it is expanded with right-click in the /hael9 menu. */
public sealed interface MenuOption {
    String label();

    String help();

    /** An on/off switch. */
    record Toggle(String label, String help, BooleanSupplier enabled, Runnable flip) implements MenuOption {
    }

    /** A value changed with - and + buttons; {@code step} receives -1 or +1. */
    record Stepper(String label, String help, Supplier<String> value, IntConsumer step) implements MenuOption {
    }

    /** A clickable row whose text can change, such as "Open Nickname Editor" or "Peek Key: Left Alt". */
    record Button(Supplier<String> text, Supplier<String> tooltip, Runnable press) implements MenuOption {
        public Button(Supplier<String> text, String help, Runnable press) {
            this(text, () -> help, press);
        }

        @Override
        public String label() {
            return text.get();
        }

        @Override
        public String help() {
            return tooltip.get();
        }
    }

    /** A colour with its opacity, stored in the extended options under {@code key}. Clicking its box opens a picker. */
    record ColorBox(String key, String label, String help) implements MenuOption {
    }

    /** One of a few values, stored in the extended options under {@code key}. Clicking it slides open the list to pick from. */
    record Choice(String key, String label, String help, List<String> values) implements MenuOption {
    }

    /** A group of options that is folded away until it is clicked. {@code id} is unique in the whole menu. */
    record Section(String id, String label, String help, List<MenuOption> options) implements MenuOption {
    }

    /** A read-only line of information. */
    record Info(Supplier<String> text, String help) implements MenuOption {
        @Override
        public String label() {
            return text.get();
        }
    }
}
