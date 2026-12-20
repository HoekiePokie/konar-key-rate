package com.konarkeys;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TaskRates
{
    public enum Verdict
    {
        DO("DO THIS TASK"),
        DO_UNTIL_FILLED("DO THIS TASK until your slots are filled, then skip"),
        DO_ALT_DANCERS("DO THIS TASK with 1 alt and Dancers barrage"),
        SKIP("SKIP THIS TASK"),
        BLOCK("BLOCK THIS TASK"),
        LOCKED("LOCKED, you can't get this task"),
        UNKNOWN("Not on the sheet");

        public final String text;

        Verdict(String text)
        {
            this.text = text;
        }

        public boolean isDo()
        {
            return this == DO || this == DO_UNTIL_FILLED || this == DO_ALT_DANCERS;
        }
    }

    public static class Entry
    {
        public final String task;
        public final String area;
        public final String[] places;
        public final Verdict verdict;
        public final String setup;
        public final double keysPerHour;
        public final double keysPerHourElite;
        public final double rarity;
        public final double killsPerHour;

        Entry(String task, String area, String[] places, Verdict verdict, String setup,
              double keysPerHour, double keysPerHourElite, double rarity, double killsPerHour)
        {
            this.task = task;
            this.area = area;
            this.places = places;
            this.verdict = verdict;
            this.setup = setup;
            this.keysPerHour = keysPerHour;
            this.keysPerHourElite = keysPerHourElite;
            this.rarity = rarity;
            this.killsPerHour = killsPerHour;
        }

        public boolean hasRates()
        {
            return killsPerHour > 0;
        }

        public double expectedKeys(int amount, boolean elite)
        {
            if (!hasRates())
            {
                return 0;
            }
            return hoursFor(amount) * (elite ? keysPerHourElite : keysPerHour);
        }

        public double hoursFor(int amount)
        {
            return hasRates() ? amount / killsPerHour : 0;
        }
    }

    /** The result of the double check, monster then location. */
    public static class Match
    {
        public final Verdict verdict;
        public final Entry entry;
        public final boolean exact;
        public final String note;

        Match(Verdict verdict, Entry entry, boolean exact, String note)
        {
            this.verdict = verdict;
            this.entry = entry;
            this.exact = exact;
            this.note = note;
        }
    }

    private static final List<Entry> ENTRIES = new ArrayList<>();

    private static void e(String task, String area, String[] places, Verdict v, String setup,
                          double kph, double kphElite, double rarity, double killsHr)
    {
        ENTRIES.add(new Entry(task, area, places, v, setup, kph, kphElite, rarity, killsHr));
    }

    private static void n(String task, String area, String[] places, Verdict v)
    {
        ENTRIES.add(new Entry(task, area, places, v, null, 0, 0, 0, 0));
    }

    private static String[] p(String... words)
    {
        return words;
    }

    static
    {
        final String[] CATA = p("catacombs");
        final String[] TOWER = p("slayer tower");
        final String[] STRONG = p("stronghold");
        final String[] SMOKE = p("smoke dungeon");
        final String[] NONE = p();

        e("Aberrant Spectres", "Stronghold", STRONG, Verdict.SKIP, "Cannon + Blowpipe", 8.5976, 9.4309, 82, 500);
        e("Aberrant Spectres", "Slayer Tower", TOWER, Verdict.SKIP, "Blowpipe", 6.1902, 6.7902, 82, 360);
        n("Aberrant Spectres", "Catacombs", CATA, Verdict.SKIP);
        e("Abyssal Demons", "Catacombs", CATA, Verdict.DO, "Barrage", 11.8026, 12.8860, 76, 650);
        e("Abyssal Demons", "Catacombs", CATA, Verdict.DO_ALT_DANCERS, "1 Alt + Dancers Barrage", 14.8895, 16.2561, 76, 820);
        n("Abyssal Demons", "Slayer Tower, Abyss", p("slayer tower", "abyss"), Verdict.SKIP);
        n("Ankou", "Catacombs, Stronghold", p("catacombs", "stronghold"), Verdict.SKIP);
        n("Ankou", "Security", p("security"), Verdict.SKIP);
        n("Aviansie", "Locked", NONE, Verdict.LOCKED);
        n("Basilisks", "Locked", NONE, Verdict.LOCKED);
        n("Black Demons", "Block", NONE, Verdict.BLOCK);
        n("Black Dragons", "Skip All", NONE, Verdict.SKIP);
        e("Bloodvelds", "Meiyerditch Laboratories", p("meiyerditch", "laboratories"), Verdict.DO, "Cannon + Venator", 10.8947, 11.8947, 76, 600);
        e("Bloodvelds", "Catacombs", CATA, Verdict.SKIP, "Venator Bow", 6.3553, 6.9386, 76, 350);
        e("Bloodvelds", "Catacombs", CATA, Verdict.DO, "Barrage", 8.7158, 9.5158, 76, 480);
        e("Bloodvelds", "Catacombs", CATA, Verdict.DO_ALT_DANCERS, "1 Alt + Dancers Barrage", 9.2605, 10.1105, 76, 510);
        e("Bloodvelds", "Iorwerth", p("iorwerth"), Verdict.SKIP, "Cannon + Blowpipe", 5.9921, 6.5421, 76, 330);
        n("Bloodvelds", "Slayer Tower, GWD, Stronghold", p("slayer tower", "god wars", "stronghold"), Verdict.SKIP);
        n("Blue Dragons", "Skip All", NONE, Verdict.SKIP);
        n("Boss", "Locked", NONE, Verdict.LOCKED);
        e("Brine Rats", "Brine Rat Cavern", p("brine rat"), Verdict.DO_UNTIL_FILLED, "Cannon + Blowpipe", 3.0134, 3.0134, 224, 675);
        n("Cave Krakens", "Skip All", NONE, Verdict.SKIP);
        e("Dagannoth", "Lighthouse", p("lighthouse"), Verdict.SKIP, "Cannon + Venator Bow", 7.8035, 7.8035, 173, 1350);
        e("Dagannoth", "Prison", p("prison"), Verdict.SKIP, "Cannon + Venator Bow", 6.7052, 6.7052, 173, 1160);
        n("Dagannoth", "Waterbirth, Catacombs", p("waterbirth", "catacombs"), Verdict.SKIP);
        e("Dark Beasts", "Mourner, Iorwerth", p("mourner", "iorwerth"), Verdict.SKIP, "Cannon + Scythe", 4.8364, 5.2364, 66, 240);
        e("Drakes", "Block", NONE, Verdict.BLOCK, "Cannon + Lance", 3.1969, 3.4552, 64, 155);
        e("Dust Devils", "Smoke Dungeon", SMOKE, Verdict.DO, "Barrage", 12.2882, 13.5299, 87, 745);
        e("Dust Devils", "Smoke Dungeon", SMOKE, Verdict.DO_ALT_DANCERS, "1 Alt + Dancers Barrage", 15.0922, 16.6172, 87, 915);
        e("Dust Devils", "Catacombs", CATA, Verdict.DO, "Barrage", 13.9, 15.2, 78, 780);
        e("Dust Devils", "Catacombs", CATA, Verdict.DO_ALT_DANCERS, "1 Alt + Dancers Barrage", 15.3256, 16.7590, 78, 860);
        n("Fire Giants", "Block", NONE, Verdict.BLOCK);
        e("Fossil Island Wyverns", "Fossil Island", p("fossil island"), Verdict.DO_UNTIL_FILLED, "Lance", 2.1918, 2.1918, 73, 160);
        e("Gargoyles", "Slayer Tower", TOWER, Verdict.SKIP, "Scythe", 6.8351, 7.4684, 77, 380);
        n("Greater Demons", "Skip All", NONE, Verdict.SKIP);
        n("Hellhounds", "Skip All", NONE, Verdict.SKIP);
        n("Hydras", "Block", NONE, Verdict.BLOCK);
        e("Jellies", "Catacombs", CATA, Verdict.DO, "Barrage", 15.1091, 16.5091, 77, 840);
        e("Jellies", "Catacombs", CATA, Verdict.DO_ALT_DANCERS, "1 Alt + Dancers Barrage", 16.5481, 18.0814, 77, 920);
        n("Jellies", "Fremennik, Tapoyauik", p("fremennik", "tapoyauik"), Verdict.SKIP);
        n("Kalphite", "Block", NONE, Verdict.BLOCK);
        e("Kurask", "Fremennik, Iorwerth", p("fremennik", "iorwerth"), Verdict.DO_UNTIL_FILLED, "Leaf-Bladed Battleaxe", 5.1679, 5.6513, 78, 290);
        n("Lesser Nagua", "Skip All", NONE, Verdict.SKIP);
        n("Lizardmen", "Locked", NONE, Verdict.LOCKED);
        n("Metal Dragons", "Block", NONE, Verdict.BLOCK);
        n("Mutated Zygomites", "Skip All", NONE, Verdict.SKIP);
        e("Nechryael", "Catacombs", CATA, Verdict.DO, "Barrage", 10.725, 11.5917, 64, 520);
        e("Nechryael", "Catacombs", CATA, Verdict.DO_ALT_DANCERS, "1 Alt + Dancers Barrage", 12.3338, 13.3304, 64, 598);
        e("Nechryael", "Slayer Tower", TOWER, Verdict.SKIP, "Blowpipe", 6.2955, 6.8788, 77, 350);
        n("Nechryael", "Iorwerth", p("iorwerth"), Verdict.SKIP);
        n("Red Dragons", "Locked", NONE, Verdict.LOCKED);
        e("Skeletal Wyverns", "Wyvern Cave", p("wyvern cave"), Verdict.DO_UNTIL_FILLED, "Lance", 2.7397, 2.7397, 73, 200);
        e("Smoke Devils", "Smoke Dungeon", SMOKE, Verdict.DO, "Cannon + Barrage", 15.4286, 16.7619, 70, 800);
        e("Smoke Devils", "Smoke Dungeon", SMOKE, Verdict.DO_ALT_DANCERS, "1 Alt Barrage", 17.9357, 19.4857, 70, 930);
        n("Trolls", "Skip All", NONE, Verdict.SKIP);
        n("Turoth", "Skip All", NONE, Verdict.SKIP);
        n("Vampyres", "Locked", NONE, Verdict.LOCKED);
        n("Waterfiends", "Skip All", NONE, Verdict.SKIP);
        n("Warped Creatures", "Locked", NONE, Verdict.LOCKED);
        e("Wyrms", "Block", NONE, Verdict.BLOCK, "Scythe", 4.375, 4.7917, 80, 250);
    }

    private static String norm(String s)
    {
        if (s == null)
        {
            return "";
        }
        String k = s.trim().toLowerCase(Locale.ROOT);
        if (k.startsWith("the "))
        {
            k = k.substring(4);
        }
        if (k.startsWith("fossil island wyvern"))
        {
            return "fossil island wyverns";
        }
        if (k.equals("jelly"))
        {
            return "jellies";
        }
        if (!k.endsWith("s") && !k.equals("boss") && !k.equals("kalphite") && !k.equals("dagannoth"))
        {
            k = k + "s";
        }
        return k;
    }

    public static List<Entry> forTask(String taskName)
    {
        String want = norm(taskName);
        List<Entry> out = new ArrayList<>();
        for (Entry en : ENTRIES)
        {
            if (norm(en.task).equals(want))
            {
                out.add(en);
            }
        }
        return out;
    }

    private static boolean placeMatches(Entry en, String location)
    {
        if (location == null || location.isEmpty() || en.places.length == 0)
        {
            return false;
        }
        String loc = location.toLowerCase(Locale.ROOT);
        for (String place : en.places)
        {
            if (loc.contains(place))
            {
                return true;
            }
        }
        return false;
    }

    /**
     * The double check. Step one finds every row for the monster. Step two
     * narrows those rows by the location Konar gave. If the location picks out
     * rows, the verdict comes from those rows only.
     */
    public static Match check(String taskName, String location)
    {
        List<Entry> rows = forTask(taskName);
        if (rows.isEmpty())
        {
            return new Match(Verdict.UNKNOWN, null, false, "This monster is not on your sheet.");
        }

        boolean haveLocation = location != null && !location.trim().isEmpty();
        List<Entry> hits = new ArrayList<>();
        if (haveLocation)
        {
            for (Entry en : rows)
            {
                if (placeMatches(en, location))
                {
                    hits.add(en);
                }
            }
        }

        if (!hits.isEmpty())
        {
            return decide(hits, true, "Matched " + taskName + " in " + location + ".");
        }

        if (sameVerdict(rows))
        {
            return decide(rows, false, haveLocation
                    ? "Every " + taskName + " area on your sheet has the same call."
                    : "");
        }

        String why = haveLocation
                ? "Konar said \"" + location + "\", which does not match an area on your sheet."
                : "Konar gave no location, so check where you are before you skip.";
        return decide(rows, false, why);
    }

    private static boolean sameVerdict(List<Entry> rows)
    {
        boolean doRow = false;
        Verdict other = null;
        for (Entry en : rows)
        {
            if (en.verdict.isDo())
            {
                doRow = true;
            }
            else if (other == null)
            {
                other = en.verdict;
            }
            else if (other != en.verdict)
            {
                return false;
            }
        }
        return !(doRow && other != null);
    }

    private static Match decide(List<Entry> rows, boolean exact, String note)
    {
        Entry bestDo = bestDo(rows);
        if (bestDo != null)
        {
            return new Match(bestDo.verdict, bestDo, exact, note);
        }
        Verdict v = Verdict.SKIP;
        for (Entry en : rows)
        {
            if (en.verdict == Verdict.BLOCK)
            {
                v = Verdict.BLOCK;
                break;
            }
            if (en.verdict == Verdict.LOCKED)
            {
                v = Verdict.LOCKED;
            }
        }
        for (Entry en : rows)
        {
            if (en.verdict.isDo())
            {
                return new Match(en.verdict, en, exact, note);
            }
        }
        return new Match(v, bestAny(rows), exact, note);
    }

    public static Entry bestDo(List<Entry> rows)
    {
        Entry best = null;
        for (Entry en : rows)
        {
            if (en.verdict.isDo() && en.hasRates()
                    && (best == null || en.keysPerHour > best.keysPerHour))
            {
                best = en;
            }
        }
        return best;
    }

    public static Entry bestAny(List<Entry> rows)
    {
        Entry best = null;
        for (Entry en : rows)
        {
            if (en.hasRates() && (best == null || en.keysPerHour > best.keysPerHour))
            {
                best = en;
            }
        }
        return best;
    }
}