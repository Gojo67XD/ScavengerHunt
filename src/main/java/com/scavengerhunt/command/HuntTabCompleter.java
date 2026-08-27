package com.scavengerhunt.command;

import com.scavengerhunt.hunt.Hunt;
import com.scavengerhunt.hunt.HuntManager;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class HuntTabCompleter implements TabCompleter {

    private final HuntManager huntManager;

    public HuntTabCompleter(
            HuntManager huntManager
    ) {

        this.huntManager = huntManager;
    }

    @Override
    public List<String> onTabComplete(
            CommandSender sender,
            Command command,
            String alias,
            String[] args
    ) {

        // =====================================================
        // /hunt <TAB>
        // =====================================================

        if (args.length == 1) {

            List<String> commands =
                    List.of(
                            "list",
                            "status",
                            "start",
                            "stop",
                            "nextstage",
                            "info",
                            "reload"
                    );

            return filter(
                    commands,
                    args[0]
            );
        }

        // =====================================================
        // /hunt <command> <TAB>
        // =====================================================

        if (args.length == 2) {

            String action =
                    args[0].toLowerCase(Locale.ROOT);

            /*
             * These commands require a hunt ID.
             */
            if (action.equals("status") ||
                    action.equals("start") ||
                    action.equals("stop") ||
                    action.equals("nextstage") ||
                    action.equals("info") ||
                    action.equals("reload")) {

                return filterHunts(
                        args[1]
                );
            }

            /*
             * /hunt list does not need another argument.
             */
            return Collections.emptyList();
        }

        // =====================================================
        // No further arguments
        // =====================================================

        return Collections.emptyList();
    }

    // =========================================================
    // FILTER COMMANDS
    // =========================================================

    private List<String> filter(
            List<String> values,
            String input
    ) {

        String lowerInput =
                input.toLowerCase(Locale.ROOT);

        List<String> results =
                new ArrayList<>();

        for (String value : values) {

            if (value
                    .toLowerCase(Locale.ROOT)
                    .startsWith(lowerInput)) {

                results.add(value);
            }
        }

        return results;
    }

    // =========================================================
    // FILTER HUNTS
    // =========================================================

    private List<String> filterHunts(
            String input
    ) {

        String lowerInput =
                input.toLowerCase(Locale.ROOT);

        List<String> results =
                new ArrayList<>();

        for (Hunt hunt :
                huntManager.getHunts()) {

            String huntId =
                    hunt.getId();

            if (huntId
                    .toLowerCase(Locale.ROOT)
                    .startsWith(lowerInput)) {

                results.add(huntId);
            }
        }

        Collections.sort(results);

        return results;
    }
}