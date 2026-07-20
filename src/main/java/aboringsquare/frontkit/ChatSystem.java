package aboringsquare.frontkit;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.List;

public class ChatSystem implements Listener {

    private final SystemManager manager;


    public ChatSystem(SystemManager manager) {
        this.manager = manager;
    }


    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        event.renderer((source, displayName, message, viewer) -> {
            Component name = displayName;

            List<String> fronters = manager.getFronters(source.getUniqueId());

            if (!fronters.isEmpty()) {
                name = Component.text(String.join(", ", fronters));
            }

            return Component.text("<")
                    .append(name)
                    .append(Component.text("> "))
                    .append(message);
        });
    }
}