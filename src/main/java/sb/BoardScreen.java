package sb;

import java.nio.file.*;
import java.util.*;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class BoardScreen extends Screen {
    private static final String[] SOUNDS = {
        "what da dawg doing", "67", "john cena", "doc doc", "ready or not here i come",
        "loud scream", "indian song", "heres johnny", "chase theme", "vine boom",
        "bruh", "airhorn", "sad violin", "emotional damage", "metal pipe"
    };

    public BoardScreen() { super(Component.literal("Meme Soundboard")); }

    @Override
    protected void init() {
        Set<String> names = new LinkedHashSet<>(List.of(SOUNDS));
        try (var files = Files.list(Soundboard.DIR)) {
            files.map(p -> p.getFileName().toString()).filter(n -> n.endsWith(".wav")).sorted()
                .forEach(n -> names.add(n.substring(0, n.length() - 4)));
        } catch (Exception e) { e.printStackTrace(); }

        int i = 0;
        for (String name : names) {
            if (i == 24) break;
            Path file = Soundboard.DIR.resolve(name + ".wav");
            Button b = Button.builder(Component.literal(name), x -> Voice.play(file))
                .bounds(width / 2 - 201 + (i % 3) * 134, 20 + (i / 3) * 22, 132, 20).build();
            b.active = Files.exists(file); // greyed out until you add the file
            addRenderableWidget(b);
            i++;
        }
        addRenderableWidget(Button.builder(Component.literal("STOP"), x -> Voice.stop())
            .bounds(width / 2 - 66, height - 28, 132, 20).build());
    }

    @Override public boolean isPauseScreen() { return false; }
}
