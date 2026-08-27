package com.scavengerhunt.command;

import com.scavengerhunt.gui.HuntGUI;
import com.scavengerhunt.hunt.Hunt;
import com.scavengerhunt.hunt.HuntController;
import com.scavengerhunt.hunt.HuntManager;
import com.scavengerhunt.hunt.HuntStage;
import com.scavengerhunt.data.HuntLoader;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;

public class HuntCommand implements CommandExecutor {

    private final JavaPlugin plugin;
    private final HuntManager huntManager;
    private final HuntGUI huntGUI;
    private final HuntLoader huntLoader;

    public HuntCommand(
            JavaPlugin plugin,
            HuntManager huntManager,
            HuntLoader huntLoader
    ) {

        this.plugin = plugin;
        this.huntManager = huntManager;
        this.huntLoader = huntLoader;

        this.huntGUI =
                new HuntGUI(
                        plugin,
                        huntManager
                );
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

        // =====================================================
        // /hunt
        // =====================================================

        /*
         * No arguments opens the Hunt GUI.
         *
         * Only players can open an inventory GUI.
         */
        if (args.length == 0) {

            if (!(sender instanceof Player player)) {

                sender.sendMessage(
                        Component.text(
                                "Only players can open the Hunt GUI."
                        ).color(
                                NamedTextColor.RED
                        )
                );

                return true;
            }

            huntGUI.open(player);

            return true;
        }

        String action =
                args[0].toLowerCase();

        // =====================================================
        // /hunt reload
        // /hunt reload <hunt>
        // =====================================================

        if (action.equals("reload")) {

            /*
             * /hunt reload
             *
             * Reload every hunt.
             */
            if (args.length == 1) {

                huntLoader.reloadAllHunts();

                sender.sendMessage(
                        Component.text(
                                "All hunts have been reloaded."
                        ).color(
                                NamedTextColor.GREEN
                        )
                );

                return true;
            }

            /*
             * /hunt reload <hunt>
             *
             * Reload only one hunt.
             */
            String huntId =
                    args[1].toLowerCase();

            boolean success =
                    huntLoader.reloadHunt(
                            huntId
                    );

            if (!success) {

                sender.sendMessage(
                        Component.text(
                                "Could not reload hunt '" +
                                        huntId +
                                        "'. Make sure its YAML file exists."
                        ).color(
                                NamedTextColor.RED
                        )
                );

                return true;
            }

            sender.sendMessage(
                    Component.text(
                            "Hunt '" +
                                    huntId +
                                    "' has been reloaded."
                    ).color(
                            NamedTextColor.GREEN
                    )
            );

            return true;
        }

        // =====================================================
        // /hunt list
        // =====================================================

        if (action.equals("list")) {

            sendHuntList(sender);

            return true;
        }

        // =====================================================
        // /hunt status <hunt>
        // =====================================================

        if (action.equals("status")) {

            if (args.length < 2) {

                sender.sendMessage(
                        Component.text(
                                "Usage: /hunt status <hunt>"
                        ).color(
                                NamedTextColor.YELLOW
                        )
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
                        ).color(
                                NamedTextColor.RED
                        )
                );

                return true;
            }

            sendHuntStatus(
                    sender,
                    hunt
            );

            return true;
        }

        // =====================================================
        // /hunt info <hunt>
        // =====================================================

        if (action.equals("info")) {

            if (args.length < 2) {

                sender.sendMessage(
                        Component.text(
                                "Usage: /hunt info <hunt>"
                        ).color(
                                NamedTextColor.YELLOW
                        )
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
                        ).color(
                                NamedTextColor.RED
                        )
                );

                return true;
            }

            sendHuntInfo(
                    sender,
                    hunt
            );

