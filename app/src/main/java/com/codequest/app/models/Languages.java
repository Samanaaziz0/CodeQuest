package com.codequest.app.models;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** The four learning tracks. */
public final class Languages {
    private Languages() {}

    public static final class Info {
        public final String id, name, badge, description, difficulty, estimate, sample;
        public final int judgeId, color;

        Info(String id, String name, String badge, int color, String description, String difficulty,
             String estimate, int judgeId, String sample) {
            this.id = id; this.name = name; this.badge = badge; this.color = color;
            this.description = description; this.difficulty = difficulty; this.estimate = estimate;
            this.judgeId = judgeId; this.sample = sample;
        }
    }

    public static final List<Info> ALL = Collections.unmodifiableList(Arrays.asList(
            new Info("python", "Python", "\uD83D\uDC0D", 0xFF3776AB,
                    "Friendly, readable and powerful. Great for beginners, data and automation.",
                    "Beginner", "~2 hours", 71,
                    "print(\"Hello from CodeQuest!\")\n"),
            new Info("java", "Java", "\u2615", 0xFFE76F00,
                    "Strongly typed and object-oriented. Used for Android apps and enterprise software.",
                    "Intermediate", "~3 hours", 62,
                    "public class Main {\n    public static void main(String[] args) {\n        System.out.println(\"Hello from CodeQuest!\");\n    }\n}\n"),
            new Info("cpp", "C++", "\u2699\uFE0F", 0xFF00599C,
                    "Fast and close to the hardware. Used for games, systems and performance-critical code.",
                    "Advanced", "~3.5 hours", 54,
                    "#include <iostream>\n\nint main() {\n    std::cout << \"Hello from CodeQuest!\" << std::endl;\n    return 0;\n}\n"),
            new Info("javascript", "JavaScript", "\uD83D\uDFE8", 0xFFB59B00,
                    "The language of the web. Runs in every browser and on servers with Node.js.",
                    "Beginner", "~2 hours", 63,
                    "console.log(\"Hello from CodeQuest!\");\n")
    ));

    public static Info byId(String id) {
        for (Info i : ALL) if (i.id.equals(id)) return i;
        return ALL.get(0);
    }
}
