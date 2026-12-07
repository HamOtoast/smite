package dev.smite;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public final class SmitePlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("smite.use")) {
            sender.sendMessage("§cYou don't have permission to smite.");
            return true;
        }

        Location target;
        if (args.length >= 1) {
            Player victim = Bukkit.getPlayerExact(args[0]);
            if (victim == null) {
                sender.sendMessage("§cPlayer not found: " + args[0]);
                return true;
            }
            target = victim.getLocation();
        } else if (sender instanceof Player player) {
            Block block = player.getTargetBlockExact(getConfig().getInt("max-distance", 300));
            if (block == null) {
                sender.sendMessage("§cYou're not looking at a block (or it's too far).");
                return true;
            }
            target = block.getLocation().add(0.5, 1, 0.5);
        } else {
            sender.sendMessage("§cUsage from console: /smite <player>");
            return true;
        }

        smite(target, sender instanceof Player p ? p : null);
        sender.sendMessage("§eThou hast smitten.");
        return true;
    }

    private void smite(Location loc, Player source) {
        World world = loc.getWorld();
        float power = (float) getConfig().getDouble("power", 400.0);
        boolean fire = getConfig().getBoolean("fire", true);
        boolean breakBlocks = getConfig().getBoolean("break-blocks", true);

        world.strikeLightning(loc);
        // Explode a couple ticks later so the bolt is visible first
        Bukkit.getScheduler().runTaskLater(this,
                () -> world.createExplosion(loc, power, fire, breakBlocks, source), 2L);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            String prefix = args[0].toLowerCase();
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.getName().toLowerCase().startsWith(prefix)) out.add(p.getName());
            }
        }
        return out;
    }
}
