package com.scavengerhunt.command;

import com.scavengerhunt.hunt.Hunt;
import com.scavengerhunt.hunt.HuntController;
import com.scavengerhunt.hunt.HuntManager;
import com.scavengerhunt.hunt.HuntStage;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;

public class HuntCommand implements CommandExecutor {

    private final JavaPlugin plugin;
    private final HuntManager huntManager;

    public HuntCommand(
            JavaPlugin plugin,
            HuntManager huntManager
    ) {
        this.plugin = plugin;
        this.huntManager = huntManager;
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {

        plugin.getLogger().info(
                "HuntCommand received args: " +
                        Arrays.toString(args)
        );

        // -------------------------
        // No arguments
        // -------------------------

        if (args.length == 0) {

            sender.sendMessage(
                    Component.text(
                            "Usage: /hunt <start|stop|nextstage> <hunt>"
                    ).color(NamedTextColor.YELLOW)
            );

            return true;
        }

        String action =
                args[0].toLowerCase();

        // -------------------------
        // Hunt argument
        // -------------------------

        if (args.length < 2) {

            sender.sendMessage(
                    Component.text(
                            "Please specify a hunt."
                    ).color(NamedTextColor.RED)
            );

            return true;
        }

        String huntId =
                args[1].toLowerCase();

        Hunt hunt =
                huntManager.getHunt(huntId);

        if (hunt == null) {

            sender.sendMessage(
                    Component.text(
                            "Hunt '" +
                                    huntId +
                                    "' was not found."
                    ).color(NamedTextColor.RED)
            );

            return true;
        }

        HuntController controller =
                huntManager.getController(huntId);

        if (controller == null) {

            sender.sendMessage(
                    Component.text(
                            "No controller exists for hunt '" +
                                    huntId +
                                    "'."
                    ).color(NamedTextColor.RED)
            );

            return true;
        }

        // -------------------------
        // Actions
        // -------------------------

        switch (action) {

            // -------------------------
            // START
            // -------------------------

            case "start":

                if (controller.isRunning()) {

                    sender.sendMessage(
                            Component.text(
                                    "Hunt '" +
                                            hunt.getDisplayName() +
                                            "' is already running."
                            ).color(
                                    NamedTextColor.YELLOW
                            )
                    );

                    return true;
                }

                controller.start();

                sender.sendMessage(
                        Component.text(
                                "Started hunt '" +
                                        hunt.getDisplayName() +
                                        "'."
                        ).color(
                                NamedTextColor.GREEN
                        )
                );

                break;

            // -------------------------
            // STOP
            // -------------------------

            case "stop":

                if (!controller.isRunning()) {

                    sender.sendMessage(
                            Component.text(
                                    "Hunt '" +
                                            hunt.getDisplayName() +
                                            "' is not running."
                            ).color(
                                    NamedTextColor.YELLOW
                            )
                    );

                    return true;
                }

                controller.stop();

                sender.sendMessage(
                        Component.text(
                                "Stopped hunt '" +
                                        hunt.getDisplayName() +
                                        "'."
                        ).color(
                                NamedTextColor.RED
                        )
                );

                break;

            // -------------------------
            // NEXT STAGE
            // -------------------------

            case "nextstage":

                boolean advanced =
                        controller.advanceStage();

                HuntStage currentStage =
                        hunt.getCurrentStage();

                if (!advanced) {

                    if (currentStage == null) {

                        sender.sendMessage(
                                Component.text(
                                        "The hunt has no current stage."
                                ).color(
                                        NamedTextColor.RED
                                )
                        );

                    } else {

                        sender.sendMessage(
                                Component.text(
                                        "Hunt '" +
                                                hunt.getDisplayName() +
                                                "' is already at its final stage ('" +
                                                currentStage.getId() +
                                                "')."
                                ).color(
                                        NamedTextColor.YELLOW
                                )
                        );
                    }

                    return true;
                }

                if (currentStage == null) {

                    sender.sendMessage(
                            Component.text(
                                    "The hunt has no current stage."
                            ).color(
                                    NamedTextColor.RED
                            )
                    );

                    return true;
                }

                sender.sendMessage(
                        Component.text(
                                "Advanced hunt '" +
                                        hunt.getDisplayName() +
                                        "' to stage '" +
                                        currentStage.getId() +
                                        "'."
                        ).color(
                                NamedTextColor.GREEN
                        )
                );

                break;

            // -------------------------
            // UNKNOWN ACTION
            // -------------------------

            default:

                sender.sendMessage(
                        Component.text(
                                "Usage: /hunt <start|stop|nextstage> <hunt>"
                        ).color(
                                NamedTextColor.YELLOW
                        )
                );

                break;
        }

        return true;
    }
}