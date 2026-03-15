package com.narxoz.rpg.battle;

import com.narxoz.rpg.bridge.Skill;
import com.narxoz.rpg.composite.CombatNode;

import java.util.Random;

public class RaidEngine {
    private Random random = new Random(1L);

    public RaidEngine setRandomSeed(long seed) {
        this.random = new Random(seed);
        return this;
    }

    public RaidResult runRaid(CombatNode teamA, CombatNode teamB, Skill teamASkill, Skill teamBSkill) {
        RaidResult result = new RaidResult();

        if (teamA == null || teamB == null || teamASkill == null || teamBSkill == null) {
            result.setRounds(0);
            result.setWinner("Invalid");
            result.addLine("Invalid input: null parameter");
            return result;
        }

        int round = 0;
        while (teamA.isAlive() && teamB.isAlive()) {
            round++;
            result.addLine("Round " + round + " start");

            if (teamA.isAlive()) {
                int before = teamB.getHealth();
                teamASkill.cast(teamB);
                int after = teamB.getHealth();
                int dealt = Math.max(0, before - after);
                result.addLine("Team A uses " + teamASkill.getSkillName() + " (" + teamASkill.getEffectName() + ") dealing " + dealt + " damage to Team B");
            }

            if (!teamB.isAlive()) {
                break;
            }

            if (teamB.isAlive()) {
                int before = teamA.getHealth();
                teamBSkill.cast(teamA);
                int after = teamA.getHealth();
                int dealt = Math.max(0, before - after);
                result.addLine("Team B uses " + teamBSkill.getSkillName() + " (" + teamBSkill.getEffectName() + ") dealing " + dealt + " damage to Team A");
            }

            if (round >= 100) {
                result.addLine("Reached max rounds, ending battle.");
                break;
            }
        }

        result.setRounds(round);
        if (teamA.isAlive() && !teamB.isAlive()) {
            result.setWinner("Team A");
        } else if (!teamA.isAlive() && teamB.isAlive()) {
            result.setWinner("Team B");
        } else {
            result.setWinner("Draw");
        }

        return result;
    }
}
