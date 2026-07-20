package aboringsquare.frontkit;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;

import java.io.*;
import java.util.*;

public class SystemManager implements TabExecutor {

    private final File file;

    private final Gson gson =
            new GsonBuilder()
                    .setPrettyPrinting()
                    .create();

    private Data data;


    public SystemManager(File file) {
        this.file = file;
        load();
    }


    private void load() {

        try {

            if (!file.exists()) {
                data = new Data();
                save();
                return;
            }

            FileReader reader = new FileReader(file);

            data = gson.fromJson(
                    reader,
                    Data.class
            );

            reader.close();

            if (data == null) {
                data = new Data();
            }

        } catch (IOException e) {
            e.printStackTrace();
            data = new Data();
        }
    }


    public void save() {

        try {

            FileWriter writer =
                    new FileWriter(file);

            gson.toJson(
                    data,
                    writer
            );

            writer.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    private SystemData getSystem(UUID uuid) {

        return data.systems.computeIfAbsent(
                uuid.toString(),
                x -> new SystemData()
        );
    }


    public List<String> getFronters(UUID uuid) {
        return getSystem(uuid).fronters;
    }


    public List<String> getHeadmates(UUID uuid) {
        return getSystem(uuid).headmates;
    }


    public void switchFronter(UUID uuid, String name) {

        SystemData system = getSystem(uuid);

        system.fronters.clear();
        system.fronters.add(name);
    }


    public void addFronter(UUID uuid, String name) {

        SystemData system = getSystem(uuid);

        if (!system.fronters.contains(name)) {
            system.fronters.add(name);
        }
    }


    public void removeFronter(UUID uuid, String name) {
        getSystem(uuid)
                .fronters
                .remove(name);
    }


    public void clearFront(UUID uuid) {
        getSystem(uuid)
                .fronters
                .clear();
    }


    public void addHeadmate(UUID uuid, String name) {

        SystemData system = getSystem(uuid);

        if (!system.headmates.contains(name)) {
            system.headmates.add(name);
        }
    }


    public void removeHeadmate(UUID uuid, String name) {

        SystemData system = getSystem(uuid);

        system.headmates.remove(name);
        system.fronters.remove(name);
    }


    @Override
    public boolean onCommand(
            @NonNull CommandSender sender,
            @NonNull Command command,
            @NonNull String label,
            String @NonNull [] args
    ) {

        if (!(sender instanceof Player player)) {
            return true;
        }


        UUID uuid = player.getUniqueId();


        if (args.length == 0) {
            player.sendMessage(
                    "Usage: /frontkit <command>"
            );
            return true;
        }


        switch (args[0].toLowerCase()) {

            case "switch" -> switchFronter(uuid, args[1]);

            case "addfronter" -> addFronter(uuid, args[1]);

            case "removefronter" -> removeFronter(uuid, args[1]);

            case "clearfront" -> clearFront(uuid);

            case "addheadmate" -> addHeadmate(uuid, args[1]);

            case "removeheadmate" -> {
                removeHeadmate(uuid, args[1]);
            }

            case "listfronters" -> player.sendMessage(
                    getFronters(uuid).toString()
            );

            case "listheadmates" -> player.sendMessage(
                    getHeadmates(uuid).toString()
            );
        }

        save();

        return true;
    }
    @Override
    public List<String> onTabComplete(
            @NonNull CommandSender sender,
            @NonNull Command command,
            @NonNull String alias,
            String @NonNull [] args
    ) {

        if (!(sender instanceof Player player)) {
            return List.of();
        }

        if (args.length == 1) {
            return List.of(
                    "switch",
                    "addfronter",
                    "removefronter",
                    "clearfront",
                    "addheadmate",
                    "removeheadmate",
                    "listfronters",
                    "listheadmates"
            );
        }

        if (args.length == 2) {

            return switch (args[0].toLowerCase()) {
                case "switch", "addfronter", "removefrontor", "removeheadmate" -> getHeadmates(player.getUniqueId());
                default -> List.of();
            };
        }

        return List.of();
    }

    public static class Data {
        public Map<String, SystemData> systems = new HashMap<>();
    }


    public static class SystemData {

        public List<String> headmates = new ArrayList<>();

        public List<String> fronters = new ArrayList<>();
    }
}