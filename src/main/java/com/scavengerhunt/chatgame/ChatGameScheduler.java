package com.scavengerhunt.chatgame;

import com.scavengerhunt.hunt.Hunt;
import com.scavengerhunt.hunt.HuntStage;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public class ChatGameScheduler {

    private final JavaPlugin plugin;
    private final ChatGameManager chatGameManager;

    private BukkitTask task;

    public ChatGameScheduler(
            JavaPlugin plugin,
            ChatGameManager chatGameManager
    ) {
        this.plugin = plugin;
        this.chatGameManager = chatGameManager;
    }

    /**
     * Starts the chat-game cycle for a hunt.
     *
     * The stage's configured interval determines
     * how often a challenge begins.
     */
    public void start(Hunt hunt) {

        stop();

        if (hunt == null) {
            return;
        }

        HuntStage stage =
                hunt.getCurrentStage();

        if (stage == null) {
            return;
        }

        long intervalMillis =
                stage.getChatGameIntervalMillis();

        if (intervalMillis <= 0) {

            plugin.getLogger().warning(
                    "Cannot start chat-game scheduler for hunt '" +
                            hunt.getId() +
                            "' because its chat-game interval is invalid."
            );

            return;
        }

        long intervalTicks =
                Math.max(
                        1,
                        intervalMillis / 50
                );

        /*
         * The first challenge occurs after the
         * configured interval has elapsed.
         */
        task = plugin.getServer()
                .getScheduler()
                .runTaskTimer(
                        plugin,
                        () -> beginChallenge(hunt),
                        intervalTicks,
                        intervalTicks
                );

        plugin.getLogger().info(
                "Chat-game scheduler started for hunt '" +
                        hunt.getId() +
                        "'."
        );
    }

    /**
     * Begins a new chat-game challenge.
     */
    private void beginChallenge(Hunt hunt) {

        if (hunt == null) {
            return;
        }

        /*
         * Only active hunts may run chat games.
         */
        if (hunt.getState() == null ||
                !hunt.getState().name().equals("ACTIVE")) {

            return;
        }

        HuntStage stage =
                hunt.getCurrentStage();

        if (stage == null) {
            return;
        }

        /*
         * Get the category selector configured
         * for this stage.
         */
        String selector =
                stage.getChatGameSelector();

        if (selector == null ||
                selector.isBlank()) {

            selector = "random";
        }

        /*
         * At this stage we only select the question.
         *
         * The actual warning, question display,
         * answer detection and reward system will
         * be connected in the next steps.
         */
        ChatGame game =
                selectGame(selector);

        if (game == null) {

            plugin.getLogger().warning(
                    "No chat-game question available for hunt '" +
                            hunt.getId() +
                            "'."
            );

            return;
        }

        plugin.getLogger().info(
                "Selected chat-game question for hunt '" +
                        hunt.getId() +
                        "': " +
                        game.getQuestion()
        );
    }

    /**
     * Selects a question according to the stage selector.
     *
     * Supported selectors:
     *
     * random
     * trivia
     * fillinblank
     * unscramble
     * typespeed
     * math
     */
    private ChatGame selectGame(
            String selector
    ) {

        String normalized =
                selector
                        .toLowerCase()
                        .replace("-", "")
                        .replace("_", "")
                        .replace(" ", "");

        /*
         * "random" chooses one of the available
         * categories.
         */
        if (normalized.equals("random")) {

            String[] categories = {
                    "trivia",
                    "fillinblank",
                    "unscramble",
                    "typespeed",
                    "math"
            };

            /*
             * Try categories in random order.
             *
             * This prevents a completely exhausted
             * category from causing the challenge
             * to fail when another category has
             * questions available.
             */
            java.util.List<String> shuffled =
                    new java.util.ArrayList<>(
                            java.util.Arrays.asList(
                                    categories
                            )
                    );

            java.util.Collections.shuffle(
                    shuffled
            );

            for (String category : shuffled) {

                ChatGame game =
                        chatGameManager
                                .selectRandom(category);

                if (game != null) {
                    return game;
                }
            }

            return null;
        }

        /*
         * A specific category was configured.
         */
        return chatGameManager.selectRandom(
                normalized
        );
    }

    /**
     * Stops the scheduler.
     */
    public void stop() {

        if (task != null) {

            task.cancel();
            task = null;
        }
    }

    /**
     * Restarts the scheduler using the
     * current stage configuration.
     */
    public void restart(Hunt hunt) {

        stop();
        start(hunt);
    }

    public boolean isRunning() {
        return task != null;
    }
}
