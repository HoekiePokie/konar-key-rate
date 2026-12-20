package com.konarkeys;

import com.google.inject.Provides;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.inject.Inject;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.widgets.ComponentID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.chat.ChatMessageManager;
import net.runelite.client.chat.QueuedMessage;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.NpcLootReceived;
import net.runelite.client.game.ItemStack;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.Text;

@PluginDescriptor(
        name = "Konar Key Rate",
        description = "Tells you to do, skip or block your Konar task by monster and location, with expected brimstone keys",
        tags = {"slayer", "konar", "brimstone", "keys"}
)
public class KonarKeysPlugin extends Plugin
{
    private static final int BRIMSTONE_KEY_ID = 23083;
    private static final Duration IDLE_CUTOFF = Duration.ofMinutes(2);

    // Konar assigns a task. Her wording is "You are to bring balance to 22 Mutated Zygomites on Zanaris."
    // The "Your new task is to kill" wording is kept too, for other masters.
    private static final Pattern NPC_ASSIGN = Pattern.compile(
            ".*(?:Your new task is to kill\\s*|You are to bring balance to\\s*)(?<amount>\\d+) (?<name>.+?)(?: (?:in|on) (?:the )?(?<location>.+))?\\.");

    // Talking to Konar about a current task
    private static final Pattern NPC_CURRENT = Pattern.compile(
            "^You're still hunting (?<name>.+?)(?: (?:in|on) (?:the )?(?<location>.+?))?(?:, with|; you have) (?<amount>\\d+) to go\\..*");

    // Checking with a slayer gem or helmet
    private static final Pattern CHAT_CHECK = Pattern.compile(
            "^(?:You're assigned to kill|You have received a new Slayer assignment from .*:) (?:[Tt]he )?(?<name>.+?)(?: (?:in|on) (?:the )?(?<location>[^;(]+))?(?:; only | \\()(?<amount>\\d+)(?: more to go\\.|\\))$");

    @Inject
    private Client client;

    @Inject
    private KonarKeysConfig config;

    @Inject
    private OverlayManager overlayManager;

    @Inject
    private KonarKeysOverlay overlay;

    @Inject
    private ChatMessageManager chatMessageManager;

    private String taskName;
    private String taskLocation;
    private int taskAmount;

    private TaskRates.Match match;

    private String lastDialog;

    private int keys;
    private int kills;
    private long activeMillis;
    private Instant lastKill;

    @Override
    protected void startUp()
    {
        overlayManager.add(overlay);
    }

    @Override
    protected void shutDown()
    {
        overlayManager.remove(overlay);
        taskName = null;
        taskLocation = null;
        taskAmount = 0;
        match = null;
        lastDialog = null;
        resetSession();
    }

    @Provides
    KonarKeysConfig provideConfig(ConfigManager configManager)
    {
        return configManager.getConfig(KonarKeysConfig.class);
    }

    // Konar's talk shows up in a dialogue box, not the chat window,
    // so we read the box text once per tick while it is open.
    @Subscribe
    public void onGameTick(GameTick tick)
    {
        Widget dialog = client.getWidget(ComponentID.DIALOG_NPC_TEXT);
        if (dialog == null || dialog.getText() == null)
        {
            lastDialog = null;
            return;
        }

        String text = Text.sanitizeMultilineText(dialog.getText()).replace('\u00A0', ' ');
        if (text.equals(lastDialog))
        {
            return;
        }
        lastDialog = text;
        parseTaskText(text);
    }

    // Slayer gem and helmet checks arrive as chat messages
    @Subscribe
    public void onChatMessage(ChatMessage event)
    {
        if (event.getType() != ChatMessageType.GAMEMESSAGE
                && event.getType() != ChatMessageType.NPC_SAY
                && event.getType() != ChatMessageType.DIALOG)
        {
            return;
        }

        String text = Text.removeTags(event.getMessage()).replace('\u00A0', ' ');
        parseTaskText(text);
    }

    private void parseTaskText(String text)
    {
        Matcher m = NPC_ASSIGN.matcher(text);
        if (m.find())
        {
            setTask(m.group("name"), m.group("location"), Integer.parseInt(m.group("amount")), true);
            return;
        }

        m = NPC_CURRENT.matcher(text);
        if (m.find())
        {
            setTask(m.group("name"), m.group("location"), Integer.parseInt(m.group("amount")), false);
            return;
        }

        m = CHAT_CHECK.matcher(text);
        if (m.find())
        {
            setTask(m.group("name"), m.group("location"), Integer.parseInt(m.group("amount")), false);
        }
    }