            return true;
        }

        // =====================================================
        // Commands below require a hunt
        // =====================================================

        if (args.length < 2) {

            sender.sendMessage(
                    Component.text(
                            "Please specify a hunt."
                    ).color(
                            NamedTextColor.RED
                    )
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
                    ).color(
                            NamedTextColor.RED
                    )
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
                    ).color(
                            NamedTextColor.RED
                    )
            );

            return true;
        }

        // =====================================================
        // ACTIONS
        // =====================================================

        switch (action) {

            // =================================================
            // START
            // =================================================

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

            // =================================================
            // STOP
            // =================================================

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

            // =================================================
            // NEXT STAGE
            // =================================================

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

                /*
                 * HuntController/MessageFormatter handles
                 * the actual player-facing stage announcement.
                 */

                break;

            // =================================================
            // UNKNOWN COMMAND
            // =================================================

            default:

                sendUsage(sender);

                break;
        }

        return true;
    }

    // =========================================================
    // HUNT LIST
    // =========================================================

    private void sendHuntList(
            CommandSender sender
    ) {

        sender.sendMessage(
                Component.text(
                        "━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
                ).color(
                        NamedTextColor.DARK_GRAY
                )
        );

        sender.sendMessage(
                Component.text(
                        "LOADED HUNTS"
                )
                        .color(
                                NamedTextColor.GOLD
                        )
                        .decorate(
                                TextDecoration.BOLD
                        )
        );

        if (huntManager.getHunts().isEmpty()) {

            sender.sendMessage(
                    Component.text(
                            "No hunts are currently loaded."
                    ).color(
                            NamedTextColor.GRAY
                    )
            );

        } else {

            for (Hunt hunt :
                    huntManager.getHunts()) {

                sender.sendMessage(
                        Component.text(
                                "• "
                        ).color(
                                NamedTextColor.DARK_GRAY
                        )
                        .append(
                                Component.text(
                                        hunt.getId()
                                ).color(
                                        NamedTextColor.YELLOW
                                )
                        )
                        .append(
                                Component.text(
                                        " — "
                                ).color(
                                        NamedTextColor.DARK_GRAY
                                )
                        )
                        .append(
                                Component.text(
                                        hunt.getDisplayName()
                                ).color(
                                        NamedTextColor.WHITE
                                )
                        )
                        .append(
                                Component.text(
                                        " ["
                                ).color(
                                        NamedTextColor.DARK_GRAY
                                )
                        )
                        .append(
                                Component.text(
                                        hunt.getState().name()
                                ).color(
                                        getStateColor(hunt)
                                )
                        )
                        .append(
                                Component.text(
                                        "]"
                                ).color(
                                        NamedTextColor.DARK_GRAY
                                )
                        )
                );
            }
        }

        sender.sendMessage(
                Component.text(
                        "━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
                ).color(
                        NamedTextColor.DARK_GRAY
                )
        );
    }

    // =========================================================
    // HUNT STATUS
    // =========================================================

    private void sendHuntStatus(
            CommandSender sender,
            Hunt hunt
    ) {

        HuntController controller =
                huntManager.getController(
                        hunt.getId()
                );

        HuntStage currentStage =
                hunt.getCurrentStage();

        sender.sendMessage(
                Component.text(
                        "━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
                ).color(
                        NamedTextColor.DARK_GRAY
                )
        );

        sender.sendMessage(
                Component.text(
                        "HUNT STATUS"
                )
                        .color(
                                NamedTextColor.GOLD
                        )
                        .decorate(
                                TextDecoration.BOLD
                        )
        );

        sender.sendMessage(
                Component.text(
                        "Hunt: "
                )
                        .color(
                                NamedTextColor.GRAY
                        )
                        .append(
                                Component.text(
                                        hunt.getDisplayName()
                                ).color(
                                        NamedTextColor.WHITE
                                )
                        )
        );

        sender.sendMessage(
                Component.text(
                        "ID: "
                )
                        .color(
                                NamedTextColor.GRAY
                        )
                        .append(
                                Component.text(
                                        hunt.getId()
                                ).color(
                                        NamedTextColor.WHITE
                                )
                        )
        );

        sender.sendMessage(
                Component.text(
                        "State: "
                )
                        .color(
                                NamedTextColor.GRAY
                        )
                        .append(
                                Component.text(
                                        hunt.getState().name()
                                ).color(
                                        getStateColor(hunt)
                                )
                        )
        );

        sender.sendMessage(
                Component.text(
                        "Running: "
                )
                        .color(
                                NamedTextColor.GRAY
                        )
                        .append(
                                Component.text(
                                        controller != null &&
                                                controller.isRunning()
                                                ? "YES"
                                                : "NO"
                                ).color(
                                        controller != null &&
                                                controller.isRunning()
                                                ? NamedTextColor.GREEN
                                                : NamedTextColor.RED
                                )
                        )
        );

        sender.sendMessage(
                Component.text(
                        "Current Stage: "
                )
                        .color(
                                NamedTextColor.GRAY
                        )
                        .append(
                                Component.text(
                                        currentStage != null
                                                ? currentStage.getDisplayName()
                                                : "None"
                                ).color(
                                        NamedTextColor.WHITE
                                )
                        )
        );

        if (currentStage != null) {

            sender.sendMessage(
                    Component.text(
                            "Stage ID: "
                    )
                            .color(
                                    NamedTextColor.GRAY
                            )
                            .append(
                                    Component.text(
                                            currentStage.getId()
                                    ).color(
                                            NamedTextColor.WHITE
                                    )
                            )
            );
        }

        sender.sendMessage(
                Component.text(
                        "Stage Count: "
                )
                        .color(
                                NamedTextColor.GRAY
                        )
                        .append(
                                Component.text(
                                        String.valueOf(
                                                hunt.getStageCount()
                                        )
                                ).color(
                                        NamedTextColor.WHITE
                                )
                        )
        );

        sender.sendMessage(
                Component.text(
                        "Stage Shift: "
                )
                        .color(
                                NamedTextColor.GRAY
                        )
                        .append(
                                Component.text(
                                        hunt.getStageShiftMode().name()
                                ).color(
                                        NamedTextColor.WHITE
                                )
                        )
        );

        sender.sendMessage(
                Component.text(
                        "━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
                ).color(
                        NamedTextColor.DARK_GRAY
                )
        );
    }

    // =========================================================
    // HUNT INFO
    // =========================================================

    private void sendHuntInfo(
            CommandSender sender,
            Hunt hunt
    ) {

        sender.sendMessage(
                Component.text(
                        "━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
                ).color(
                        NamedTextColor.DARK_GRAY
                )
        );

        sender.sendMessage(
                Component.text(
                        "HUNT INFORMATION"
                )
                        .color(
                                NamedTextColor.GOLD
                        )
                        .decorate(
                                TextDecoration.BOLD
                        )
        );

        sender.sendMessage(
                Component.text(
                        "Name: "
                )
                        .color(
                                NamedTextColor.GRAY
                        )
                        .append(
                                Component.text(
                                        hunt.getDisplayName()
                                ).color(
                                        NamedTextColor.WHITE
                                )
                        )
        );

        sender.sendMessage(
                Component.text(
                        "ID: "
                )
                        .color(
                                NamedTextColor.GRAY
                        )
                        .append(
                                Component.text(
                                        hunt.getId()
                                ).color(
                                        NamedTextColor.WHITE
                                )
                        )
        );

        sender.sendMessage(
                Component.text(
                        "State: "
                )
                        .color(
                                NamedTextColor.GRAY
                        )
                        .append(
                                Component.text(
                                        hunt.getState().name()
                                ).color(
                                        getStateColor(
                                                hunt
                                        )
                                )
                        )
        );

        HuntStage currentStage =
                hunt.getCurrentStage();

        sender.sendMessage(
                Component.text(
                        "Current Stage: "
                )
                        .color(
                                NamedTextColor.GRAY
                        )
                        .append(
                                Component.text(
                                        currentStage != null
                                                ? currentStage.getDisplayName()
                                                : "None"
                                ).color(
                                        NamedTextColor.WHITE
                                )
                        )
        );

        sender.sendMessage(
                Component.text(
                        "Total Stages: "
                )
                        .color(
                                NamedTextColor.GRAY
                        )
                        .append(
                                Component.text(
                                        String.valueOf(
                                                hunt.getStageCount()
                                        )
                                ).color(
                                        NamedTextColor.WHITE
                                )
                        )
        );

        sender.sendMessage(
                Component.text(
                        "Stage Shift: "
                )
                        .color(
                                NamedTextColor.GRAY
                        )
                        .append(
                                Component.text(
                                        hunt.getStageShiftMode().name()
                                ).color(
                                        NamedTextColor.WHITE
                                )
                        )
        );

        sender.sendMessage(
                Component.text(
                        "━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
                ).color(
                        NamedTextColor.DARK_GRAY
                )
        );
    }

    // =========================================================
    // STATE COLOR
    // =========================================================

    private NamedTextColor getStateColor(
            Hunt hunt
    ) {

        switch (hunt.getState()) {

            case ACTIVE:
                return NamedTextColor.GREEN;

            case COMPLETED:
                return NamedTextColor.GOLD;

            case INACTIVE:
            default:
                return NamedTextColor.GRAY;
        }
    }

    // =========================================================
    // USAGE
    // =========================================================

    private void sendUsage(
            CommandSender sender
    ) {

        sender.sendMessage(
                Component.text(
                        "Hunt Commands"
                )
                        .color(
                                NamedTextColor.GOLD
                        )
                        .decorate(
                                TextDecoration.BOLD
                        )
        );

        sender.sendMessage(
                Component.text(
                        "/hunt"
                )
                        .color(
                                NamedTextColor.YELLOW
                        )
                        .append(
                                Component.text(
                                        " - Open hunt menu"
                                ).color(
                                        NamedTextColor.GRAY
                                )
                        )
        );

        sender.sendMessage(
                Component.text(
                        "/hunt list"
                )
                        .color(
                                NamedTextColor.YELLOW
                        )
                        .append(
                                Component.text(
                                        " - List loaded hunts"
                                ).color(
                                        NamedTextColor.GRAY
                                )
                        )
        );

        sender.sendMessage(
                Component.text(
                        "/hunt status <hunt>"
                )
                        .color(
                                NamedTextColor.YELLOW
                        )
                        .append(
                                Component.text(
                                        " - View hunt status"
                                ).color(
                                        NamedTextColor.GRAY
                                )
                        )
        );

        sender.sendMessage(
                Component.text(
                        "/hunt start <hunt>"
                )
                        .color(
                                NamedTextColor.YELLOW
                        )
                        .append(
                                Component.text(
                                        " - Start a hunt"
                                ).color(
                                        NamedTextColor.GRAY
                                )
                        )
        );

        sender.sendMessage(
                Component.text(
                        "/hunt stop <hunt>"
                )
                        .color(
                                NamedTextColor.YELLOW
                        )
                        .append(
                                Component.text(
                                        " - Stop a hunt"
                                ).color(
                                        NamedTextColor.GRAY
                                )
                        )
        );

        sender.sendMessage(
                Component.text(
                        "/hunt nextstage <hunt>"
                )
                        .color(
                                NamedTextColor.YELLOW
                        )
                        .append(
                                Component.text(
                                        " - Advance a stage"
                                ).color(
                                        NamedTextColor.GRAY
                                )
                        )
        );

        sender.sendMessage(
                Component.text(
                        "/hunt info <hunt>"
                )
                        .color(
                                NamedTextColor.YELLOW
                        )
                        .append(
                                Component.text(
                                        " - View hunt information"
                                ).color(
                                        NamedTextColor.GRAY
                                )
                        )
        );

        sender.sendMessage(
                Component.text(
                        "/hunt reload"
                )
                        .color(
                                NamedTextColor.YELLOW
                        )
                        .append(
                                Component.text(
                                        " - Reload all hunt configurations"
                                ).color(
                                        NamedTextColor.GRAY
                                )
                        )
        );

        sender.sendMessage(
                Component.text(
                        "/hunt reload <hunt>"
                )
                        .color(
                                NamedTextColor.YELLOW
                        )
                        .append(
                                Component.text(
                                        " - Reload one hunt configuration"
                                ).color(
                                        NamedTextColor.GRAY
                                )
                        )
        );
    }
}