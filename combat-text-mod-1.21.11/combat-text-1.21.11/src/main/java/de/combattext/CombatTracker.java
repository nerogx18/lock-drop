package de.combattext;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Reine Kampf-Logik ohne Minecraft-Klassen. Zeiten sind Client-Ticks (20 pro Sekunde). */
public final class CombatTracker {
	/** So lange nach dem Axt-Treffer zählt der Mace-Schlag noch als Stun Slam. */
	static final long STUN_WINDOW = 20;
	/** Ab dieser Fallhöhe macht die Mace einen Smash-Angriff. */
	static final double SMASH_FALL = 1.5;
	/** So lange nach meinem Schlag auf einen Kristall kann ein Pop dazugehören (Ping). */
	static final long CRYSTAL_WINDOW = 20;
	static final double CRYSTAL_RANGE = 12.0;
	/** Schadensmeldung und Pop kommen praktisch gleichzeitig an. */
	static final long DAMAGE_WINDOW = 2;
	/** Nach so langer Pause beginnt die Pop-Serie von vorn. */
	static final long STREAK_TIMEOUT = 30 * 20;
	static final int POPS_NEEDED = 3;

	private record Crystal(long tick, double x, double y, double z) {
	}

	private record Damage(long tick, boolean myCrystal) {
	}

	private record Streak(long tick, int pops) {
	}

	private final Map<Integer, Crystal> crystals = new HashMap<>();
	private final Map<UUID, Damage> lastDamage = new HashMap<>();
	private final Map<UUID, Streak> streaks = new HashMap<>();
	private UUID stunned;
	private long stunTick;

	public void axeHitOnShield(UUID target, long now) {
		stunned = target;
		stunTick = now;
	}

	/** true = das war ein Stun Slam. */
	public boolean maceHit(UUID target, double fallDistance, long now) {
		if (!target.equals(stunned) || now - stunTick > STUN_WINDOW || fallDistance <= SMASH_FALL) {
			return false;
		}
		stunned = null;
		return true;
	}

	public void crystalHit(int entityId, double x, double y, double z, long now) {
		crystals.values().removeIf(c -> now - c.tick > CRYSTAL_WINDOW);
		crystals.put(entityId, new Crystal(now, x, y, z));
	}

	public void damaged(UUID target, int directEntityId, long now) {
		Crystal crystal = crystals.get(directEntityId);
		lastDamage.put(target, new Damage(now, crystal != null && now - crystal.tick <= CRYSTAL_WINDOW));
	}

	/** true = dritter Pop in Folge durch meine Kristalle. */
	public boolean popped(UUID target, double x, double y, double z, long now) {
		if (!causedByMyCrystal(target, x, y, z, now)) {
			streaks.remove(target);
			return false;
		}
		Streak old = streaks.get(target);
		int pops = old == null || now - old.tick > STREAK_TIMEOUT ? 1 : old.pops + 1;
		if (pops >= POPS_NEEDED) {
			streaks.remove(target);
			return true;
		}
		streaks.put(target, new Streak(now, pops));
		return false;
	}

	private boolean causedByMyCrystal(UUID target, double x, double y, double z, long now) {
		// Am genauesten: Der Server sagt, welche Entity den Schaden gemacht hat.
		Damage damage = lastDamage.get(target);
		if (damage != null && now - damage.tick <= DAMAGE_WINDOW) {
			return damage.myCrystal;
		}
		// Direkt nach einem anderen Treffer schickt der Server keine Schadensmeldung.
		// Dann zählt, ob ich gerade einen Kristall in der Nähe gesprengt habe.
		for (Crystal c : crystals.values()) {
			double dx = c.x - x;
			double dy = c.y - y;
			double dz = c.z - z;
			if (now - c.tick <= CRYSTAL_WINDOW && dx * dx + dy * dy + dz * dz <= CRYSTAL_RANGE * CRYSTAL_RANGE) {
				return true;
			}
		}
		return false;
	}

	public void died(UUID target) {
		streaks.remove(target);
		lastDamage.remove(target);
	}

	public void clear() {
		crystals.clear();
		lastDamage.clear();
		streaks.clear();
		stunned = null;
	}
}
