package dev.clientnicks;

import dev.clientnicks.VisualSettings;
import java.util.HashMap;
import java.util.Map;

public final class OldSymbolMap {
    private static final Map<Integer, Integer> VALUES = new HashMap<Integer, Integer>();

    private OldSymbolMap() {
    }

    public static int replace(int n) {
        return VisualSettings.get("oldSymbols") ? VALUES.getOrDefault(n, n) : n;
    }

    static {
        VALUES.put(57345, 9876);
        VALUES.put(57346, 3665);
        VALUES.put(57347, 9998);
        VALUES.put(57348, 9889);
        VALUES.put(57349, 9413);
        VALUES.put(57350, 10052);
        VALUES.put(57351, 9760);
        VALUES.put(57352, 10056);
        VALUES.put(57353, 9875);
        VALUES.put(57354, 9761);
        VALUES.put(57355, 11005);
        VALUES.put(57356, 9730);
        VALUES.put(57357, 10049);
        VALUES.put(57359, 9626);
        VALUES.put(57360, 10084);
        VALUES.put(57361, 10083);
        VALUES.put(57362, 9832);
        VALUES.put(57363, 9827);
        VALUES.put(57364, 9732);
        VALUES.put(57365, 11797);
        VALUES.put(57366, 9626);
        VALUES.put(57367, 684);
        VALUES.put(57369, 3424);
        VALUES.put(57370, 10031);
        VALUES.put(57371, 10061);
        VALUES.put(57372, 10023);
        VALUES.put(57373, 9910);
        VALUES.put(57374, 10049);
        VALUES.put(57375, 10084);
        VALUES.put(57376, 1092);
        VALUES.put(57377, 945);
        VALUES.put(57378, 10022);
        VALUES.put(57379, 8750);
        VALUES.put(57380, 9416);
        VALUES.put(57381, 9923);
        VALUES.put(57383, 10050);
        VALUES.put(57384, 9832);
        VALUES.put(57386, 9812);
        VALUES.put(57387, 9728);
        VALUES.put(57388, 9763);
        VALUES.put(57389, 5879);
        VALUES.put(57390, 9768);
        VALUES.put(57424, 10049);
        VALUES.put(57425, 9752);
        VALUES.put(57427, 9752);
        VALUES.put(57428, 9752);
        VALUES.put(57435, 9752);
        VALUES.put(57447, 9187);
        VALUES.put(57448, 9882);
        VALUES.put(57456, 9992);
        VALUES.put(57457, 9774);
        VALUES.put(57458, 9875);
        VALUES.put(57459, 9795);
        VALUES.put(57460, 1046);
        VALUES.put(57461, 9881);
        VALUES.put(57462, 9858);
        VALUES.put(57463, 9827);
        VALUES.put(57464, 8857);
        VALUES.put(57465, 10054);
        VALUES.put(57466, 10054);
        VALUES.put(57467, 10032);
        VALUES.put(57468, 9832);
        VALUES.put(57469, 9798);
        VALUES.put(57470, 10047);
        VALUES.put(57471, 3424);
        VALUES.put(57472, 9960);
        VALUES.put(57474, 9789);
        VALUES.put(57475, 11797);
        VALUES.put(57476, 3861);
        VALUES.put(57477, 9760);
        VALUES.put(57478, 11801);
        VALUES.put(57479, 9739);
        VALUES.put(57480, 9855);
        VALUES.put(57488, 9762);
        VALUES.put(57489, 10061);
        VALUES.put(57490, 9731);
        VALUES.put(57491, 10086);
        VALUES.put(57492, 9780);
        VALUES.put(57493, 9966);
        VALUES.put(57494, 9925);
        VALUES.put(57495, 9950);
        VALUES.put(57496, 9926);
        VALUES.put(57497, 9790);
        VALUES.put(57498, 9730);
        VALUES.put(57499, 10048);
        VALUES.put(57500, 9937);
        VALUES.put(57501, 9729);
        VALUES.put(57502, 10052);
        VALUES.put(57600, 9928);
        VALUES.put(57601, 9748);
    }
}

