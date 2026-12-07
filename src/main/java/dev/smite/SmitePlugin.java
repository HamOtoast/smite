package dev.smite;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class SmitePlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("goon")) {
            return goonCommand(sender, args);
        }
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

    private boolean goonCommand(CommandSender sender, String[] args) {
        if (!sender.hasPermission("smite.goon")) {
            sender.sendMessage("§cYou don't have permission to do that.");
            return true;
        }
        Player target;
        if (args.length >= 1) {
            target = Bukkit.getPlayerExact(args[0]);
            if (target == null) {
                sender.sendMessage("§cPlayer not found: " + args[0]);
                return true;
            }
        } else if (sender instanceof Player p) {
            target = p;
        } else {
            sender.sendMessage("§cUsage from console: /goon <player>");
            return true;
        }

        // Three quick bursts so it reads like a firework going off
        for (int i = 0; i < 3; i++) {
            Bukkit.getScheduler().runTaskLater(this, () -> {
                if (target.isOnline()) whiteBurst(target);
            }, i * 4L);
        }
        sender.sendMessage("§fBoom.");
        return true;
    }

    /** White firework sparks sprayed in a cone in the direction the player is facing. */
    private void whiteBurst(Player player) {
        World world = player.getWorld();
        Vector forward = player.getLocation().getDirection().normalize();
        Location origin = player.getEyeLocation().subtract(0, 0.4, 0).add(forward.clone().multiply(0.6));
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        double spread = 0.35; // cone width

        for (int i = 0; i < 80; i++) {
            Vector dir = forward.clone().add(new Vector(
                    rng.nextGaussian() * spread,
                    rng.nextGaussian() * spread,
                    rng.nextGaussian() * spread)).normalize();
            double speed = 0.3 + rng.nextDouble() * 0.5;
            // count = 0 makes the offset act as a direction and "extra" as speed
            world.spawnParticle(Particle.FIREWORK, origin, 0, dir.getX(), dir.getY(), dir.getZ(), speed, null, true);
            if (i % 2 == 0) {
                world.spawnParticle(Particle.END_ROD, origin, 0, dir.getX(), dir.getY(), dir.getZ(), speed * 0.8, null, true);
            }
        }
        world.playSound(origin, Sound.ENTITY_FIREWORK_ROCKET_BLAST, 1.5f, 1.0f);
        world.playSound(origin, Sound.ENTITY_FIREWORK_ROCKET_TWINKLE, 1.0f, 1.2f);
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