    private void setTask(String name, String location, int amount, boolean isNew)
    {
        String cleanName = name == null ? null : name.trim();
        String cleanLocation = location == null ? null : location.trim();

        boolean changed = taskName == null
                || !taskName.equalsIgnoreCase(cleanName)
                || !sameText(taskLocation, cleanLocation);

        taskName = cleanName;
        taskLocation = cleanLocation;
        taskAmount = amount;
        match = TaskRates.check(taskName, taskLocation);

        if (changed)
        {
            resetSession();
        }
        if (isNew || changed)
        {
            postRecommendation();
        }
    }

    private static boolean sameText(String a, String b)
    {
        if (a == null || a.isEmpty())
        {
            return b == null || b.isEmpty();
        }
        return a.equalsIgnoreCase(b);
    }

    @Subscribe
    public void onNpcLootReceived(NpcLootReceived event)
    {
        if (taskName == null)
        {
            return;
        }

        Instant now = Instant.now();
        if (lastKill != null)
        {
            Duration gap = Duration.between(lastKill, now);
            if (gap.compareTo(IDLE_CUTOFF) <= 0)
            {
                activeMillis += gap.toMillis();
            }
        }
        lastKill = now;
        kills++;

        for (ItemStack item : event.getItems())
        {
            if (item.getId() == BRIMSTONE_KEY_ID)
            {
                keys += item.getQuantity();
            }
        }

        if (taskAmount > 0)
        {
            taskAmount = Math.max(0, taskAmount - 1);
        }
    }

    @Subscribe
    public void onGameStateChanged(GameStateChanged event)
    {
        if (event.getGameState() == GameState.LOGIN_SCREEN)
        {
            lastKill = null;
        }
    }

    private void postRecommendation()
    {
        if (!config.chatMessage() || match == null)
        {
            return;
        }
        chatMessageManager.queue(QueuedMessage.builder()
                .type(ChatMessageType.GAMEMESSAGE)
                .runeLiteFormattedMessage(getHeadline() + " " + getDetailLine())
                .build());
    }

    void resetSession()
    {
        keys = 0;
        kills = 0;
        activeMillis = 0;
        lastKill = null;
    }

    String getTaskName()
    {
        return taskName;
    }

    String getTaskLocation()
    {
        return taskLocation;
    }

    int getTaskAmount()
    {
        return taskAmount;
    }

    TaskRates.Match getMatch()
    {
        return match;
    }

    TaskRates.Verdict getVerdict()
    {
        return match == null ? TaskRates.Verdict.UNKNOWN : match.verdict;
    }

    /**
     * True when a sheet row for this monster, in the location Konar named,
     * uses a cannon in its setup. The sheet has no cannon column, so the
     * word "Cannon" in the setup text is what we go by.
     */
    boolean isCannonable()
    {
        if (taskName == null || taskLocation == null || taskLocation.isEmpty())
        {
            return false;
        }
        String loc = taskLocation.toLowerCase(Locale.ROOT);
        for (TaskRates.Entry en : TaskRates.forTask(taskName))
        {
            if (en.setup == null || !en.setup.toLowerCase(Locale.ROOT).contains("cannon"))
            {
                continue;
            }
            for (String place : en.places)
            {
                if (loc.contains(place))
                {
                    return true;
                }
            }
        }
        return false;
    }

    String getHeadline()
    {
        if (taskName == null)
        {
            return "No Slayer task yet.";
        }
        String where = (taskLocation == null || taskLocation.isEmpty()) ? "" : " in " + taskLocation;
        return getVerdict().text + ": " + taskName + where + ".";
    }

    TaskRates.Entry getQuotedEntry()
    {
        if (match == null)
        {
            return null;
        }
        if (match.verdict == TaskRates.Verdict.BLOCK || match.verdict == TaskRates.Verdict.LOCKED)
        {
            return null;
        }
        return match.entry;
    }

    String getDetailLine()
    {
        TaskRates.Entry en = getQuotedEntry();
        String note = match == null ? "" : match.note;
        if (en == null)
        {
            return note;
        }
        String numbers;
        if (taskAmount <= 0)
        {
            numbers = String.format("Best setup: %s at %s, about %.1f keys per hour.",
                    en.setup, en.area, getRate(en));
        }
        else
        {
            numbers = String.format("Best setup: %s at %s. About %.1f keys over %d kills, roughly %.1f hours.",
                    en.setup, en.area, en.expectedKeys(taskAmount, config.eliteDiary()),
                    taskAmount, en.hoursFor(taskAmount));
        }
        return note.isEmpty() ? numbers : numbers + " " + note;
    }

    double getRate(TaskRates.Entry en)
    {
        return config.eliteDiary() ? en.keysPerHourElite : en.keysPerHour;
    }

    int getKeys()
    {
        return keys;
    }

    int getKills()
    {
        return kills;
    }

    double getActiveHours()
    {
        return activeMillis / 3_600_000.0;
    }

    double getKeysPerHour()
    {
        double hours = getActiveHours();
        return hours > 0 ? keys / hours : 0;
    }
}