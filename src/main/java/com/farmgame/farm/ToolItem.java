package com.farmgame.farm;

public final class ToolItem extends Item {
    private final Tool tool;

    public ToolItem(Tool tool) {
        super(tool.name().toLowerCase(), tool.displayName(), ItemKind.TOOL, tool.price(), false, 1);
        this.tool = tool;
    }

    public Tool tool() {
        return tool;
    }
}