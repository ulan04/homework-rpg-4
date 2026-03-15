package com.narxoz.rpg.composite;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PartyComposite implements CombatNode {
    private final String name;
    private final List<CombatNode> children = new ArrayList<>();

    public PartyComposite(String name) {
        this.name = name;
    }

    public void add(CombatNode node) {
        children.add(node);
    }

    public void remove(CombatNode node) {
        children.remove(node);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getHealth() {
        return children.stream()
                .mapToInt(CombatNode::getHealth)
                .sum();
    }

    @Override
    public int getAttackPower() {
        return children.stream()
                .filter(CombatNode::isAlive)
                .mapToInt(CombatNode::getAttackPower)
                .sum();
    }

    @Override
    public void takeDamage(int amount) {
        if (amount <= 0) {
            return;
        }
        List<CombatNode> alive = getAliveChildren();
        if (alive.isEmpty()) {
            return;
        }

        int baseDamage = amount / alive.size();
        int remainder = amount % alive.size();

        for (int i = 0; i < alive.size(); i++) {
            int share = baseDamage + (i < remainder ? 1 : 0);
            if (share > 0) {
                alive.get(i).takeDamage(share);
            }
        }
    }

    @Override
    public boolean isAlive() {
        return children.stream().anyMatch(CombatNode::isAlive);
    }

    @Override
    public List<CombatNode> getChildren() {
        return Collections.unmodifiableList(children);
    }

    @Override
    public void printTree(String indent) {
        System.out.println(indent + "+ " + name + " [HP=" + getHealth() + ", ATK=" + getAttackPower() + "]");
        String childIndent = indent + "  ";
        for (CombatNode child : children) {
            child.printTree(childIndent);
        }
    }

    private List<CombatNode> getAliveChildren() {
        List<CombatNode> alive = new ArrayList<>();
        for (CombatNode child : children) {
            if (child.isAlive()) {
                alive.add(child);
            }
        }
        return alive;
    }
}
