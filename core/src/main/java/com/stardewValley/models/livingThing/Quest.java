package com.stardewValley.models.livingThing;

public class Quest {
    private final QuestThing requirement;
    private final QuestThing reward;

    public Quest(QuestThing requirement, QuestThing reward) {
        this.requirement = requirement;
        this.reward = reward;
    }

    public QuestThing getRequirement() { return requirement; }
    public QuestThing getReward() { return reward; }
}
